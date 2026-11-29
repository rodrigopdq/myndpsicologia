package br.edu.pucgoias.mynd.api.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.dto.DiaHorariosResponse;
import br.edu.pucgoias.mynd.api.dto.SessaoRequest;
import br.edu.pucgoias.mynd.api.dto.SessaoResponse;
import br.edu.pucgoias.mynd.api.entity.DiaSemana;
import br.edu.pucgoias.mynd.api.entity.Disponibilidade;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.exception.ApiException;
import br.edu.pucgoias.mynd.api.repository.DisponibilidadeRepository;
import br.edu.pucgoias.mynd.api.repository.SessaoRepository;
import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;
import br.edu.pucgoias.mynd.api.util.Datas;

/**
 * RN01 — Agendamento válido. Um horário só pode ser agendado se:
 *  1. está dentro de uma faixa de disponibilidade da psicóloga;
 *  2. não conflita com outra sessão;
 *  3. começa com pelo menos 2 horas de antecedência;
 *  4. não cai em feriado nacional (BrasilAPI).
 * A mesma regra é usada para listar os horários livres (US07) e para agendar (POST /sessoes).
 */
@Service
public class AgendaService {

    static final Duration ANTECEDENCIA_MINIMA = Duration.ofHours(2);
    static final int MAXIMO_DIAS_CONSULTA = 31;

    private final UsuarioRepository usuarioRepository;
    private final DisponibilidadeRepository disponibilidadeRepository;
    private final SessaoRepository sessaoRepository;
    private final FeriadoService feriadoService;
    private final Clock relogio;

    public AgendaService(UsuarioRepository usuarioRepository, DisponibilidadeRepository disponibilidadeRepository,
                         SessaoRepository sessaoRepository, FeriadoService feriadoService, Clock relogio) {
        this.usuarioRepository = usuarioRepository;
        this.disponibilidadeRepository = disponibilidadeRepository;
        this.sessaoRepository = sessaoRepository;
        this.feriadoService = feriadoService;
        this.relogio = relogio;
    }

    /** GET /psicologas/{id}/horarios-livres (contrato 3.11). */
    @Transactional(readOnly = true)
    public List<DiaHorariosResponse> horariosLivres(Long psicologaId, LocalDate inicio, LocalDate fim) {
        if (inicio.isAfter(fim)) {
            throw ApiException.validacao("fim", "A data final deve ser igual ou posterior à inicial.");
        }
        if (ChronoUnit.DAYS.between(inicio, fim) + 1 > MAXIMO_DIAS_CONSULTA) {
            throw ApiException.validacao("fim", "O intervalo pode ter no máximo 31 dias.");
        }
        Usuario psicologa = buscarPsicologa(psicologaId);

        Instant agora = relogio.instant();
        Instant limiteAntecedencia = agora.plus(ANTECEDENCIA_MINIMA);
        List<Disponibilidade> faixas = disponibilidadeRepository.findByPsicologaId(psicologa.getId());

        // Sessões que já ocupam a agenda no período (uma consulta só, para todos os dias).
        Instant periodoInicio = inicio.atStartOfDay(Datas.FUSO).toInstant();
        Instant periodoFim = fim.plusDays(1).atStartOfDay(Datas.FUSO).toInstant();
        List<Sessao> ocupadas = sessaoRepository.ocupadasDaPsicologa(psicologa.getId(), periodoInicio, periodoFim);

        Set<LocalDate> feriados = new HashSet<>();
        for (int ano = inicio.getYear(); ano <= fim.getYear(); ano++) {
            feriados.addAll(feriadoService.feriadosDoAno(ano));
        }

        List<DiaHorariosResponse> dias = new ArrayList<>();
        for (LocalDate data = inicio; !data.isAfter(fim); data = data.plusDays(1)) {
            if (feriados.contains(data)) {
                dias.add(new DiaHorariosResponse(data, true, List.of()));
                continue;
            }
            DiaSemana diaSemana = DiaSemana.de(data.getDayOfWeek());
            Set<LocalTime> horarios = new TreeSet<>(); // TreeSet: sem repetidos e em ordem

            for (Disponibilidade faixa : faixas) {
                if (faixa.getDiaSemana() != diaSemana) {
                    continue;
                }
                // Blocos de 50 min a partir da hora de início, enquanto couberem na faixa.
                for (LocalTime h = faixa.getHoraInicio();
                     !h.plus(Sessao.DURACAO).isAfter(faixa.getHoraFim()) && !h.plus(Sessao.DURACAO).isBefore(h);
                     h = h.plus(Sessao.DURACAO)) {
                    Instant slotInicio = ZonedDateTime.of(data, h, Datas.FUSO).toInstant();
                    Instant slotFim = slotInicio.plus(Sessao.DURACAO);
                    boolean temAntecedencia = !slotInicio.isBefore(limiteAntecedencia);
                    boolean livre = ocupadas.stream().noneMatch(s -> s.getInicio().isBefore(slotFim)
                            && s.getFim().isAfter(slotInicio));
                    if (temAntecedencia && livre) {
                        horarios.add(h);
                    }
                }
            }
            dias.add(new DiaHorariosResponse(data, false, horarios.stream().map(LocalTime::toString).toList()));
        }
        return dias;
    }

    /** POST /sessoes (contrato 3.12): valida a RN01 de novo, porque o horário pode ter sido ocupado. */
    @Transactional
    public SessaoResponse agendar(Usuario paciente, SessaoRequest req) {
        // Trava a psicóloga até o fim da transação (ver UsuarioRepository.buscarParaAtualizar).
        Usuario psicologa = usuarioRepository.buscarParaAtualizar(req.psicologaId())
                .filter(u -> u.getPerfil() == Perfil.PSICOLOGA)
                .orElseThrow(() -> ApiException.naoEncontrado("Psicóloga não encontrada."));

        Instant inicio = req.inicio().toInstant().truncatedTo(ChronoUnit.MINUTES);
        Instant fim = inicio.plus(Sessao.DURACAO);
        ZonedDateTime inicioLocal = inicio.atZone(Datas.FUSO);

        if (inicio.isBefore(relogio.instant().plus(ANTECEDENCIA_MINIMA))) {
            throw ApiException.regraDeNegocio("ANTECEDENCIA_MINIMA",
                    "A sessão precisa ser agendada com pelo menos 2 horas de antecedência.");
        }
        if (feriadoService.ehFeriado(inicioLocal.toLocalDate())) {
            throw ApiException.regraDeNegocio("DATA_FERIADO", "Não há atendimento em feriados nacionais.");
        }
        if (!dentroDaDisponibilidade(psicologa, inicioLocal)) {
            throw ApiException.regraDeNegocio("FORA_DA_DISPONIBILIDADE",
                    "Este horário está fora dos horários de atendimento da psicóloga.");
        }
        if (!sessaoRepository.ocupadasDaPsicologa(psicologa.getId(), inicio, fim).isEmpty()
                || !sessaoRepository.ocupadasDoPaciente(paciente.getId(), inicio, fim).isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "HORARIO_OCUPADO",
                    "Este horário não está mais disponível. Escolha outro.");
        }

        Sessao sessao = sessaoRepository.save(new Sessao(paciente, psicologa, inicio));
        return SessaoResponse.de(sessao, relogio.instant());
    }

    /** A sessão inteira (início + 50 min) precisa caber numa faixa do dia da semana. */
    private boolean dentroDaDisponibilidade(Usuario psicologa, ZonedDateTime inicioLocal) {
        LocalTime horaInicio = inicioLocal.toLocalTime();
        LocalTime horaFim = horaInicio.plus(Sessao.DURACAO);
        if (horaFim.isBefore(horaInicio)) {
            return false; // passaria da meia-noite
        }
        DiaSemana dia = DiaSemana.de(inicioLocal.getDayOfWeek());
        return disponibilidadeRepository.findByPsicologaIdAndDiaSemana(psicologa.getId(), dia).stream()
                .anyMatch(f -> !horaInicio.isBefore(f.getHoraInicio()) && !horaFim.isAfter(f.getHoraFim()));
    }

    private Usuario buscarPsicologa(Long id) {
        return usuarioRepository.findById(id)
                .filter(u -> u.getPerfil() == Perfil.PSICOLOGA)
                .orElseThrow(() -> ApiException.naoEncontrado("Psicóloga não encontrada."));
    }
}

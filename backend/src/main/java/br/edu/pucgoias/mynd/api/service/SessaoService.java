package br.edu.pucgoias.mynd.api.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.dto.CancelamentoResponse;
import br.edu.pucgoias.mynd.api.dto.SessaoResponse;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.exception.ApiException;
import br.edu.pucgoias.mynd.api.repository.SessaoRepository;
import br.edu.pucgoias.mynd.api.util.Datas;

/**
 * Consulta de sessões (US08). Autorização por recurso (contrato 1.5):
 * o paciente só vê as próprias sessões e a psicóloga só vê as sessões dos seus pacientes.
 */
@Service
public class SessaoService {

    private final SessaoRepository sessaoRepository;
    private final Clock relogio;

    public SessaoService(SessaoRepository sessaoRepository, Clock relogio) {
        this.sessaoRepository = sessaoRepository;
        this.relogio = relogio;
    }

    /** Filtros do contrato 3.13. Todos são opcionais (null = sem filtro). */
    public record Filtros(StatusSessao status, LocalDate de, LocalDate ate, String ordem, Long pacienteId) {
    }

    /** GET /sessoes. O volume por usuário é pequeno, então filtramos em memória (mais simples de ler). */
    @Transactional(readOnly = true)
    public List<SessaoResponse> listar(Usuario usuario, Filtros f) {
        String ordem = f.ordem() == null ? "desc" : f.ordem().toLowerCase();
        if (!ordem.equals("asc") && !ordem.equals("desc")) {
            throw ApiException.validacao("ordem", "Use asc ou desc.");
        }
        Comparator<Sessao> porInicio = Comparator.comparing(Sessao::getInicio);
        if (ordem.equals("desc")) {
            porInicio = porInicio.reversed();
        }
        Instant de = f.de() == null ? null : f.de().atStartOfDay(Datas.FUSO).toInstant();
        Instant ate = f.ate() == null ? null : f.ate().plusDays(1).atStartOfDay(Datas.FUSO).toInstant();

        Stream<Sessao> sessoes = sessoesDoUsuario(usuario).stream();
        if (usuario.getPerfil() == Perfil.PSICOLOGA && f.pacienteId() != null) {
            sessoes = sessoes.filter(s -> s.getPaciente().getId().equals(f.pacienteId()));
        }
        Instant agora = relogio.instant();
        return sessoes
                .filter(s -> f.status() == null || s.getStatus() == f.status())
                .filter(s -> de == null || !s.getInicio().isBefore(de))
                .filter(s -> ate == null || s.getInicio().isBefore(ate))
                .sorted(porInicio)
                .map(s -> SessaoResponse.de(s, agora))
                .toList();
    }

    /** GET /sessoes/proxima: próxima sessão AGENDADA que ainda não terminou. */
    @Transactional(readOnly = true)
    public Optional<SessaoResponse> proxima(Usuario usuario) {
        Instant agora = relogio.instant();
        Optional<Sessao> proxima = usuario.getPerfil() == Perfil.PACIENTE
                ? sessaoRepository.findFirstByPacienteIdAndStatusAndFimAfterOrderByInicioAsc(
                        usuario.getId(), StatusSessao.AGENDADA, agora)
                : sessaoRepository.findFirstByPsicologaIdAndStatusAndFimAfterOrderByInicioAsc(
                        usuario.getId(), StatusSessao.AGENDADA, agora);
        return proxima.map(s -> SessaoResponse.de(s, agora));
    }

    /** GET /sessoes/{id}: 404 se não existe, 403 se o usuário não participa da sessão. */
    @Transactional(readOnly = true)
    public SessaoResponse buscar(Usuario usuario, Long id) {
        return SessaoResponse.de(buscarDoParticipante(usuario, id), relogio.instant());
    }

    /** RN02: cancelar com 24 horas ou mais de antecedência não gera penalidade. */
    static final Duration PRAZO_CANCELAMENTO = Duration.ofHours(24);

    /**
     * POST /sessoes/{id}/cancelar (contrato 3.17) — RN02:
     * 24h ou mais antes do início → CANCELADA; menos de 24h → CANCELAMENTO_TARDIO.
     * Quem decide o status final é a API, com o relógio do servidor.
     */
    @Transactional
    public CancelamentoResponse cancelar(Usuario paciente, Long id) {
        Sessao sessao = buscarDoParticipante(paciente, id);
        if (!sessao.getPaciente().getId().equals(paciente.getId())) {
            throw ApiException.acessoNegado();
        }
        if (sessao.getStatus() != StatusSessao.AGENDADA) {
            throw ApiException.regraDeNegocio("SESSAO_NAO_AGENDADA",
                    "Só é possível cancelar sessões agendadas.");
        }
        Instant agora = relogio.instant();
        boolean tardio = Duration.between(agora, sessao.getInicio()).compareTo(PRAZO_CANCELAMENTO) < 0;
        sessao.setStatus(tardio ? StatusSessao.CANCELAMENTO_TARDIO : StatusSessao.CANCELADA);
        // Sem save(): a entidade está "gerenciada" pela transação e a alteração é gravada no commit.
        return new CancelamentoResponse(SessaoResponse.de(sessao, agora), tardio);
    }

    /** Reaproveitado pelas próximas etapas (cancelar, status, evolução). */
    public Sessao buscarDoParticipante(Usuario usuario, Long id) {
        Sessao sessao = sessaoRepository.findById(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Sessão não encontrada."));
        if (!sessao.temParticipante(usuario)) {
            throw ApiException.acessoNegado();
        }
        return sessao;
    }

    private List<Sessao> sessoesDoUsuario(Usuario usuario) {
        return usuario.getPerfil() == Perfil.PACIENTE
                ? sessaoRepository.findByPacienteId(usuario.getId())
                : sessaoRepository.findByPsicologaId(usuario.getId());
    }
}

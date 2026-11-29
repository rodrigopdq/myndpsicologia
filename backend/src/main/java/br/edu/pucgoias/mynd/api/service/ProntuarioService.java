package br.edu.pucgoias.mynd.api.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.dto.EvolucaoRequest;
import br.edu.pucgoias.mynd.api.dto.EvolucaoResponse;
import br.edu.pucgoias.mynd.api.dto.PacienteResumoResponse;
import br.edu.pucgoias.mynd.api.dto.SessaoResponse;
import br.edu.pucgoias.mynd.api.entity.Evolucao;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.exception.ApiException;
import br.edu.pucgoias.mynd.api.repository.EvolucaoRepository;
import br.edu.pucgoias.mynd.api.repository.SessaoRepository;
import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;
import br.edu.pucgoias.mynd.api.util.Datas;
import br.edu.pucgoias.mynd.api.util.Textos;

/**
 * Prontuário (US14) — RN04:
 *  - só a psicóloga responsável pela sessão registra a evolução;
 *  - só em sessão REALIZADA (por isso existe o PATCH /sessoes/{id}/status);
 *  - exclusão só nas primeiras 24 horas; depois, só edição.
 * O que o paciente pode ver (apenas evoluções compartilhadas) fica no JornadaService.
 */
@Service
public class ProntuarioService {

    private final SessaoService sessaoService;
    private final SessaoRepository sessaoRepository;
    private final EvolucaoRepository evolucaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock relogio;

    public ProntuarioService(SessaoService sessaoService, SessaoRepository sessaoRepository,
                             EvolucaoRepository evolucaoRepository, UsuarioRepository usuarioRepository,
                             Clock relogio) {
        this.sessaoService = sessaoService;
        this.sessaoRepository = sessaoRepository;
        this.evolucaoRepository = evolucaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.relogio = relogio;
    }

    /** PATCH /sessoes/{id}/status (contrato 3.19): a psicóloga marca REALIZADA ou FALTA. */
    @Transactional
    public SessaoResponse alterarStatus(Usuario psicologa, Long sessaoId, StatusSessao novoStatus) {
        if (novoStatus != StatusSessao.REALIZADA && novoStatus != StatusSessao.FALTA) {
            throw ApiException.validacao("status", "Informe REALIZADA ou FALTA.");
        }
        Sessao sessao = sessaoDaPsicologa(psicologa, sessaoId);
        if (sessao.getStatus() != StatusSessao.AGENDADA) {
            throw ApiException.regraDeNegocio("SESSAO_NAO_AGENDADA", "Esta sessão foi cancelada ou já foi marcada.");
        }
        Instant agora = relogio.instant();
        if (agora.isBefore(sessao.getInicio())) {
            throw ApiException.regraDeNegocio("SESSAO_NAO_INICIADA", "A sessão ainda não começou.");
        }
        sessao.setStatus(novoStatus);
        return SessaoResponse.de(sessao, agora);
    }

    /** GET /pacientes (contrato 3.20): pacientes que têm ou tiveram sessão com a psicóloga. */
    @Transactional(readOnly = true)
    public List<PacienteResumoResponse> listarPacientes(Usuario psicologa, String busca) {
        Instant agora = relogio.instant();
        // Agrupa as sessões da psicóloga por paciente (LinkedHashMap mantém a ordem de inserção).
        Map<Usuario, List<Sessao>> porPaciente = new LinkedHashMap<>();
        for (Sessao s : sessaoRepository.findByPsicologaId(psicologa.getId())) {
            porPaciente.computeIfAbsent(s.getPaciente(), p -> new ArrayList<>()).add(s);
        }
        return porPaciente.entrySet().stream()
                .filter(e -> busca == null || Textos.contem(e.getKey().getNome(), busca))
                .map(e -> resumo(e.getKey(), e.getValue(), agora))
                .sorted(Comparator.comparing(p -> Textos.normalizar(p.nome())))
                .toList();
    }

    /**
     * totalSessoes e ultimaSessao consideram as sessões REALIZADAS;
     * proximaSessao é a próxima AGENDADA que ainda não começou.
     */
    private PacienteResumoResponse resumo(Usuario paciente, List<Sessao> sessoes, Instant agora) {
        List<Sessao> realizadas = sessoes.stream().filter(s -> s.getStatus() == StatusSessao.REALIZADA).toList();
        LocalDate ultima = realizadas.stream().map(Sessao::getInicio).max(Comparator.naturalOrder())
                .map(i -> i.atZone(Datas.FUSO).toLocalDate()).orElse(null);
        OffsetDateTime proxima = sessoes.stream()
                .filter(s -> s.getStatus() == StatusSessao.AGENDADA && s.getInicio().isAfter(agora))
                .map(Sessao::getInicio).min(Comparator.naturalOrder())
                .map(Datas::noFusoDoNegocio).orElse(null);
        return new PacienteResumoResponse(paciente.getId(), paciente.getNome(), realizadas.size(), ultima, proxima);
    }

    /** GET /pacientes/{id}/evolucoes (contrato 3.21). */
    @Transactional(readOnly = true)
    public List<EvolucaoResponse> listarEvolucoes(Usuario psicologa, Long pacienteId) {
        usuarioRepository.findById(pacienteId)
                .filter(u -> u.getPerfil() == Perfil.PACIENTE)
                .orElseThrow(() -> ApiException.naoEncontrado("Paciente não encontrado."));
        boolean ehPacienteDela = sessaoRepository.findByPsicologaId(psicologa.getId()).stream()
                .anyMatch(s -> s.getPaciente().getId().equals(pacienteId));
        if (!ehPacienteDela) {
            throw ApiException.acessoNegado();
        }
        Instant agora = relogio.instant();
        return evolucaoRepository
                .findBySessaoPsicologaIdAndSessaoPacienteIdOrderBySessaoInicioDesc(psicologa.getId(), pacienteId)
                .stream().map(e -> EvolucaoResponse.de(e, agora)).toList();
    }

    /** POST /sessoes/{id}/evolucao (contrato 3.22). */
    @Transactional
    public EvolucaoResponse registrar(Usuario psicologa, Long sessaoId, EvolucaoRequest req) {
        Sessao sessao = sessaoDaPsicologa(psicologa, sessaoId);
        if (sessao.getStatus() != StatusSessao.REALIZADA) {
            throw ApiException.regraDeNegocio("SESSAO_NAO_REALIZADA",
                    "A evolução só pode ser registrada em sessão realizada.");
        }
        if (evolucaoRepository.existsBySessaoId(sessaoId)) {
            throw new ApiException(HttpStatus.CONFLICT, "EVOLUCAO_JA_REGISTRADA",
                    "Esta sessão já tem evolução. Edite a existente.");
        }
        Instant agora = relogio.instant();
        Evolucao evolucao = new Evolucao(sessao, req.texto().trim(), req.compartilhadaOuFalse(), agora);
        return EvolucaoResponse.de(evolucaoRepository.save(evolucao), agora);
    }

    /** PUT /evolucoes/{id} (contrato 3.23): pode editar a qualquer momento. */
    @Transactional
    public EvolucaoResponse atualizar(Usuario psicologa, Long id, EvolucaoRequest req) {
        Evolucao evolucao = evolucaoDaPsicologa(psicologa, id);
        Instant agora = relogio.instant();
        evolucao.atualizar(req.texto().trim(), req.compartilhadaOuFalse(), agora);
        return EvolucaoResponse.de(evolucao, agora);
    }

    /** DELETE /evolucoes/{id} (contrato 3.24): só nas primeiras 24 horas. */
    @Transactional
    public void excluir(Usuario psicologa, Long id) {
        Evolucao evolucao = evolucaoDaPsicologa(psicologa, id);
        if (!EvolucaoResponse.de(evolucao, relogio.instant()).podeExcluir()) {
            throw ApiException.regraDeNegocio("PRAZO_EXCLUSAO_EXPIRADO",
                    "A evolução só pode ser excluída nas primeiras 24 horas. Ainda é possível editá-la.");
        }
        evolucaoRepository.delete(evolucao);
    }

    /** 404 se a sessão não existe; 403 se não é desta psicóloga. */
    private Sessao sessaoDaPsicologa(Usuario psicologa, Long sessaoId) {
        Sessao sessao = sessaoService.buscarDoParticipante(psicologa, sessaoId);
        if (!sessao.getPsicologa().getId().equals(psicologa.getId())) {
            throw ApiException.acessoNegado();
        }
        return sessao;
    }

    private Evolucao evolucaoDaPsicologa(Usuario psicologa, Long id) {
        Evolucao evolucao = evolucaoRepository.findById(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Evolução não encontrada."));
        if (!evolucao.getSessao().getPsicologa().getId().equals(psicologa.getId())) {
            throw ApiException.acessoNegado();
        }
        return evolucao;
    }
}

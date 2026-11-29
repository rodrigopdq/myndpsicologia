package br.edu.pucgoias.mynd.api.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.dto.JornadaResponse;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.repository.EvolucaoRepository;
import br.edu.pucgoias.mynd.api.repository.SessaoRepository;
import br.edu.pucgoias.mynd.api.util.Datas;

/** Tela "Minha jornada" do paciente (US15, contrato 3.25). */
@Service
public class JornadaService {

    /** Quantas sessões recentes entram no cálculo da frequência. */
    static final int SESSOES_PARA_FREQUENCIA = 5;

    private final SessaoRepository sessaoRepository;
    private final EvolucaoRepository evolucaoRepository;
    private final Clock relogio;

    public JornadaService(SessaoRepository sessaoRepository, EvolucaoRepository evolucaoRepository, Clock relogio) {
        this.sessaoRepository = sessaoRepository;
        this.evolucaoRepository = evolucaoRepository;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public JornadaResponse jornada(Usuario paciente) {
        Instant agora = relogio.instant();
        List<Sessao> sessoes = sessaoRepository.findByPacienteId(paciente.getId());

        List<Instant> realizadas = sessoes.stream()
                .filter(s -> s.getStatus() == StatusSessao.REALIZADA)
                .map(Sessao::getInicio)
                .sorted()
                .toList();

        LocalDate inicioProcesso = realizadas.isEmpty() ? null
                : realizadas.get(0).atZone(Datas.FUSO).toLocalDate();

        OffsetDateTime proxima = sessoes.stream()
                .filter(s -> s.getStatus() == StatusSessao.AGENDADA && s.getInicio().isAfter(agora))
                .map(Sessao::getInicio)
                .min(Comparator.naturalOrder())
                .map(Datas::noFusoDoNegocio)
                .orElse(null);

        // RN04: o paciente vê apenas as evoluções que a psicóloga marcou como compartilhadas.
        List<JornadaResponse.EvolucaoJornada> evolucoes = evolucaoRepository
                .findBySessaoPacienteIdAndCompartilhadaTrueOrderBySessaoInicioDesc(paciente.getId()).stream()
                .map(e -> new JornadaResponse.EvolucaoJornada(e.getId(),
                        e.getSessao().getInicio().atZone(Datas.FUSO).toLocalDate(), e.getTexto()))
                .toList();

        return new JornadaResponse(realizadas.size(), inicioProcesso, frequencia(realizadas), proxima, evolucoes);
    }

    /**
     * Média de dias entre as últimas sessões realizadas:
     * até 9 dias → SEMANAL; até 18 → QUINZENAL; acima → MENSAL; menos de 2 sessões → null.
     */
    static String frequencia(List<Instant> realizadasEmOrdem) {
        if (realizadasEmOrdem.size() < 2) {
            return null;
        }
        List<Instant> ultimas = realizadasEmOrdem.subList(
                Math.max(0, realizadasEmOrdem.size() - SESSOES_PARA_FREQUENCIA), realizadasEmOrdem.size());
        Duration total = Duration.between(ultimas.get(0), ultimas.get(ultimas.size() - 1));
        double mediaDias = total.toHours() / 24.0 / (ultimas.size() - 1);
        if (mediaDias <= 9) {
            return "SEMANAL";
        }
        if (mediaDias <= 18) {
            return "QUINZENAL";
        }
        return "MENSAL";
    }
}

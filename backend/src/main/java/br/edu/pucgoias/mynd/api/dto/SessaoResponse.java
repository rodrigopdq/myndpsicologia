package br.edu.pucgoias.mynd.api.dto;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;

import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import br.edu.pucgoias.mynd.api.util.Datas;

/** Objeto "Sessao" do contrato (2.3). */
public record SessaoResponse(
        Long id,
        OffsetDateTime inicio,
        OffsetDateTime fim,
        StatusSessao status,
        PacienteResumo paciente,
        PsicologaResumo psicologa,
        boolean salaAberta) {

    public record PacienteResumo(Long id, String nome) {
    }

    public record PsicologaResumo(Long id, String nome, String crp) {
    }

    /** A sala abre 10 minutos antes do início (RN03). */
    private static final Duration ANTECEDENCIA_SALA = Duration.ofMinutes(10);

    /**
     * @param agora usado para calcular salaAberta no momento da resposta:
     *              sessão AGENDADA, de 10 min antes do início até o fim.
     */
    public static SessaoResponse de(Sessao s, Instant agora) {
        boolean salaAberta = s.getStatus() == StatusSessao.AGENDADA
                && !agora.isBefore(s.getInicio().minus(ANTECEDENCIA_SALA))
                && !agora.isAfter(s.getFim());
        return new SessaoResponse(
                s.getId(),
                Datas.noFusoDoNegocio(s.getInicio()),
                Datas.noFusoDoNegocio(s.getFim()),
                s.getStatus(),
                new PacienteResumo(s.getPaciente().getId(), s.getPaciente().getNome()),
                new PsicologaResumo(s.getPsicologa().getId(), s.getPsicologa().getNome(), s.getPsicologa().getCrp()),
                salaAberta);
    }
}

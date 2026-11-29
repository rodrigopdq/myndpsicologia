package br.edu.pucgoias.mynd.api.dto;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import br.edu.pucgoias.mynd.api.entity.Evolucao;
import br.edu.pucgoias.mynd.api.util.Datas;

/** Objeto "Evolucao" do contrato (2.5). */
public record EvolucaoResponse(
        Long id,
        Long sessaoId,
        LocalDate dataSessao,
        String texto,
        boolean compartilhada,
        OffsetDateTime criadaEm,
        OffsetDateTime atualizadaEm,
        boolean podeExcluir) {

    /** RN04: exclusão só nas primeiras 24 horas após o registro. */
    public static final Duration PRAZO_EXCLUSAO = Duration.ofHours(24);

    public static EvolucaoResponse de(Evolucao e, Instant agora) {
        boolean podeExcluir = !agora.isAfter(e.getCriadaEm().plus(PRAZO_EXCLUSAO));
        return new EvolucaoResponse(
                e.getId(),
                e.getSessao().getId(),
                e.getSessao().getInicio().atZone(Datas.FUSO).toLocalDate(),
                e.getTexto(),
                e.isCompartilhada(),
                Datas.noFusoDoNegocio(e.getCriadaEm()),
                Datas.noFusoDoNegocio(e.getAtualizadaEm()),
                podeExcluir);
    }
}

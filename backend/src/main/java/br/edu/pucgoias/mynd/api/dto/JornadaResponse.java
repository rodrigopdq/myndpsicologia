package br.edu.pucgoias.mynd.api.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/** Resposta de GET /jornada (contrato 3.25). */
public record JornadaResponse(
        int totalSessoes,
        LocalDate inicioProcesso,
        String frequencia,
        OffsetDateTime proximaSessao,
        List<EvolucaoJornada> evolucoes) {

    /** Versão reduzida da evolução: o paciente vê só a data e o texto. */
    public record EvolucaoJornada(Long id, LocalDate dataSessao, String texto) {
    }
}

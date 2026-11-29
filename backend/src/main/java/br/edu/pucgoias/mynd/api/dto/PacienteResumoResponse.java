package br.edu.pucgoias.mynd.api.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Item de GET /pacientes (contrato 3.20). proximaSessao é null quando não há sessão agendada. */
public record PacienteResumoResponse(Long id, String nome, int totalSessoes, LocalDate ultimaSessao,
                                     OffsetDateTime proximaSessao) {
}

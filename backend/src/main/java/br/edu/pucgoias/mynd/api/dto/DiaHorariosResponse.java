package br.edu.pucgoias.mynd.api.dto;

import java.time.LocalDate;
import java.util.List;

/** Um dia da resposta de GET /psicologas/{id}/horarios-livres (contrato 3.11). */
public record DiaHorariosResponse(LocalDate data, boolean feriado, List<String> horarios) {
}

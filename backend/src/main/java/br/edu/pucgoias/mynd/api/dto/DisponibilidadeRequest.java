package br.edu.pucgoias.mynd.api.dto;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.edu.pucgoias.mynd.api.entity.DiaSemana;
import jakarta.validation.constraints.NotNull;

/** Corpo do POST e do PUT /disponibilidades (contrato 3.7). */
public record DisponibilidadeRequest(

        @NotNull(message = "Informe o dia da semana.")
        DiaSemana diaSemana,

        @NotNull(message = "Informe a hora de início.")
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaInicio,

        @NotNull(message = "Informe a hora de fim.")
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaFim) {
}

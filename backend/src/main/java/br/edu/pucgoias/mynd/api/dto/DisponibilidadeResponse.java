package br.edu.pucgoias.mynd.api.dto;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.edu.pucgoias.mynd.api.entity.DiaSemana;
import br.edu.pucgoias.mynd.api.entity.Disponibilidade;

/** Objeto "Disponibilidade" do contrato (2.4). */
public record DisponibilidadeResponse(
        Long id,
        DiaSemana diaSemana,
        @JsonFormat(pattern = "HH:mm") LocalTime horaInicio,
        @JsonFormat(pattern = "HH:mm") LocalTime horaFim) {

    public static DisponibilidadeResponse de(Disponibilidade d) {
        return new DisponibilidadeResponse(d.getId(), d.getDiaSemana(), d.getHoraInicio(), d.getHoraFim());
    }
}

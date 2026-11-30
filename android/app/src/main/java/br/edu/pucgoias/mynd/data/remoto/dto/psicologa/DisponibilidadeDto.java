package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

import java.time.LocalTime;

/**
 * Faixa de atendimento (contrato 2.4). A mesma classe serve de resposta e de corpo do POST/PUT
 * (no corpo o id fica 0 e o Gson o envia, mas a API ignora).
 */
public class DisponibilidadeDto {
    public long id;
    /** SEGUNDA, TERCA, ..., DOMINGO. */
    public String diaSemana;
    /** Viaja como "08:00"; o Gson converte (AdaptadorDeTexto). */
    public LocalTime horaInicio;
    public LocalTime horaFim;

    public DisponibilidadeDto() {
    }

    public DisponibilidadeDto(String diaSemana, LocalTime horaInicio, LocalTime horaFim) {
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }
}

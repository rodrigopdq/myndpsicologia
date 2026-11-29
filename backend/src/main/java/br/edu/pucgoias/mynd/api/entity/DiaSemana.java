package br.edu.pucgoias.mynd.api.entity;

import java.time.DayOfWeek;

/** Dias da semana do contrato (1.3), na ordem de domingo a sábado. */
public enum DiaSemana {
    DOMINGO, SEGUNDA, TERCA, QUARTA, QUINTA, SEXTA, SABADO;

    /** Converte o DayOfWeek do Java (MONDAY...) para o nosso enum. */
    public static DiaSemana de(DayOfWeek dia) {
        return switch (dia) {
            case SUNDAY -> DOMINGO;
            case MONDAY -> SEGUNDA;
            case TUESDAY -> TERCA;
            case WEDNESDAY -> QUARTA;
            case THURSDAY -> QUINTA;
            case FRIDAY -> SEXTA;
            case SATURDAY -> SABADO;
        };
    }
}

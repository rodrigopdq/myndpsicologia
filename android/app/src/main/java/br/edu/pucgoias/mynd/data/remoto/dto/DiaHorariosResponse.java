package br.edu.pucgoias.mynd.data.remoto.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Um dia de GET /psicologas/{id}/horarios-livres (contrato 3.10).
 * A API já aplica a RN01: só vêm horários livres, com 2 h de antecedência e fora de feriado.
 */
public class DiaHorariosResponse {

    public LocalDate data;
    /** Feriado nacional (BrasilAPI): a lista de horários vem vazia. */
    public boolean feriado;
    /** Início de cada sessão livre, ex.: "08:00", "08:50". */
    public List<String> horarios;
}
package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

import java.time.OffsetDateTime;

/** Objeto Sessao do contrato (2.3), como a psicóloga recebe. */
public class SessaoDto {

    public static final String AGENDADA = "AGENDADA";
    public static final String REALIZADA = "REALIZADA";
    public static final String FALTA = "FALTA";

    public long id;
    /** Ex.: "2026-12-04T15:30:00-03:00". */
    public String inicio;
    public String fim;
    /** AGENDADA, REALIZADA, CANCELADA, CANCELAMENTO_TARDIO ou FALTA. */
    public String status;
    public PessoaResumo paciente;
    public PessoaResumo psicologa;

    public OffsetDateTime getInicio() {
        return OffsetDateTime.parse(inicio);
    }

    public OffsetDateTime getFim() {
        return OffsetDateTime.parse(fim);
    }

    /** Só dá para marcar REALIZADA ou FALTA numa sessão agendada que já começou (contrato 3.19). */
    public boolean podeMarcarPresenca() {
        return AGENDADA.equals(status) && !getInicio().isAfter(OffsetDateTime.now());
    }
}

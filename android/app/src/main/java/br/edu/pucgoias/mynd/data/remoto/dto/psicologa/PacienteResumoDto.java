package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Item do GET /pacientes (contrato 3.20). */
public class PacienteResumoDto {
    public long id;
    public String nome;
    /** Sessões REALIZADAS com a psicóloga logada. */
    public int totalSessoes;
    /** null se ainda não houve sessão realizada. */
    public LocalDate ultimaSessao;
    /** null quando não há sessão agendada. */
    public OffsetDateTime proximaSessao;
}

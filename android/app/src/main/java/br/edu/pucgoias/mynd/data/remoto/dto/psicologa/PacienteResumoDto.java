package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

/** Item do GET /pacientes (contrato 3.20). */
public class PacienteResumoDto {
    public long id;
    public String nome;
    /** Sessões REALIZADAS com a psicóloga logada. */
    public int totalSessoes;
    /** "2026-11-27" ou null. */
    public String ultimaSessao;
    /** "2026-12-04T15:30:00-03:00" ou null. */
    public String proximaSessao;
}

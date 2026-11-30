package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

/** Registro do prontuário (contrato 2.5). */
public class EvolucaoDto {
    public long id;
    public long sessaoId;
    /** "2026-12-04". */
    public String dataSessao;
    public String texto;
    /** true: o paciente vê na Jornada. */
    public boolean compartilhada;
    public String criadaEm;
    public String atualizadaEm;
    /** RN04: true só nas primeiras 24 horas. Quem calcula é a API. */
    public boolean podeExcluir;
}

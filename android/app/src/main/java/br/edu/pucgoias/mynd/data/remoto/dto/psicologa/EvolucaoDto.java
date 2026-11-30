package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Registro do prontuário (contrato 2.5). */
public class EvolucaoDto {
    public long id;
    public long sessaoId;
    public LocalDate dataSessao;
    public String texto;
    /** true: o paciente vê na Jornada. */
    public boolean compartilhada;
    public OffsetDateTime criadaEm;
    public OffsetDateTime atualizadaEm;
    /** RN04: true só nas primeiras 24 horas. Quem calcula é a API. */
    public boolean podeExcluir;
}

package br.edu.pucgoias.mynd.data.remoto.dto;

import java.time.OffsetDateTime;

/** Corpo do POST /sessoes (contrato 3.12): o paciente agenda com uma psicóloga. */
public class SessaoRequest {

    public final long psicologaId;
    /** Com fuso de Brasília; o AdaptadorDeTexto converte para texto ISO. */
    public final OffsetDateTime inicio;

    public SessaoRequest(long psicologaId, OffsetDateTime inicio) {
        this.psicologaId = psicologaId;
        this.inicio = inicio;
    }
}
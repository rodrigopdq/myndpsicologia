package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

/** Corpo do PATCH /sessoes/{id}/status (contrato 3.19): REALIZADA ou FALTA. */
public class StatusRequest {
    public final String status;

    public StatusRequest(String status) {
        this.status = status;
    }
}

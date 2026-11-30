package br.edu.pucgoias.mynd.data.remoto.dto.psicologa;

/** Corpo do POST /sessoes/{id}/evolucao e do PUT /evolucoes/{id} (contrato 3.22 e 3.23). */
public class EvolucaoRequest {
    public final String texto;
    public final boolean compartilhada;

    public EvolucaoRequest(String texto, boolean compartilhada) {
        this.texto = texto;
        this.compartilhada = compartilhada;
    }
}

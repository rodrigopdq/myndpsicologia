package br.edu.pucgoias.mynd.api.entity;

/** Situação da sessão (contrato 2.3). */
public enum StatusSessao {
    AGENDADA,
    REALIZADA,
    CANCELADA,
    CANCELAMENTO_TARDIO,
    FALTA;

    /** Sessões canceladas liberam o horário; as demais ocupam a agenda. */
    public boolean ocupaHorario() {
        return this != CANCELADA && this != CANCELAMENTO_TARDIO;
    }
}

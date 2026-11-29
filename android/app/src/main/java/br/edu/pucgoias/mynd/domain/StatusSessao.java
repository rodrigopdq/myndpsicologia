package br.edu.pucgoias.mynd.domain;

public enum StatusSessao {
    AGENDADA,
    REALIZADA,
    CANCELADA,
    CANCELAMENTO_TARDIO,
    FALTA;

    public boolean ehCancelamento() {
        return this == CANCELADA || this == CANCELAMENTO_TARDIO;
    }
}
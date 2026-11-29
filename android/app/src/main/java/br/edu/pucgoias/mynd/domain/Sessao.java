package br.edu.pucgoias.mynd.domain;

import java.time.LocalDateTime;

public class Sessao {

    private final long id;
    private final LocalDateTime inicio;
    private final LocalDateTime fim;
    private final String nomePsicologa;
    private final StatusSessao status;

    public Sessao(long id, LocalDateTime inicio, LocalDateTime fim,
                  String nomePsicologa, StatusSessao status) {
        this.id = id;
        this.inicio = inicio;
        this.fim = fim;
        this.nomePsicologa = nomePsicologa;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public String getNomePsicologa() {
        return nomePsicologa;
    }

    public StatusSessao getStatus() {
        return status;
    }
}
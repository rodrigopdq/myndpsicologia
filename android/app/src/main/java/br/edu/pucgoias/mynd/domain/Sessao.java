package br.edu.pucgoias.mynd.domain;

import java.time.LocalDateTime;

/** Sessão de terapia como as telas do paciente usam (horário de Brasília, sem fuso). */
public class Sessao {

    private final long id;
    private final LocalDateTime inicio;
    private final LocalDateTime fim;
    private final String nomePsicologa;
    private final String crpPsicologa;
    private final StatusSessao status;

    public Sessao(long id, LocalDateTime inicio, LocalDateTime fim,
                  String nomePsicologa, String crpPsicologa, StatusSessao status) {
        this.id = id;
        this.inicio = inicio;
        this.fim = fim;
        this.nomePsicologa = nomePsicologa;
        this.crpPsicologa = crpPsicologa;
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

    public String getCrpPsicologa() {
        return crpPsicologa;
    }

    public StatusSessao getStatus() {
        return status;
    }
}
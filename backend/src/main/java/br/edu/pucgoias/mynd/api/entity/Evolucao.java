package br.edu.pucgoias.mynd.api.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Registro de evolução do prontuário: o que a psicóloga anotou sobre uma sessão realizada.
 * Uma evolução por sessão (OneToOne com unique). Se "compartilhada", o paciente vê na jornada.
 */
@Entity
@Table(name = "evolucoes")
public class Evolucao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "sessao_id", unique = true)
    private Sessao sessao;

    @Column(nullable = false, columnDefinition = "text")
    private String texto;

    @Column(nullable = false)
    private boolean compartilhada;

    @Column(name = "criada_em", nullable = false, updatable = false)
    private Instant criadaEm;

    @Column(name = "atualizada_em", nullable = false)
    private Instant atualizadaEm;

    public Evolucao() {
    }

    public Evolucao(Sessao sessao, String texto, boolean compartilhada, Instant agora) {
        this.sessao = sessao;
        this.texto = texto;
        this.compartilhada = compartilhada;
        this.criadaEm = agora;
        this.atualizadaEm = agora;
    }

    public void atualizar(String texto, boolean compartilhada, Instant agora) {
        this.texto = texto;
        this.compartilhada = compartilhada;
        this.atualizadaEm = agora;
    }

    public Long getId() { return id; }
    public Sessao getSessao() { return sessao; }
    public String getTexto() { return texto; }
    public boolean isCompartilhada() { return compartilhada; }
    public Instant getCriadaEm() { return criadaEm; }
    public Instant getAtualizadaEm() { return atualizadaEm; }
}

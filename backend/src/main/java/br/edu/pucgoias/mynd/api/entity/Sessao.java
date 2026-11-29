package br.edu.pucgoias.mynd.api.entity;

import java.time.Duration;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Sessão de atendimento entre um paciente e uma psicóloga. Sempre dura 50 minutos. */
@Entity
@Table(name = "sessoes")
public class Sessao {

    public static final Duration DURACAO = Duration.ofMinutes(50);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id")
    private Usuario paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "psicologa_id")
    private Usuario psicologa;

    /** Instante de início, guardado em UTC; convertido para -03:00 na resposta. */
    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSessao status;

    public Sessao() {
    }

    public Sessao(Usuario paciente, Usuario psicologa, Instant inicio) {
        this.paciente = paciente;
        this.psicologa = psicologa;
        this.inicio = inicio;
        this.fim = inicio.plus(DURACAO);
        this.status = StatusSessao.AGENDADA;
    }

    /** O usuário é o paciente ou a psicóloga desta sessão? */
    public boolean temParticipante(Usuario usuario) {
        return paciente.getId().equals(usuario.getId()) || psicologa.getId().equals(usuario.getId());
    }

    public Long getId() { return id; }
    public Usuario getPaciente() { return paciente; }
    public Usuario getPsicologa() { return psicologa; }
    public Instant getInicio() { return inicio; }
    public Instant getFim() { return fim; }
    public StatusSessao getStatus() { return status; }
    public void setStatus(StatusSessao status) { this.status = status; }
}

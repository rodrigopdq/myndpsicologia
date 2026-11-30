package br.edu.pucgoias.mynd.data.remoto.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/** Resposta do GET /jornada (contrato 3.25): resumo do processo do paciente. */
public class JornadaResponse {

    public int totalSessoes;
    /** Data da primeira sessão realizada; null se ainda não houve nenhuma. */
    public LocalDate inicioProcesso;
    /** SEMANAL, QUINZENAL, MENSAL ou null (menos de 2 sessões). */
    public String frequencia;
    /** null quando não há sessão agendada. */
    public OffsetDateTime proximaSessao;
    /** RN04: só as evoluções que a psicóloga marcou como compartilhadas. */
    public List<Evolucao> evolucoes;

    /** Versão reduzida da evolução: o paciente vê só a data e o texto. */
    public static class Evolucao {
        public long id;
        public LocalDate dataSessao;
        public String texto;
    }
}
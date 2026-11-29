package br.edu.pucgoias.mynd.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Testes do cálculo de frequência da "Minha jornada" (contrato 3.25). */
class JornadaServiceTest {

    private static final Instant BASE = Instant.parse("2026-10-01T18:00:00Z");

    private List<Instant> sessoesACada(int dias, int quantidade) {
        return java.util.stream.IntStream.range(0, quantidade)
                .mapToObj(i -> BASE.plus(Duration.ofDays((long) dias * i))).toList();
    }

    @Test
    void menosDeDuasSessoesNaoTemFrequencia() {
        assertNull(JornadaService.frequencia(sessoesACada(7, 1)));
    }

    @Test
    void ateNoveDiasEhSemanal() {
        assertEquals("SEMANAL", JornadaService.frequencia(sessoesACada(7, 4)));
        assertEquals("SEMANAL", JornadaService.frequencia(sessoesACada(9, 3)));
    }

    @Test
    void ateDezoitoDiasEhQuinzenal() {
        assertEquals("QUINZENAL", JornadaService.frequencia(sessoesACada(14, 3)));
    }

    @Test
    void acimaDeDezoitoDiasEhMensal() {
        assertEquals("MENSAL", JornadaService.frequencia(sessoesACada(30, 3)));
    }
}

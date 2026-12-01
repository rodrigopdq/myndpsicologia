package br.edu.pucgoias.mynd.lembrete;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.domain.StatusSessao;

/**
 * Agenda e cancela o lembrete de cada sessão (R8, critério da US13).
 * Cada sessão tem no máximo um lembrete, identificado pelo id dela.
 */
public final class Lembretes {

    /** Quanto tempo antes do início o lembrete aparece. */
    private static final Duration ANTECEDENCIA = Duration.ofHours(1);
    private static final ZoneId FUSO_DO_NEGOCIO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String TAG = "lembrete_sessao";

    private Lembretes() {
    }

    /** Programa (ou reprograma) o lembrete de uma sessão agendada. */
    public static void agendar(Context contexto, Sessao sessao) {
        if (sessao.getStatus() != StatusSessao.AGENDADA) {
            cancelar(contexto, sessao.getId());
            return;
        }

        Instant quando = sessao.getInicio().atZone(FUSO_DO_NEGOCIO).toInstant().minus(ANTECEDENCIA);
        Duration espera = Duration.between(Instant.now(), quando);
        if (espera.isNegative()) {
            return; // faltando menos de 1 h, o horário do lembrete já passou
        }

        Data dados = new Data.Builder()
                .putLong(LembreteWorker.CHAVE_SESSAO_ID, sessao.getId())
                .putString(LembreteWorker.CHAVE_PSICOLOGA, sessao.getNomePsicologa())
                .putString(LembreteWorker.CHAVE_HORA, FORMATO_HORA.format(sessao.getInicio()))
                .build();

        OneTimeWorkRequest pedido = new OneTimeWorkRequest.Builder(LembreteWorker.class)
                .setInitialDelay(espera.toMillis(), TimeUnit.MILLISECONDS)
                .setInputData(dados)
                .addTag(TAG)
                .build();

        // REPLACE: se já havia lembrete para esta sessão, troca pelo novo (nunca duplica).
        WorkManager.getInstance(contexto)
                .enqueueUniqueWork(nome(sessao.getId()), ExistingWorkPolicy.REPLACE, pedido);
    }

    /** Sessão cancelada: o lembrete some (critério da US13). */
    public static void cancelar(Context contexto, long sessaoId) {
        WorkManager.getInstance(contexto).cancelUniqueWork(nome(sessaoId));
    }

    /** Acerta os lembretes com a lista que veio da API (ex.: agendou ou cancelou em outro aparelho). */
    public static void sincronizar(Context contexto, List<Sessao> sessoes) {
        for (Sessao sessao : sessoes) {
            agendar(contexto, sessao);
        }
    }

    /** Logout: nenhum lembrete do usuário anterior pode aparecer para o próximo. */
    public static void cancelarTodos(Context contexto) {
        WorkManager.getInstance(contexto).cancelAllWorkByTag(TAG);
    }

    private static String nome(long sessaoId) {
        return "lembrete_sessao_" + sessaoId;
    }
}
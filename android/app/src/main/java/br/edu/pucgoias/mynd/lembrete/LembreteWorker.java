package br.edu.pucgoias.mynd.lembrete;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.ui.auth.LoginActivity;

/**
 * Executado pelo WorkManager 1 hora antes da sessão (R8): mostra a notificação de lembrete.
 * Roda mesmo com o app fechado; o Android escolhe o momento exato (pode atrasar alguns minutos).
 */
public class LembreteWorker extends Worker {

    static final String CANAL = "lembretes_sessao";
    static final String CHAVE_SESSAO_ID = "sessao_id";
    static final String CHAVE_PSICOLOGA = "psicologa";
    static final String CHAVE_HORA = "hora";

    public LembreteWorker(@NonNull Context context, @NonNull WorkerParameters parametros) {
        super(context, parametros);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context contexto = getApplicationContext();

        // Saiu da conta ou recusou a permissão: não há o que avisar.
        if (!new UsuarioLogado(contexto).estaLogado() || !podeNotificar(contexto)) {
            return Result.success();
        }

        long sessaoId = getInputData().getLong(CHAVE_SESSAO_ID, 0);
        String psicologa = getInputData().getString(CHAVE_PSICOLOGA);
        String hora = getInputData().getString(CHAVE_HORA);

        criarCanal(contexto);
        mostrar(contexto, sessaoId, psicologa, hora);
        return Result.success();
    }

    private void mostrar(Context contexto, long sessaoId, String psicologa, String hora) {
        // Toque na notificação abre o app; o Login manda direto para o Início se já estiver logado.
        Intent abrir = new Intent(contexto, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent aoTocar = PendingIntent.getActivity(contexto, (int) sessaoId, abrir,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String texto = contexto.getString(R.string.lembrete_texto, psicologa, hora);

        // Na tela bloqueada aparece só um aviso genérico: dado de saúde é sensível (LGPD).
        Notification versaoPublica = new NotificationCompat.Builder(contexto, CANAL)
                .setSmallIcon(R.drawable.ic_relogio)
                .setContentTitle(contexto.getString(R.string.app_name))
                .setContentText(contexto.getString(R.string.lembrete_texto_publico))
                .build();

        Notification notificacao = new NotificationCompat.Builder(contexto, CANAL)
                .setSmallIcon(R.drawable.ic_relogio)
                .setContentTitle(contexto.getString(R.string.lembrete_titulo))
                .setContentText(texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(versaoPublica)
                .setContentIntent(aoTocar)
                .setAutoCancel(true)
                .build();

        if (podeNotificar(contexto)) {
            NotificationManagerCompat.from(contexto).notify((int) sessaoId, notificacao);
        }
    }

    /** No Android 13+ a pessoa precisa ter aceitado a permissão; antes disso ela já vem liberada. */
    static boolean podeNotificar(Context contexto) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Desde o Android 8 toda notificação pertence a um canal, que a pessoa pode desligar nas configurações. */
    private void criarCanal(Context contexto) {
        NotificationChannel canal = new NotificationChannel(CANAL,
                contexto.getString(R.string.lembrete_canal_nome), NotificationManager.IMPORTANCE_DEFAULT);
        canal.setDescription(contexto.getString(R.string.lembrete_canal_descricao));
        contexto.getSystemService(NotificationManager.class).createNotificationChannel(canal);
    }
}
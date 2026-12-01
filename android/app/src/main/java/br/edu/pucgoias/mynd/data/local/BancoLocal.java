package br.edu.pucgoias.mynd.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Banco SQLite do aparelho (R5). Uma instância só para o app inteiro.
 * Fica na área privada do app; o backup está desligado no manifest (allowBackup=false).
 */
@Database(entities = {SessaoEntity.class}, version = 1, exportSchema = false)
public abstract class BancoLocal extends RoomDatabase {

    /** Fila de segundo plano para o banco: o Room não deixa consultar na thread da tela. */
    public static final ExecutorService DISCO = Executors.newSingleThreadExecutor();

    private static volatile BancoLocal instancia;

    public abstract SessaoDao sessaoDao();

    public static BancoLocal get(Context context) {
        if (instancia == null) {
            synchronized (BancoLocal.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(context.getApplicationContext(),
                            BancoLocal.class, "mynd.db").build();
                }
            }
        }
        return instancia;
    }

    /** Logout: apaga a cópia local para o próximo usuário do aparelho não ver nada (LGPD). */
    public static void apagarDadosDoUsuario(Context context) {
        BancoLocal banco = get(context);
        DISCO.execute(() -> banco.sessaoDao().apagarTudo());
    }
}
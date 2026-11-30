package br.edu.pucgoias.mynd.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

/** Acesso à tabela "sessoes". Nunca chamar na thread principal (o Room bloqueia). */
@Dao
public abstract class SessaoDao {

    @Query("SELECT * FROM sessoes")
    public abstract List<SessaoEntity> listar();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract void inserir(List<SessaoEntity> sessoes);

    @Query("DELETE FROM sessoes")
    public abstract void apagarTudo();

    /** Troca a cópia inteira pela lista nova, numa transação só (ou tudo, ou nada). */
    @Transaction
    public void substituirTudo(List<SessaoEntity> sessoes) {
        apagarTudo();
        inserir(sessoes);
    }
}
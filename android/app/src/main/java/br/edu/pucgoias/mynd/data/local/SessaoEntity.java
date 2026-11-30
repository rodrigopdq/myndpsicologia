package br.edu.pucgoias.mynd.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.time.LocalDateTime;

import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.domain.StatusSessao;

/**
 * Tabela "sessoes" do banco local (R5): cópia da última lista que veio da API.
 * Guarda só o necessário para a tela Sessões (sem dados clínicos).
 */
@Entity(tableName = "sessoes")
public class SessaoEntity {

    @PrimaryKey
    public long id;
    /** Datas e status em texto: o SQLite não tem tipo de data. Ex.: "2026-12-01T08:00". */
    @NonNull
    public String inicio = "";
    @NonNull
    public String fim = "";
    public String nomePsicologa;
    public String crpPsicologa;
    @NonNull
    public String status = "";

    public static SessaoEntity de(Sessao sessao) {
        SessaoEntity linha = new SessaoEntity();
        linha.id = sessao.getId();
        linha.inicio = sessao.getInicio().toString();
        linha.fim = sessao.getFim().toString();
        linha.nomePsicologa = sessao.getNomePsicologa();
        linha.crpPsicologa = sessao.getCrpPsicologa();
        linha.status = sessao.getStatus().name();
        return linha;
    }

    public Sessao paraDominio() {
        return new Sessao(id, LocalDateTime.parse(inicio), LocalDateTime.parse(fim),
                nomePsicologa, crpPsicologa, StatusSessao.valueOf(status));
    }
}
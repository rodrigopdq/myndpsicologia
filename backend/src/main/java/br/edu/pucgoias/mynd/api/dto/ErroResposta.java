package br.edu.pucgoias.mynd.api.dto;

import java.util.Map;

/** Formato padrão de erro do contrato (1.6). */
public record ErroResposta(String codigo, String mensagem, Map<String, String> campos) {

    public ErroResposta(String codigo, String mensagem) {
        this(codigo, mensagem, Map.of());
    }
}

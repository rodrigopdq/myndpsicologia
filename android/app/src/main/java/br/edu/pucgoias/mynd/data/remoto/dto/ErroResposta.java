package br.edu.pucgoias.mynd.data.remoto.dto;

import java.util.Map;

/** Formato padrão de erro da API (contrato 1.6). */
public class ErroResposta {

    /** Ex.: VALIDACAO, EMAIL_EM_USO, CPF_EM_USO, NAO_AUTENTICADO. */
    public String codigo;
    /** Mensagem em português, pronta para mostrar ao usuário. */
    public String mensagem;
    /** Só em erros de VALIDACAO: nome do campo → mensagem. Pode vir null. */
    public Map<String, String> campos;
}
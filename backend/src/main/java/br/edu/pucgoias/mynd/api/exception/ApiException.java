package br.edu.pucgoias.mynd.api.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Erro "esperado" da API: carrega o status HTTP, o código fixo e a mensagem do contrato.
 * Os services lançam esta exceção e o TratadorDeErros a transforma no JSON de erro.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;
    private final Map<String, String> campos;

    public ApiException(HttpStatus status, String codigo, String mensagem) {
        this(status, codigo, mensagem, Map.of());
    }

    public ApiException(HttpStatus status, String codigo, String mensagem, Map<String, String> campos) {
        super(mensagem);
        this.status = status;
        this.codigo = codigo;
        this.campos = campos;
    }

    // Atalhos para os erros que se repetem em várias rotas.

    public static ApiException naoEncontrado(String mensagem) {
        return new ApiException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }

    public static ApiException acessoNegado() {
        return new ApiException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                "Você não tem permissão para acessar este recurso.");
    }

    /** Erro 400 de um campo específico (validação feita no service). */
    public static ApiException validacao(String campo, String mensagem) {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDACAO", "Verifique os campos informados.",
                Map.of(campo, mensagem));
    }

    /** Erro 422: regra de negócio violada (RN01 a RN04). */
    public static ApiException regraDeNegocio(String codigo, String mensagem) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, codigo, mensagem);
    }

    public HttpStatus getStatus() { return status; }
    public String getCodigo() { return codigo; }
    public Map<String, String> getCampos() { return campos; }
}

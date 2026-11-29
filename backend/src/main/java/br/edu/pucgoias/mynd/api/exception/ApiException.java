package br.edu.pucgoias.mynd.api.exception;

import org.springframework.http.HttpStatus;

/**
 * Erro "esperado" da API: carrega o status HTTP, o código fixo e a mensagem do contrato.
 * Os services lançam esta exceção e o TratadorDeErros a transforma no JSON de erro.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    public ApiException(HttpStatus status, String codigo, String mensagem) {
        super(mensagem);
        this.status = status;
        this.codigo = codigo;
    }

    public HttpStatus getStatus() { return status; }
    public String getCodigo() { return codigo; }
}

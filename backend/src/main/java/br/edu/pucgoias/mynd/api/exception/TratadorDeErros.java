package br.edu.pucgoias.mynd.api.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import br.edu.pucgoias.mynd.api.dto.ErroResposta;

/**
 * Captura as exceções de todos os controllers e devolve o formato de erro do contrato (1.6).
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    /** Erros de regra de negócio lançados pelos services (409, 401, 422...). */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErroResposta> erroDaApi(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(new ErroResposta(e.getCodigo(), e.getMessage(), e.getCampos()));
    }

    /** Falha nas anotações de validação (@NotBlank, @Email...): 400 com os campos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> validacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError erro : e.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()); // uma mensagem por campo
        }
        return ResponseEntity.badRequest()
                .body(new ErroResposta("VALIDACAO", "Verifique os campos informados.", campos));
    }

    /** JSON malformado ou com tipo errado. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> corpoInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(new ErroResposta("VALIDACAO", "O corpo da requisição é inválido."));
    }

    /** Parâmetro obrigatório da URL ausente (ex.: ?inicio=). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResposta> parametroAusente(MissingServletRequestParameterException e) {
        return ResponseEntity.badRequest().body(new ErroResposta("VALIDACAO", "Verifique os campos informados.",
                Map.of(e.getParameterName(), "Parâmetro obrigatório.")));
    }

    /** Parâmetro com formato errado (ex.: data inválida ou status inexistente). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(new ErroResposta("VALIDACAO", "Verifique os campos informados.",
                Map.of(e.getName(), "Valor inválido.")));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResposta> rotaInexistente(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResposta("NAO_ENCONTRADO", "Recurso não encontrado."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResposta> metodoNaoPermitido(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ErroResposta("METODO_NAO_PERMITIDO", "Método não permitido nesta rota."));
    }

    /** Qualquer outro erro: registra no log e devolve 500 sem expor detalhes. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> erroInesperado(Exception e) {
        log.error("Erro inesperado", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResposta("ERRO_INTERNO", "Ocorreu um erro inesperado. Tente novamente."));
    }
}

package br.edu.pucgoias.mynd.api.security;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.edu.pucgoias.mynd.api.dto.ErroResposta;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Os erros 401 e 403 acontecem no filtro de segurança, antes dos controllers,
 * por isso o TratadorDeErros não os pega. Esta classe escreve o mesmo formato de erro.
 */
@Component
public class RespostasDeSeguranca implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public RespostasDeSeguranca(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /** Sem token, token inválido ou expirado → 401. */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException e) throws IOException {
        escrever(response, HttpServletResponse.SC_UNAUTHORIZED,
                new ErroResposta("NAO_AUTENTICADO", "Sua sessão expirou. Entre novamente."));
    }

    /** Token válido, mas perfil sem permissão → 403. */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException e) throws IOException {
        escrever(response, HttpServletResponse.SC_FORBIDDEN,
                new ErroResposta("ACESSO_NEGADO", "Você não tem permissão para acessar este recurso."));
    }

    private void escrever(HttpServletResponse response, int status, ErroResposta erro) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), erro);
    }
}

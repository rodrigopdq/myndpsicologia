package br.edu.pucgoias.mynd.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Usuario;

/** Testes de unidade do token JWT (não precisam de banco). */
class TokenServiceTest {

    private final TokenService tokenService =
            new TokenService("segredo-de-teste-com-mais-de-32-caracteres", 24);

    private Usuario usuario(long id) {
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", id);
        u.setPerfil(Perfil.PACIENTE);
        return u;
    }

    @Test
    void tokenGeradoEhValidoEDevolveOIdDoUsuario() {
        String token = tokenService.gerar(usuario(7)).token();
        assertEquals(7L, tokenService.validar(token));
    }

    @Test
    void tokenAlteradoEhRecusado() {
        String token = tokenService.gerar(usuario(7)).token();
        assertNull(tokenService.validar(token + "x"));
    }

    @Test
    void tokenAssinadoComOutroSegredoEhRecusado() {
        TokenService outro = new TokenService("outro-segredo-qualquer-com-32-caracteres", 24);
        String token = outro.gerar(usuario(7)).token();
        assertNull(tokenService.validar(token));
    }

    @Test
    void tokenExpiradoEhRecusado() {
        TokenService expirado = new TokenService("segredo-de-teste-com-mais-de-32-caracteres", -1);
        String token = expirado.gerar(usuario(7)).token();
        assertNull(tokenService.validar(token));
    }
}

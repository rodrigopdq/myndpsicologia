package br.edu.pucgoias.mynd.api.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.edu.pucgoias.mynd.api.entity.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Gera e valida o token JWT.
 * O token é assinado com HMAC-SHA256 usando o segredo JWT_SECRET (variável de ambiente).
 * Quem não conhece o segredo não consegue criar nem alterar um token válido.
 */
@Service
public class TokenService {

    private final SecretKey chave;
    private final Duration validade;

    public TokenService(@Value("${mynd.jwt.segredo}") String segredo,
                        @Value("${mynd.jwt.validade-horas}") long validadeHoras) {
        if (segredo.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET precisa ter pelo menos 32 caracteres.");
        }
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.validade = Duration.ofHours(validadeHoras);
    }

    public record TokenGerado(String token, Instant expiraEm) {
    }

    /** Cria o token com o id do usuário (subject) e o perfil. */
    public TokenGerado gerar(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expiraEm = agora.plus(validade);
        String token = Jwts.builder()
                .subject(usuario.getId().toString())
                .claim("perfil", usuario.getPerfil().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiraEm))
                .signWith(chave)
                .compact();
        return new TokenGerado(token, expiraEm);
    }

    /**
     * Confere a assinatura e a validade do token.
     * @return o id do usuário, ou null se o token for inválido ou estiver expirado.
     */
    public Long validar(String token) {
        try {
            String subject = Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Long.valueOf(subject);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}

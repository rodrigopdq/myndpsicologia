package br.edu.pucgoias.mynd.api.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;
import br.edu.pucgoias.mynd.api.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Roda uma vez em cada requisição, antes dos controllers.
 * Se houver "Authorization: Bearer <token>" válido, carrega o usuário e marca a
 * requisição como autenticada. Se não houver, segue sem autenticar: o Spring Security
 * devolve 401 nas rotas protegidas.
 */
@Component
public class JwtFiltro extends OncePerRequestFilter {

    private static final String PREFIXO = "Bearer ";

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public JwtFiltro(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecalho = request.getHeader("Authorization");

        if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
            Long usuarioId = tokenService.validar(cabecalho.substring(PREFIXO.length()));
            if (usuarioId != null) {
                usuarioRepository.findById(usuarioId).ifPresent(usuario -> {
                    // A "role" permite restringir rotas por perfil: hasRole("PSICOLOGA").
                    var permissao = new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name());
                    var autenticacao = new UsernamePasswordAuthenticationToken(usuario, null, List.of(permissao));
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                });
            }
        }
        chain.doFilter(request, response);
    }
}

package br.edu.pucgoias.mynd.api.service;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.dto.CadastroRequest;
import br.edu.pucgoias.mynd.api.dto.LoginRequest;
import br.edu.pucgoias.mynd.api.dto.TokenResponse;
import br.edu.pucgoias.mynd.api.dto.UsuarioResumo;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.exception.ApiException;
import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;
import br.edu.pucgoias.mynd.api.util.Datas;

/** Regras de cadastro de paciente e de login (US03 e US04). */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /** Cadastra um PACIENTE e já devolve o token (contrato 3.2). */
    @Transactional
    public TokenResponse cadastrar(CadastroRequest req) {
        String email = normalizarEmail(req.email());

        if (usuarioRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EM_USO", "Este e-mail já está cadastrado.");
        }
        if (usuarioRepository.existsByCpf(req.cpf())) {
            throw new ApiException(HttpStatus.CONFLICT, "CPF_EM_USO", "Este CPF já está cadastrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);
        usuario.setCpf(req.cpf());
        usuario.setTelefone(req.telefone());
        usuario.setPerfil(Perfil.PACIENTE); // pelo app só se cadastra paciente
        usuario.setSenhaHash(passwordEncoder.encode(req.senha())); // BCrypt

        usuarioRepository.save(usuario);
        return gerarResposta(usuario);
    }

    /** Confere e-mail e senha e devolve o token (contrato 3.3). */
    public TokenResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(req.email()))
                // Mesma mensagem para e-mail ou senha errados: não revela quais e-mails existem.
                .filter(u -> passwordEncoder.matches(req.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS",
                        "E-mail ou senha incorretos."));
        return gerarResposta(usuario);
    }

    private TokenResponse gerarResposta(Usuario usuario) {
        TokenService.TokenGerado token = tokenService.gerar(usuario);
        return new TokenResponse(token.token(), Datas.noFusoDoNegocio(token.expiraEm()),
                UsuarioResumo.de(usuario));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

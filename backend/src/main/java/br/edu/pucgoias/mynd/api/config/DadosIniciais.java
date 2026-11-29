package br.edu.pucgoias.mynd.api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;

/**
 * Seed (contrato, seção 4): cria as psicólogas e a paciente de teste quando a API sobe.
 * Só insere quem ainda não existe, então pode rodar a cada deploy sem duplicar.
 * Todos os dados são fictícios.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);
    private static final String SENHA_TESTE = "mynd12345";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DadosIniciais(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        criarPsicologa("Dra. Ana Beatriz", "ana@mynd.com", "09/123456", "Psicologia clínica",
                "Terapia cognitivo-comportamental", "Atendimento de adultos com foco em ansiedade.");
        criarPsicologa("Dr. Lucas Almeida", "lucas@mynd.com", "09/654321", "Psicologia clínica",
                "Psicanálise", "Atendimento de adolescentes e adultos.");
        criarPaciente("Marina Costa", "marina@mynd.com", "52998224725", "62999998888");
    }

    private void criarPsicologa(String nome, String email, String crp, String especialidade,
                                String abordagem, String bio) {
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        Usuario u = novoUsuario(nome, email, Perfil.PSICOLOGA);
        u.setCrp(crp);
        u.setEspecialidade(especialidade);
        u.setAbordagem(abordagem);
        u.setBio(bio);
        usuarioRepository.save(u);
        log.info("Seed: psicóloga {} criada", email);
    }

    private void criarPaciente(String nome, String email, String cpf, String telefone) {
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        Usuario u = novoUsuario(nome, email, Perfil.PACIENTE);
        u.setCpf(cpf);
        u.setTelefone(telefone);
        usuarioRepository.save(u);
        log.info("Seed: paciente {} criada", email);
    }

    private Usuario novoUsuario(String nome, String email, Perfil perfil) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setPerfil(perfil);
        u.setSenhaHash(passwordEncoder.encode(SENHA_TESTE));
        return u;
    }
}

package br.edu.pucgoias.mynd.api.config;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.entity.DiaSemana;
import br.edu.pucgoias.mynd.api.entity.Disponibilidade;
import br.edu.pucgoias.mynd.api.entity.Evolucao;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.repository.DisponibilidadeRepository;
import br.edu.pucgoias.mynd.api.repository.EvolucaoRepository;
import br.edu.pucgoias.mynd.api.repository.SessaoRepository;
import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;
import br.edu.pucgoias.mynd.api.util.Datas;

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
    private final DisponibilidadeRepository disponibilidadeRepository;
    private final SessaoRepository sessaoRepository;
    private final EvolucaoRepository evolucaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock relogio;

    public DadosIniciais(UsuarioRepository usuarioRepository, DisponibilidadeRepository disponibilidadeRepository,
                         SessaoRepository sessaoRepository, EvolucaoRepository evolucaoRepository,
                         PasswordEncoder passwordEncoder, Clock relogio) {
        this.usuarioRepository = usuarioRepository;
        this.disponibilidadeRepository = disponibilidadeRepository;
        this.sessaoRepository = sessaoRepository;
        this.evolucaoRepository = evolucaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        criarPsicologa("Dra. Ana Beatriz", "ana@mynd.com", "09/123456", "Psicologia clínica",
                "Terapia cognitivo-comportamental", "Atendimento de adultos com foco em ansiedade.");
        criarPsicologa("Dr. Lucas Almeida", "lucas@mynd.com", "09/654321", "Psicologia clínica",
                "Psicanálise", "Atendimento de adolescentes e adultos.");
        criarPaciente("Marina Costa", "marina@mynd.com", "52998224725", "62999998888");

        // Faixas de atendimento, para o app já ter horários livres na demonstração.
        criarDisponibilidades("ana@mynd.com", new DiaSemana[] {DiaSemana.SEGUNDA, DiaSemana.TERCA,
                DiaSemana.QUARTA, DiaSemana.QUINTA, DiaSemana.SEXTA}, "08:00", "12:00", "14:00", "18:00");
        criarDisponibilidades("lucas@mynd.com", new DiaSemana[] {DiaSemana.TERCA, DiaSemana.QUINTA,
                DiaSemana.SABADO}, "09:00", "13:00");

        criarHistoricoDaMarina();
    }

    /**
     * Histórico fictício para a demonstração: 4 sessões semanais REALIZADAS da Marina com a Dra. Ana,
     * às terças-feiras das 4 semanas anteriores à primeira subida da API, com evoluções (3 compartilhadas, 1 privada).
     * Assim o prontuário e a "Minha jornada" já aparecem preenchidos. Só roda se a Marina não tiver sessões.
     */
    private void criarHistoricoDaMarina() {
        Usuario marina = usuarioRepository.findByEmail("marina@mynd.com").orElseThrow();
        if (!sessaoRepository.findByPacienteId(marina.getId()).isEmpty()) {
            return;
        }
        Usuario ana = usuarioRepository.findByEmail("ana@mynd.com").orElseThrow();
        String[][] evolucoes = {
                {"Primeira sessão: acolhimento e levantamento da queixa principal (ansiedade no trabalho).", "true"},
                {"Identificamos situações que disparam a ansiedade e iniciamos registro de pensamentos.", "true"},
                {"Anotação interna: avaliar encaminhamento para avaliação do sono.", "false"},
                {"Praticamos técnicas de respiração e revisamos o registro da semana. Boa evolução.", "true"},
        };
        LocalDate hoje = LocalDate.now(relogio.withZone(Datas.FUSO));
        for (int i = 0; i < evolucoes.length; i++) {
            // Terças-feiras às 15:00, dentro da disponibilidade da Dra. Ana.
            LocalDate data = hoje.minusWeeks(evolucoes.length - i)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.TUESDAY));
            Instant inicio = data.atTime(15, 0).atZone(Datas.FUSO).toInstant();
            Sessao sessao = new Sessao(marina, ana, inicio);
            sessao.setStatus(StatusSessao.REALIZADA);
            sessaoRepository.save(sessao);
            evolucaoRepository.save(new Evolucao(sessao, evolucoes[i][0], Boolean.parseBoolean(evolucoes[i][1]),
                    sessao.getFim().plus(Duration.ofMinutes(20))));
        }
        log.info("Seed: histórico de sessões da marina@mynd.com criado");
    }

    /** Só cria se a psicóloga ainda não tiver nenhuma faixa (não sobrescreve o que ela cadastrou). */
    private void criarDisponibilidades(String email, DiaSemana[] dias, String... horas) {
        Usuario psicologa = usuarioRepository.findByEmail(email).orElseThrow();
        if (disponibilidadeRepository.existsByPsicologaId(psicologa.getId())) {
            return;
        }
        for (DiaSemana dia : dias) {
            for (int i = 0; i < horas.length; i += 2) {
                disponibilidadeRepository.save(new Disponibilidade(psicologa, dia,
                        LocalTime.parse(horas[i]), LocalTime.parse(horas[i + 1])));
            }
        }
        log.info("Seed: disponibilidades de {} criadas", email);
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

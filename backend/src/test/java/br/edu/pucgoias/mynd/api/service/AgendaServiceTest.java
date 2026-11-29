package br.edu.pucgoias.mynd.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.pucgoias.mynd.api.dto.DiaHorariosResponse;
import br.edu.pucgoias.mynd.api.dto.SessaoRequest;
import br.edu.pucgoias.mynd.api.entity.DiaSemana;
import br.edu.pucgoias.mynd.api.entity.Disponibilidade;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.exception.ApiException;
import br.edu.pucgoias.mynd.api.repository.DisponibilidadeRepository;
import br.edu.pucgoias.mynd.api.repository.SessaoRepository;
import br.edu.pucgoias.mynd.api.repository.UsuarioRepository;

/**
 * Testes de unidade da RN01. Os repositórios e a BrasilAPI são simulados (Mockito)
 * e o relógio é fixo: "agora" é segunda, 30/11/2026, 07:00 em Brasília.
 */
class AgendaServiceTest {

    private static final ZoneOffset BRASILIA = ZoneOffset.ofHours(-3);
    private static final LocalDate SEGUNDA = LocalDate.of(2026, 11, 30);
    private static final LocalDate TERCA = LocalDate.of(2026, 12, 1);

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final DisponibilidadeRepository disponibilidadeRepository = mock(DisponibilidadeRepository.class);
    private final SessaoRepository sessaoRepository = mock(SessaoRepository.class);
    private final FeriadoService feriadoService = mock(FeriadoService.class);
    private final Clock relogio = Clock.fixed(OffsetDateTime.of(SEGUNDA, LocalTime.of(7, 0), BRASILIA).toInstant(),
            BRASILIA);

    private AgendaService service;
    private Usuario psicologa;
    private Usuario paciente;

    @BeforeEach
    void preparar() {
        service = new AgendaService(usuarioRepository, disponibilidadeRepository, sessaoRepository,
                feriadoService, relogio);
        psicologa = usuario(1L, Perfil.PSICOLOGA);
        paciente = usuario(3L, Perfil.PACIENTE);

        // Faixas: segunda e terça, das 08:00 às 10:00 (cabem 2 blocos de 50 min: 08:00 e 08:50).
        List<Disponibilidade> faixas = List.of(
                new Disponibilidade(psicologa, DiaSemana.SEGUNDA, LocalTime.of(8, 0), LocalTime.of(10, 0)),
                new Disponibilidade(psicologa, DiaSemana.TERCA, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(psicologa));
        when(usuarioRepository.buscarParaAtualizar(1L)).thenReturn(Optional.of(psicologa));
        when(disponibilidadeRepository.findByPsicologaId(1L)).thenReturn(faixas);
        when(disponibilidadeRepository.findByPsicologaIdAndDiaSemana(eq(1L), any())).thenAnswer(inv ->
                faixas.stream().filter(f -> f.getDiaSemana() == inv.getArgument(1)).toList());
        when(sessaoRepository.ocupadasDaPsicologa(anyLong(), any(), any())).thenReturn(List.of());
        when(sessaoRepository.ocupadasDoPaciente(anyLong(), any(), any())).thenReturn(List.of());
        when(sessaoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(feriadoService.feriadosDoAno(anyInt())).thenReturn(Set.of());
    }

    private static Usuario usuario(long id, Perfil perfil) {
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", id);
        u.setNome("Teste " + id);
        u.setPerfil(perfil);
        return u;
    }

    private SessaoRequest pedido(LocalDate data, int hora, int minuto) {
        return new SessaoRequest(1L, OffsetDateTime.of(data, LocalTime.of(hora, minuto), BRASILIA));
    }

    private String codigoDoErro(SessaoRequest req) {
        return assertThrows(ApiException.class, () -> service.agendar(paciente, req)).getCodigo();
    }

    @Test
    void horariosLivresRespeitamAntecedenciaDeDuasHoras() {
        // Agora são 07:00 de segunda: 08:00 (1h) e 08:50 (1h50) têm menos de 2h e ficam de fora.
        // Na terça, os dois blocos aparecem.
        List<DiaHorariosResponse> dias = service.horariosLivres(1L, SEGUNDA, TERCA);
        assertEquals(List.of(), dias.get(0).horarios());
        assertEquals(List.of("08:00", "08:50"), dias.get(1).horarios());
    }

    @Test
    void horariosLivresMarcamFeriado() {
        when(feriadoService.feriadosDoAno(2026)).thenReturn(Set.of(TERCA));
        DiaHorariosResponse terca = service.horariosLivres(1L, TERCA, TERCA).get(0);
        assertTrue(terca.feriado());
        assertEquals(List.of(), terca.horarios());
    }

    @Test
    void horariosLivresExcluemSessaoJaMarcada() {
        Sessao marcada = new Sessao(paciente, psicologa,
                OffsetDateTime.of(TERCA, LocalTime.of(8, 0), BRASILIA).toInstant());
        when(sessaoRepository.ocupadasDaPsicologa(anyLong(), any(), any())).thenReturn(List.of(marcada));
        assertEquals(List.of("08:50"), service.horariosLivres(1L, TERCA, TERCA).get(0).horarios());
    }

    @Test
    void agendamentoValidoCriaSessaoAgendadaDe50Minutos() {
        var resposta = service.agendar(paciente, pedido(TERCA, 8, 0));
        assertEquals("AGENDADA", resposta.status().name());
        assertEquals(LocalTime.of(8, 50), resposta.fim().toLocalTime());
    }

    @Test
    void recusaComMenosDeDuasHoras() {
        assertEquals("ANTECEDENCIA_MINIMA", codigoDoErro(pedido(SEGUNDA, 8, 50)));
    }

    @Test
    void recusaForaDaDisponibilidade() {
        assertEquals("FORA_DA_DISPONIBILIDADE", codigoDoErro(pedido(TERCA, 9, 30))); // terminaria 10:20
    }

    @Test
    void recusaEmFeriado() {
        when(feriadoService.ehFeriado(TERCA)).thenReturn(true);
        assertEquals("DATA_FERIADO", codigoDoErro(pedido(TERCA, 8, 0)));
    }

    @Test
    void recusaHorarioOcupado() {
        Sessao outra = new Sessao(usuario(9L, Perfil.PACIENTE), psicologa,
                OffsetDateTime.of(TERCA, LocalTime.of(8, 0), BRASILIA).toInstant());
        when(sessaoRepository.ocupadasDaPsicologa(anyLong(), any(), any())).thenReturn(List.of(outra));
        assertEquals("HORARIO_OCUPADO", codigoDoErro(pedido(TERCA, 8, 0)));
    }

    @Test
    void recusaIntervaloMaiorQue31Dias() {
        ApiException e = assertThrows(ApiException.class,
                () -> service.horariosLivres(1L, TERCA, TERCA.plusDays(31)));
        assertEquals("VALIDACAO", e.getCodigo());
    }
}

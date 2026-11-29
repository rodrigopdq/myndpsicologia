package br.edu.pucgoias.mynd.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.pucgoias.mynd.api.dto.CancelamentoResponse;
import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.exception.ApiException;
import br.edu.pucgoias.mynd.api.repository.SessaoRepository;

/** Testes de unidade da RN02 (cancelamento) com relógio fixo. */
class SessaoServiceTest {

    private static final Instant AGORA = Instant.parse("2026-11-30T12:00:00Z");

    private final SessaoRepository repository = mock(SessaoRepository.class);
    private final SessaoService service = new SessaoService(repository, Clock.fixed(AGORA, ZoneOffset.UTC));
    private final Usuario paciente = usuario(3L, Perfil.PACIENTE);
    private final Usuario psicologa = usuario(1L, Perfil.PSICOLOGA);

    private static Usuario usuario(long id, Perfil perfil) {
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", id);
        u.setNome("Teste " + id);
        u.setPerfil(perfil);
        return u;
    }

    private Sessao sessaoDaquiA(Duration tempo) {
        Sessao s = new Sessao(paciente, psicologa, AGORA.plus(tempo));
        ReflectionTestUtils.setField(s, "id", 42L);
        when(repository.findById(42L)).thenReturn(Optional.of(s));
        return s;
    }

    @Test
    void cancelarComVinteEQuatroHorasOuMaisNaoEhTardio() {
        sessaoDaquiA(Duration.ofHours(24));
        CancelamentoResponse r = service.cancelar(paciente, 42L);
        assertFalse(r.tardio());
        assertEquals(StatusSessao.CANCELADA, r.sessao().status());
    }

    @Test
    void cancelarComMenosDeVinteEQuatroHorasEhTardio() {
        sessaoDaquiA(Duration.ofHours(23).plusMinutes(59));
        CancelamentoResponse r = service.cancelar(paciente, 42L);
        assertTrue(r.tardio());
        assertEquals(StatusSessao.CANCELAMENTO_TARDIO, r.sessao().status());
    }

    @Test
    void naoCancelaSessaoQueNaoEstaAgendada() {
        sessaoDaquiA(Duration.ofDays(3)).setStatus(StatusSessao.CANCELADA);
        ApiException e = assertThrows(ApiException.class, () -> service.cancelar(paciente, 42L));
        assertEquals("SESSAO_NAO_AGENDADA", e.getCodigo());
    }

    @Test
    void outroPacienteNaoPodeCancelar() {
        sessaoDaquiA(Duration.ofDays(3));
        ApiException e = assertThrows(ApiException.class,
                () -> service.cancelar(usuario(9L, Perfil.PACIENTE), 42L));
        assertEquals("ACESSO_NEGADO", e.getCodigo());
    }
}

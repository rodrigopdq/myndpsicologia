package br.edu.pucgoias.mynd.data.remoto;

import java.util.List;

import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.DisponibilidadeDto;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.PacienteResumoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.StatusRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Rotas da área da psicóloga (docs/contrato-api.md).
 * Fica separada de MyndApi para o Rodrigo e o Filipe não editarem o mesmo arquivo.
 */
public interface MyndApiPsicologa {

    // ===== Disponibilidade (US05, contrato 3.6 a 3.9) =====

    @GET("disponibilidades")
    Call<List<DisponibilidadeDto>> listarDisponibilidades();

    /** 409 DISPONIBILIDADE_SOBREPOSTA se encostar em outra faixa do mesmo dia. */
    @POST("disponibilidades")
    Call<DisponibilidadeDto> criarDisponibilidade(@Body DisponibilidadeDto corpo);

    @PUT("disponibilidades/{id}")
    Call<DisponibilidadeDto> alterarDisponibilidade(@Path("id") long id, @Body DisponibilidadeDto corpo);

    @DELETE("disponibilidades/{id}")
    Call<Void> excluirDisponibilidade(@Path("id") long id);

    // ===== Sessões (contrato 3.13, 3.14 e 3.19) =====

    /** Todos os parâmetros são opcionais: null = sem filtro. de/ate no formato "2026-12-01". */
    @GET("sessoes")
    Call<List<SessaoResponse>> listarSessoes(@Query("status") String status,
                                        @Query("de") String de,
                                        @Query("ate") String ate,
                                        @Query("ordem") String ordem,
                                        @Query("pacienteId") Long pacienteId);

    /** 200 com a sessão, ou 204 (corpo null) quando não há próxima. */
    @GET("sessoes/proxima")
    Call<SessaoResponse> proximaSessao();

    @PATCH("sessoes/{id}/status")
    Call<SessaoResponse> alterarStatus(@Path("id") long sessaoId, @Body StatusRequest corpo);

    // ===== Pacientes e prontuário (US14, contrato 3.20 a 3.24) =====

    @GET("pacientes")
    Call<List<PacienteResumoDto>> listarPacientes(@Query("busca") String busca);

    @GET("pacientes/{id}/evolucoes")
    Call<List<EvolucaoDto>> listarEvolucoes(@Path("id") long pacienteId);

    /** RN04: só em sessão REALIZADA e da própria psicóloga. */
    @POST("sessoes/{id}/evolucao")
    Call<EvolucaoDto> registrarEvolucao(@Path("id") long sessaoId, @Body EvolucaoRequest corpo);

    @PUT("evolucoes/{id}")
    Call<EvolucaoDto> alterarEvolucao(@Path("id") long id, @Body EvolucaoRequest corpo);

    /** RN04: 422 PRAZO_EXCLUSAO_EXPIRADO depois de 24 horas. */
    @DELETE("evolucoes/{id}")
    Call<Void> excluirEvolucao(@Path("id") long id);
}

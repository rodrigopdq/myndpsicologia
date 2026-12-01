package br.edu.pucgoias.mynd.data.remoto;

import java.time.LocalDate;
import java.util.List;

import br.edu.pucgoias.mynd.data.remoto.dto.CadastroRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.CancelamentoResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.DiaHorariosResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.JornadaResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.LoginRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.PsicologaResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.TokenResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Rotas da API do MYND usadas pelo paciente e pela autenticação (docs/contrato-api.md).
 * O Retrofit cria a implementação a partir destas anotações.
 */
public interface MyndApi {

    // ===== Autenticação =====

    /** Contrato 3.3. 200 com token; 401 se e-mail ou senha estiverem errados. */
    @POST("auth/login")
    Call<TokenResponse> login(@Body LoginRequest corpo);

    /** Contrato 3.2. 201 com token; 400 (VALIDACAO) ou 409 (EMAIL_EM_USO, CPF_EM_USO). */
    @POST("auth/cadastro")
    Call<TokenResponse> cadastrar(@Body CadastroRequest corpo);

    // ===== Psicólogas e agenda =====

    /** Contrato 3.8. Lista das psicólogas que atendem pelo app. */
    @GET("psicologas")
    Call<List<PsicologaResponse>> listarPsicologas();

    /** Contrato 3.10. Horários livres por dia entre as duas datas (RN01 já aplicada pela API). */
    @GET("psicologas/{id}/horarios-livres")
    Call<List<DiaHorariosResponse>> horariosLivres(@Path("id") long psicologaId,
                                                   @Query("inicio") LocalDate inicio,
                                                   @Query("fim") LocalDate fim);

    // ===== Sessões =====

    /** Todas as sessões de quem está logado, sem filtro: o app filtra e ordena na tela. */
    @GET("sessoes")
    Call<List<SessaoResponse>> listarSessoes();

    /** Contrato 3.14. 200 com a sessão, ou 204 sem corpo quando não há próxima. */
    @GET("sessoes/proxima")
    Call<SessaoResponse> proximaSessao();

    /** Contrato 3.12. 201 com a sessão; 409/422 quando o horário já não pode ser usado (RN01). */
    @POST("sessoes")
    Call<SessaoResponse> agendar(@Body SessaoRequest corpo);

    /** Contrato 3.17. Sem corpo. A API aplica a RN02 e devolve se foi tardio. */
    @POST("sessoes/{id}/cancelar")
    Call<CancelamentoResponse> cancelar(@Path("id") long sessaoId);


    // ===== Jornada =====

    /** Contrato 3.25. Resumo do processo e evoluções compartilhadas (RN04). */
    @GET("jornada")
    Call<JornadaResponse> jornada();
}
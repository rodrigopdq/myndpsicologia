package br.edu.pucgoias.mynd.data.remoto;

import br.edu.pucgoias.mynd.data.remoto.dto.CadastroRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.LoginRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.TokenResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Rotas da API do MYND (docs/contrato-api.md).
 * O Retrofit cria a implementação a partir destas anotações.
 */
public interface MyndApi {

    /** Contrato 3.3. 200 com token; 401 se e-mail ou senha estiverem errados. */
    @POST("auth/login")
    Call<TokenResponse> login(@Body LoginRequest corpo);

    /** Contrato 3.2. 201 com token; 400 (VALIDACAO) ou 409 (EMAIL_EM_USO, CPF_EM_USO). */
    @POST("auth/cadastro")
    Call<TokenResponse> cadastrar(@Body CadastroRequest corpo);
}
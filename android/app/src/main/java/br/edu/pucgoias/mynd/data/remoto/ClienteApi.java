package br.edu.pucgoias.mynd.data.remoto;

import android.content.Context;

import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

import br.edu.pucgoias.mynd.BuildConfig;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.data.remoto.dto.ErroResposta;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cria um único Retrofit para o app inteiro (singleton) e coloca o token em todas as chamadas.
 */
public final class ClienteApi {

    /** O Render dorme após 15 min sem uso; a primeira chamada pode levar ~50 s. */
    private static final long TIMEOUT_SEGUNDOS = 90;

    private static MyndApi api;
    private static final Gson GSON = new Gson();

    private ClienteApi() {
    }

    /** Devolve a mesma instância sempre; cria na primeira vez. */
    public static synchronized MyndApi get(Context context) {
        if (api == null) {
            UsuarioLogado usuarioLogado = new UsuarioLogado(context);

            OkHttpClient.Builder http = new OkHttpClient.Builder()
                    .connectTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                    // Antes de cada chamada: se houver token, coloca no cabeçalho.
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        String token = usuarioLogado.getToken();
                        if (token == null) {
                            return chain.proceed(original);
                        }
                        Request comToken = original.newBuilder()
                                .header("Authorization", "Bearer " + token)
                                .build();
                        return chain.proceed(comToken);
                    });

            if (BuildConfig.DEBUG) {
                // BASIC: só método, URL e status. Sem corpo, para não expor senha e token no Logcat.
                HttpLoggingInterceptor log = new HttpLoggingInterceptor();
                log.setLevel(HttpLoggingInterceptor.Level.BASIC);
                http.addInterceptor(log);
            }

            api = new Retrofit.Builder()
                    .baseUrl(BuildConfig.API_BASE_URL)
                    .client(http.build())
                    .addConverterFactory(GsonConverterFactory.create(GSON))
                    .build()
                    .create(MyndApi.class);
        }
        return api;
    }

    /**
     * Lê o corpo de erro da API (contrato 1.6) a partir de uma resposta que não deu certo.
     * Devolve null se o corpo não estiver no formato esperado.
     */
    public static ErroResposta lerErro(Response<?> resposta) {
        try (ResponseBody corpo = resposta.errorBody()) {
            if (corpo == null) {
                return null;
            }
            return GSON.fromJson(corpo.charStream(), ErroResposta.class);
        } catch (RuntimeException e) {
            // JSON fora do formato esperado: a tela mostra uma mensagem genérica.
            return null;
        }
    }
}
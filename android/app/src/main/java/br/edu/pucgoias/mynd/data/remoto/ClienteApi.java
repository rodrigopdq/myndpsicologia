package br.edu.pucgoias.mynd.data.remoto;

import android.content.Context;
import android.content.Intent;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;

import br.edu.pucgoias.mynd.BuildConfig;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.data.remoto.dto.ErroResposta;
import br.edu.pucgoias.mynd.ui.auth.LoginActivity;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cria um único Retrofit para o app inteiro (singleton), coloca o token em todas as chamadas
 * e devolve o usuário ao login quando o token vence (401).
 */
public final class ClienteApi {

    /** O Render dorme após 15 min sem uso; a primeira chamada pode levar ~50 s. */
    private static final long TIMEOUT_SEGUNDOS = 90;
    private static final int HTTP_NAO_AUTENTICADO = 401;

    /** Datas do contrato viajam como texto ISO; estes adaptadores convertem nos dois sentidos. */
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(OffsetDateTime.class, new AdaptadorDeTexto<>(OffsetDateTime::parse))
            .registerTypeAdapter(LocalDate.class, new AdaptadorDeTexto<>(LocalDate::parse))
            .registerTypeAdapter(LocalTime.class, new AdaptadorDeTexto<>(LocalTime::parse))
            .create();

    private static Retrofit retrofit;
    private static MyndApi api;
    private static MyndApiPsicologa apiPsicologa;

    private ClienteApi() {
    }

    /** Rotas do paciente e de autenticação. */
    public static synchronized MyndApi get(Context context) {
        if (api == null) {
            api = retrofit(context).create(MyndApi.class);
        }
        return api;
    }

    /** Rotas da área da psicóloga, com o mesmo Retrofit (mesmo token, datas e tratamento do 401). */
    public static synchronized MyndApiPsicologa psicologa(Context context) {
        if (apiPsicologa == null) {
            apiPsicologa = retrofit(context).create(MyndApiPsicologa.class);
        }
        return apiPsicologa;
    }

    /** Monta o Retrofit uma vez; outras interfaces de rotas podem reaproveitá-lo. */
    static synchronized Retrofit retrofit(Context context) {
        if (retrofit == null) {
            Context app = context.getApplicationContext();
            UsuarioLogado usuarioLogado = new UsuarioLogado(app);

            OkHttpClient.Builder http = new OkHttpClient.Builder()
                    .connectTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        String token = usuarioLogado.getToken();
                        if (token == null) {
                            return chain.proceed(original);
                        }
                        Request comToken = original.newBuilder()
                                .header("Authorization", "Bearer " + token)
                                .build();
                        okhttp3.Response resposta = chain.proceed(comToken);

                        // Token vencido ou inválido: limpa o login e volta para a tela de entrada.
                        if (resposta.code() == HTTP_NAO_AUTENTICADO && !ehRotaDeAutenticacao(original)) {
                            usuarioLogado.sair();
                            voltarParaLogin(app);
                        }
                        return resposta;
                    });

            if (BuildConfig.DEBUG) {
                // BASIC: só método, URL e status. Sem corpo, para não expor senha e token no Logcat.
                HttpLoggingInterceptor log = new HttpLoggingInterceptor();
                log.setLevel(HttpLoggingInterceptor.Level.BASIC);
                http.addInterceptor(log);
            }

            retrofit = new Retrofit.Builder()
                    .baseUrl(BuildConfig.API_BASE_URL)
                    .client(http.build())
                    .addConverterFactory(GsonConverterFactory.create(GSON))
                    .build();
        }
        return retrofit;
    }

    /** No login e no cadastro, 401 significa "senha errada" e a própria tela trata. */
    private static boolean ehRotaDeAutenticacao(Request requisicao) {
        return requisicao.url().encodedPath().startsWith("/auth/");
    }

    private static void voltarParaLogin(Context app) {
        Intent intent = new Intent(app, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra(LoginActivity.EXTRA_SESSAO_EXPIRADA, true);
        app.startActivity(intent);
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
            return null;
        }
    }
}
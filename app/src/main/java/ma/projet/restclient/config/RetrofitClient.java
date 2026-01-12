package ma.projet.restclient.config;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;

/**
 * Fournit une instance Retrofit selon le format (JSON/XML).
 * Changeable: BASE_URL, timeout, logs (OkHttp) si besoin.
 */
public class RetrofitClient {

    private static final String BASE_URL = "http://10.0.2.2:8082/";

    public static Retrofit getClient(String format) {
        Retrofit.Builder builder = new Retrofit.Builder()
                .baseUrl(BASE_URL);

        if ("XML".equalsIgnoreCase(format)) {
            builder.addConverterFactory(SimpleXmlConverterFactory.createNonStrict());
        } else {
            builder.addConverterFactory(GsonConverterFactory.create());
        }

        return builder.build();
    }
}

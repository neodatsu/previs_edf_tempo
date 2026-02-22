package fr.tempo.prevision.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Configuration des clients REST pour les APIs externes.
 *
 * <p>Utilise le {@link RestClient} de Spring Framework 7 avec le client HTTP natif du JDK
 * et les threads virtuels pour des appels non-bloquants.</p>
 */
@Configuration
public class RestClientConfig {

    /**
     * Client REST pour l'API ODRE (éCO2mix).
     *
     * @param baseUrl l'URL de base de l'API ODRE
     * @param timeout le timeout de connexion
     * @return le client REST configuré
     */
    @Bean
    RestClient odreRestClient(
            @Value("${api.odre.base-url}") String baseUrl,
            @Value("${api.odre.timeout}") Duration timeout) {
        return creerRestClient(baseUrl, timeout);
    }

    /**
     * Client REST pour l'API Open-Meteo (températures).
     *
     * @param baseUrl l'URL de base de l'API Open-Meteo
     * @param timeout le timeout de connexion
     * @return le client REST configuré
     */
    @Bean
    RestClient openMeteoRestClient(
            @Value("${api.open-meteo.base-url}") String baseUrl,
            @Value("${api.open-meteo.timeout}") Duration timeout) {
        return creerRestClient(baseUrl, timeout);
    }

    /**
     * Client REST pour l'API EDF Commerce (calendrier Tempo officiel).
     *
     * @param baseUrl l'URL de base de l'API EDF Commerce
     * @param timeout le timeout de connexion
     * @return le client REST configuré
     */
    @Bean
    RestClient tempoRestClient(
            @Value("${api.tempo.base-url}") String baseUrl,
            @Value("${api.tempo.timeout}") Duration timeout) {
        return creerRestClient(baseUrl, timeout);
    }

    private RestClient creerRestClient(String baseUrl, Duration timeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .build();
    }
}

package fr.tempo.prevision.infrastructure.adapter.out.meteo;

import fr.tempo.prevision.domain.port.out.TemperatureDataPort;
import fr.tempo.prevision.infrastructure.config.CacheConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Adaptateur Open-Meteo pour les données de température.
 *
 * <p>Utilise l'API gratuite Open-Meteo (modèle Météo-France AROME) pour récupérer
 * les températures moyennes journalières en France. Aucune authentification requise.</p>
 *
 * <p>Le point géographique utilisé est le centre de la France
 * (latitude 46.2276, longitude 2.2137) comme approximation de la moyenne nationale.</p>
 *
 * @see <a href="https://open-meteo.com/en/docs/meteofrance-api">API Open-Meteo Météo-France</a>
 */
@Component
public class OpenMeteoTemperatureAdapter implements TemperatureDataPort {

    private static final Logger log = LoggerFactory.getLogger(OpenMeteoTemperatureAdapter.class);

    private final RestClient restClient;
    private final double latitude;
    private final double longitude;
    private final String timezone;

    /**
     * Crée l'adaptateur Open-Meteo.
     *
     * @param restClient le client REST configuré pour Open-Meteo
     * @param latitude   la latitude du point de mesure
     * @param longitude  la longitude du point de mesure
     * @param timezone   le fuseau horaire
     */
    public OpenMeteoTemperatureAdapter(
            @Qualifier("openMeteoRestClient") RestClient restClient,
            @Value("${api.open-meteo.latitude}") double latitude,
            @Value("${api.open-meteo.longitude}") double longitude,
            @Value("${api.open-meteo.timezone}") String timezone) {
        this.restClient = restClient;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timezone = timezone;
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_TEMPERATURE, key = "#date")
    public OptionalDouble recupererTemperatureMoyenne(LocalDate date) {
        log.info("Récupération de la température moyenne pour le {}", date);

        try {
            boolean estFutur = !date.isBefore(LocalDate.now());
            String endpoint = estFutur ? "/meteofrance" : "/meteofrance";

            OpenMeteoResponse response = restClient.get()
                    .uri(endpoint + "?latitude={lat}&longitude={lon}"
                                    + "&daily=temperature_2m_max,temperature_2m_min"
                                    + "&timezone={tz}&start_date={start}&end_date={end}",
                            latitude, longitude, timezone, date.toString(), date.toString())
                    .retrieve()
                    .body(OpenMeteoResponse.class);

            if (response != null && response.daily() != null
                    && response.daily().time() != null && !response.daily().time().isEmpty()) {
                double temp = response.daily().temperatureMoyenne(0);
                log.debug("Température {} : {:.1f}°C", date, temp);
                return OptionalDouble.of(temp);
            }

            return OptionalDouble.empty();

        } catch (RestClientException e) {
            log.error("Erreur Open-Meteo pour le {} : {}", date, e.getMessage());
            return OptionalDouble.empty();
        }
    }

    @Override
    public Map<LocalDate, Double> recupererHistoriqueTemperatures(LocalDate debut, LocalDate fin) {
        log.info("Récupération historique températures du {} au {}", debut, fin);

        Map<LocalDate, Double> resultat = new LinkedHashMap<>();

        try {
            OpenMeteoResponse response = restClient.get()
                    .uri("/meteofrance?latitude={lat}&longitude={lon}"
                                    + "&daily=temperature_2m_max,temperature_2m_min"
                                    + "&timezone={tz}&start_date={start}&end_date={end}",
                            latitude, longitude, timezone, debut.toString(), fin.toString())
                    .retrieve()
                    .body(OpenMeteoResponse.class);

            if (response != null && response.daily() != null && response.daily().time() != null) {
                for (int i = 0; i < response.daily().time().size(); i++) {
                    LocalDate date = LocalDate.parse(response.daily().time().get(i));
                    double temp = response.daily().temperatureMoyenne(i);
                    resultat.put(date, temp);
                }
            }

        } catch (RestClientException e) {
            log.error("Erreur historique Open-Meteo : {}", e.getMessage());
        }

        return resultat;
    }
}

package fr.tempo.prevision.infrastructure.adapter.out.meteo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTOs de réponse de l'API Open-Meteo.
 *
 * <p>Mappe la structure JSON retournée par les endpoints forecast et archive.</p>
 *
 * @see <a href="https://open-meteo.com/en/docs">Documentation Open-Meteo</a>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenMeteoResponse(
        @JsonProperty("latitude") double latitude,
        @JsonProperty("longitude") double longitude,
        @JsonProperty("daily") DailyData daily
) {

    /**
     * Données journalières agrégées.
     *
     * @param time                dates au format YYYY-MM-DD
     * @param temperature2mMean   températures moyennes en °C
     * @param temperature2mMax    températures maximales en °C (optionnel)
     * @param temperature2mMin    températures minimales en °C (optionnel)
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DailyData(
            @JsonProperty("time") List<String> time,
            @JsonProperty("temperature_2m_mean") List<Double> temperature2mMean,
            @JsonProperty("temperature_2m_max") List<Double> temperature2mMax,
            @JsonProperty("temperature_2m_min") List<Double> temperature2mMin
    ) {

        /**
         * Calcule la température moyenne à partir de min et max si mean n'est pas disponible.
         *
         * @param index l'index dans les listes
         * @return la température moyenne en °C
         */
        public double temperatureMoyenne(int index) {
            if (temperature2mMean != null && index < temperature2mMean.size()
                    && temperature2mMean.get(index) != null) {
                return temperature2mMean.get(index);
            }
            if (temperature2mMax != null && temperature2mMin != null
                    && index < temperature2mMax.size() && index < temperature2mMin.size()) {
                return (temperature2mMax.get(index) + temperature2mMin.get(index)) / 2.0;
            }
            throw new IllegalStateException("Température indisponible pour l'index " + index);
        }
    }
}

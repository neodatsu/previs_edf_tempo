package fr.tempo.prevision.infrastructure.adapter.out.odre;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTOs de réponse de l'API ODRE (Open Data Réseaux Énergies).
 *
 * <p>Mappe la structure JSON retournée par l'API v2.1 du dataset éCO2mix.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OdreResponse(
        @JsonProperty("total_count") int totalCount,
        @JsonProperty("results") List<OdreRecord> results
) {

    /**
     * Enregistrement unitaire éCO2mix.
     *
     * @param consommation consommation nationale en MW (peut être {@code null})
     * @param eolien       production éolienne en MW (peut être {@code null})
     * @param solaire      production solaire en MW (peut être {@code null})
     * @param date         date au format YYYY-MM-DD
     * @param heure        heure au format HH:MM
     * @param dateHeure    horodatage ISO 8601
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OdreRecord(
            @JsonProperty("consommation") Integer consommation,
            @JsonProperty("eolien") Integer eolien,
            @JsonProperty("solaire") Integer solaire,
            @JsonProperty("date") String date,
            @JsonProperty("heure") String heure,
            @JsonProperty("date_heure") String dateHeure
    ) {

        /**
         * Indique si cet enregistrement contient des données exploitables.
         *
         * @return {@code true} si la consommation est renseignée
         */
        public boolean estExploitable() {
            return consommation != null && consommation > 0;
        }

        /**
         * Retourne la production éolienne ou 0 si indisponible.
         *
         * @return la production éolienne en MW
         */
        public int eolienOuZero() {
            return eolien != null ? eolien : 0;
        }

        /**
         * Retourne la production solaire ou 0 si indisponible.
         *
         * @return la production solaire en MW
         */
        public int solaireOuZero() {
            return solaire != null ? solaire : 0;
        }
    }
}

package fr.tempo.prevision.infrastructure.adapter.out.tempo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO de réponse de l'API EDF Commerce pour le calendrier Tempo.
 *
 * <p>Modélise la réponse de l'endpoint
 * {@code /commerce/activet/v1/calendrier-jours-effacement?option=TEMPO}.</p>
 *
 * <p>Structure JSON :</p>
 * <pre>{@code
 * {
 *   "content": {
 *     "options": [{
 *       "calendrier": [{
 *         "dateApplication": "2025-9-1",
 *         "statut": "TEMPO_BLEU"
 *       }]
 *     }]
 *   }
 * }
 * }</pre>
 *
 * <p>Les dates sont au format {@code YYYY-MM-DD} (ISO) ou {@code YYYY-M-D} (sans zéro initial).</p>
 * <p>Les statuts possibles sont : {@code TEMPO_BLEU}, {@code TEMPO_BLANC}, {@code TEMPO_ROUGE}.</p>
 *
 * @see <a href="https://api-commerce.edf.fr">API EDF Commerce</a>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EdfCommerceCalendrierResponse(
        @JsonProperty("content") Content content
) {

    /**
     * Contenu principal de la réponse.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(
            @JsonProperty("options") List<Option> options
    ) {}

    /**
     * Option Tempo contenant le calendrier.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Option(
            @JsonProperty("calendrier") List<Jour> calendrier
    ) {}

    /**
     * Jour du calendrier Tempo avec date et statut.
     *
     * @param dateApplication date au format {@code YYYY-M-D} (ex: "2025-9-1")
     * @param statut          statut Tempo ({@code TEMPO_BLEU}, {@code TEMPO_BLANC}, {@code TEMPO_ROUGE})
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Jour(
            @JsonProperty("dateApplication") String dateApplication,
            @JsonProperty("statut") String statut
    ) {}

    /**
     * Indique si la réponse contient un calendrier exploitable.
     *
     * @return {@code true} si le calendrier est présent et non vide
     */
    public boolean hasCalendrier() {
        return content != null
                && content.options() != null
                && !content.options().isEmpty()
                && content.options().getFirst().calendrier() != null
                && !content.options().getFirst().calendrier().isEmpty();
    }

    /**
     * Extrait la liste des jours du calendrier.
     *
     * @return la liste des jours, ou une liste vide si le calendrier n'est pas disponible
     */
    public List<Jour> extraireJours() {
        if (!hasCalendrier()) {
            return List.of();
        }
        return content.options().getFirst().calendrier();
    }
}

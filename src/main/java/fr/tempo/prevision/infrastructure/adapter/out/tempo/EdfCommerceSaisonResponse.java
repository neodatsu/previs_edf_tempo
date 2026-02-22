package fr.tempo.prevision.infrastructure.adapter.out.tempo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO de réponse de l'API EDF Commerce pour les saisons Tempo.
 *
 * <p>Modélise la réponse de l'endpoint
 * {@code /commerce/activet/v1/saisons/search?option=TEMPO&dateReference=YYYY-MM-DD}.</p>
 *
 * <p>Structure JSON :</p>
 * <pre>{@code
 * {
 *   "errors": [],
 *   "content": [
 *     {
 *       "typeJourEff": "TEMPO_ROUGE",
 *       "nombreJours": 22,
 *       "nombreJoursTires": 9,
 *       "etat": "OUVERTE"
 *     }
 *   ]
 * }
 * }</pre>
 *
 * @see <a href="https://api-commerce.edf.fr">API EDF Commerce</a>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EdfCommerceSaisonResponse(
        @JsonProperty("errors") List<Object> errors,
        @JsonProperty("content") List<SaisonEntry> content
) {

    /**
     * Entrée de saison pour un type de jour Tempo.
     *
     * @param typeJourEff      type de jour ({@code TEMPO_ROUGE}, {@code TEMPO_BLANC}, {@code TEMPO_BLEU})
     * @param nombreJours      nombre total de jours pour ce type dans la saison
     * @param nombreJoursTires nombre de jours déjà tirés/placés
     * @param etat             état de la saison ({@code OUVERTE}, {@code FERMEE})
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SaisonEntry(
            @JsonProperty("typeJourEff") String typeJourEff,
            @JsonProperty("nombreJours") int nombreJours,
            @JsonProperty("nombreJoursTires") int nombreJoursTires,
            @JsonProperty("etat") String etat
    ) {}

    /**
     * Indique si la réponse contient des données exploitables.
     *
     * @return {@code true} si le contenu est présent et non vide
     */
    public boolean hasContent() {
        return content != null && !content.isEmpty();
    }

    /**
     * Retourne le nombre de jours tirés pour un type donné.
     *
     * @param typeJourEff le type (ex: {@code TEMPO_ROUGE})
     * @return le nombre de jours tirés, ou 0 si non trouvé
     */
    public int nombreJoursTires(String typeJourEff) {
        if (!hasContent()) return 0;
        return content.stream()
                .filter(e -> typeJourEff.equals(e.typeJourEff()))
                .mapToInt(SaisonEntry::nombreJoursTires)
                .findFirst()
                .orElse(0);
    }
}

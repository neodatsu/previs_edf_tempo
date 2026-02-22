package fr.tempo.prevision.domain.model;

/**
 * Consommation nette normalisée (sans unité).
 *
 * <p>La normalisation rend les données comparables aux données de calibration
 * de l'algorithme RTE. Deux méthodes sont disponibles :</p>
 * <ul>
 *   <li><b>Simplifiée</b> : {@code (Cnette - 46050) / 2160}</li>
 *   <li><b>Complète</b> : basée sur des quantiles glissants et correction de température</li>
 * </ul>
 *
 * @param valeur     la valeur normalisée
 * @param methode    la méthode de normalisation utilisée
 */
public record NormalizedConsumption(
        double valeur,
        Methode methode
) {

    /**
     * Méthodes de normalisation disponibles.
     */
    public enum Methode {
        /** Normalisation simplifiée (valeurs fixes issues de l'historique 2014-2015) */
        SIMPLIFIEE,
        /** Normalisation complète avec quantiles glissants et correction de température */
        COMPLETE
    }
}

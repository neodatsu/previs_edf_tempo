package fr.tempo.prevision.domain.model;

/**
 * Résultat du calcul des seuils de déclenchement Tempo.
 *
 * <p>L'algorithme RTE utilise deux seuils linéaires dépendant de l'avancement
 * dans l'année Tempo et du stock restant :</p>
 * <ul>
 *   <li><b>Seuil blanc+rouge</b> : {@code 4.00 - 0.015 * j - 0.026 * (Srouge + Sblanc)}</li>
 *   <li><b>Seuil rouge</b> : {@code 3.15 - 0.01 * j - 0.031 * Srouge}</li>
 * </ul>
 *
 * @param seuilBlancRouge  seuil de déclenchement blanc ou rouge
 * @param seuilRouge       seuil de déclenchement rouge uniquement
 * @param jourTempo        numéro du jour dans l'année Tempo (1 = 1er septembre)
 * @param stockUtilise     stock utilisé pour le calcul
 */
public record ThresholdResult(
        double seuilBlancRouge,
        double seuilRouge,
        int jourTempo,
        DayStock stockUtilise
) {

    /**
     * Détermine si la consommation normalisée franchit le seuil blanc+rouge.
     *
     * @param consommationNormalisee la consommation nette normalisée
     * @return {@code true} si le seuil blanc+rouge est franchi
     */
    public boolean franchitSeuilBlancRouge(double consommationNormalisee) {
        return consommationNormalisee > seuilBlancRouge;
    }

    /**
     * Détermine si la consommation normalisée franchit le seuil rouge.
     *
     * @param consommationNormalisee la consommation nette normalisée
     * @return {@code true} si le seuil rouge est franchi
     */
    public boolean franchitSeuilRouge(double consommationNormalisee) {
        return consommationNormalisee > seuilRouge;
    }
}

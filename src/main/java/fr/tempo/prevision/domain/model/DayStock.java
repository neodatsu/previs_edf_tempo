package fr.tempo.prevision.domain.model;

import fr.tempo.prevision.shared.TempoConstants;

/**
 * Stock restant de jours Tempo par couleur pour la saison en cours.
 *
 * <p>Le stock est décrémenté chaque jour en fonction de la couleur attribuée.
 * Il est utilisé par l'algorithme pour calculer les seuils dynamiques.</p>
 *
 * @param restantsRouge nombre de jours rouges restants à placer
 * @param restantsBlanc nombre de jours blancs restants à placer
 */
public record DayStock(
        int restantsRouge,
        int restantsBlanc
) {

    /**
     * Constructeur avec validation.
     */
    public DayStock {
        if (restantsRouge < 0) {
            throw new IllegalArgumentException("Le stock de jours rouges ne peut pas être négatif : " + restantsRouge);
        }
        if (restantsBlanc < 0) {
            throw new IllegalArgumentException("Le stock de jours blancs ne peut pas être négatif : " + restantsBlanc);
        }
    }

    /**
     * Crée un stock initial pour le début d'une année Tempo.
     *
     * @return un stock complet (22 rouges, 43 blancs)
     */
    public static DayStock initial() {
        return new DayStock(TempoConstants.JOURS_ROUGES_PAR_AN, TempoConstants.JOURS_BLANCS_PAR_AN);
    }

    /**
     * Retourne le stock total restant de jours blancs et rouges combinés.
     *
     * @return la somme des jours blancs et rouges restants
     */
    public int totalBlancRouge() {
        return restantsBlanc + restantsRouge;
    }

    /**
     * Retourne un nouveau stock après placement d'un jour rouge.
     *
     * @return le stock mis à jour
     * @throws IllegalStateException si le stock de rouges est épuisé
     */
    public DayStock apresJourRouge() {
        if (restantsRouge <= 0) {
            throw new IllegalStateException("Plus de jours rouges disponibles dans le stock");
        }
        return new DayStock(restantsRouge - 1, restantsBlanc);
    }

    /**
     * Retourne un nouveau stock après placement d'un jour blanc.
     *
     * @return le stock mis à jour
     * @throws IllegalStateException si le stock de blancs est épuisé
     */
    public DayStock apresJourBlanc() {
        if (restantsBlanc <= 0) {
            throw new IllegalStateException("Plus de jours blancs disponibles dans le stock");
        }
        return new DayStock(restantsRouge, restantsBlanc - 1);
    }

    /**
     * Indique si des jours rouges sont encore disponibles.
     *
     * @return {@code true} si au moins un jour rouge reste
     */
    public boolean aDesRougesDisponibles() {
        return restantsRouge > 0;
    }

    /**
     * Indique si des jours blancs sont encore disponibles.
     *
     * @return {@code true} si au moins un jour blanc reste
     */
    public boolean aDesBlancsDisponibles() {
        return restantsBlanc > 0;
    }
}

package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.TempoColor;
import fr.tempo.prevision.domain.model.TempoDay;
import fr.tempo.prevision.domain.model.TempoYear;
import fr.tempo.prevision.shared.TempoConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Vérificateur des contraintes de placement des jours Tempo.
 *
 * <p>Contraintes définies par la CRE :</p>
 * <ul>
 *   <li>Jours rouges : du 1er nov au 31 mars, pas le week-end, max 5 consécutifs</li>
 *   <li>Jours blancs : toute l'année sauf dimanche</li>
 *   <li>Stock : vérification que le stock n'est pas épuisé</li>
 * </ul>
 */
@Service
public class PlacementConstraintChecker {

    private static final Logger log = LoggerFactory.getLogger(PlacementConstraintChecker.class);

    /**
     * Vérifie si un jour peut être marqué rouge.
     *
     * @param date         la date à vérifier
     * @param anneeTempo   l'année Tempo courante
     * @param stock        le stock restant
     * @param historique   les jours déjà placés (pour vérifier les consécutifs)
     * @return {@code true} si le placement rouge est autorisé
     */
    public boolean peutEtreRouge(LocalDate date, TempoYear anneeTempo, DayStock stock,
                                  List<TempoDay> historique) {
        if (!stock.aDesRougesDisponibles()) {
            log.debug("Rouge impossible le {} : stock épuisé", date);
            return false;
        }

        if (!anneeTempo.estEligibleRouge(date)) {
            log.debug("Rouge impossible le {} : hors période ou week-end", date);
            return false;
        }

        if (depasseRougesConsecutifs(date, historique)) {
            log.debug("Rouge impossible le {} : dépassement des {} jours consécutifs",
                    date, TempoConstants.MAX_ROUGES_CONSECUTIFS);
            return false;
        }

        return true;
    }

    /**
     * Vérifie si un jour peut être marqué blanc.
     *
     * @param date       la date à vérifier
     * @param anneeTempo l'année Tempo courante
     * @param stock      le stock restant
     * @return {@code true} si le placement blanc est autorisé
     */
    public boolean peutEtreBlanc(LocalDate date, TempoYear anneeTempo, DayStock stock) {
        if (!stock.aDesBlancsDisponibles()) {
            log.debug("Blanc impossible le {} : stock épuisé", date);
            return false;
        }

        if (!anneeTempo.estEligibleBlanc(date)) {
            log.debug("Blanc impossible le {} : dimanche", date);
            return false;
        }

        return true;
    }

    /**
     * Vérifie si le placement d'un jour rouge dépasserait la limite de 5 consécutifs.
     *
     * @param date       la date candidate
     * @param historique les jours déjà placés
     * @return {@code true} si la limite serait dépassée
     */
    private boolean depasseRougesConsecutifs(LocalDate date, List<TempoDay> historique) {
        int consecutifs = 0;

        for (int i = 1; i <= TempoConstants.MAX_ROUGES_CONSECUTIFS; i++) {
            LocalDate jourPrecedent = date.minusDays(i);
            boolean estRouge = historique.stream()
                    .anyMatch(j -> j.date().equals(jourPrecedent) && j.estRouge());
            if (estRouge) {
                consecutifs++;
            } else {
                break;
            }
        }

        return consecutifs >= TempoConstants.MAX_ROUGES_CONSECUTIFS;
    }
}

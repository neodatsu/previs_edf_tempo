package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Moteur de décision Tempo : détermine la couleur d'un jour.
 *
 * <p>Implémente l'arbre de décision décrit dans la fiche RTE (page 5) :</p>
 * <ol>
 *   <li>Si Cstd &gt; seuil blanc+rouge :
 *     <ol>
 *       <li>Si Cstd &gt; seuil rouge ET contraintes rouges respectées → ROUGE</li>
 *       <li>Sinon si contraintes blanches respectées → BLANC</li>
 *       <li>Sinon → BLEU</li>
 *     </ol>
 *   </li>
 *   <li>Sinon → BLEU</li>
 * </ol>
 */
@Service
public class TempoDecisionEngine {

    private static final Logger log = LoggerFactory.getLogger(TempoDecisionEngine.class);

    private final NormalizationService normalizationService;
    private final ThresholdCalculator thresholdCalculator;
    private final PlacementConstraintChecker constraintChecker;

    /**
     * Crée le moteur de décision avec ses dépendances.
     *
     * @param normalizationService  le service de normalisation
     * @param thresholdCalculator   le calculateur de seuils
     * @param constraintChecker     le vérificateur de contraintes
     */
    public TempoDecisionEngine(NormalizationService normalizationService,
                                ThresholdCalculator thresholdCalculator,
                                PlacementConstraintChecker constraintChecker) {
        this.normalizationService = normalizationService;
        this.thresholdCalculator = thresholdCalculator;
        this.constraintChecker = constraintChecker;
    }

    /**
     * Détermine la couleur d'un jour Tempo.
     *
     * @param date              la date à évaluer
     * @param consommationNette la consommation nette du jour
     * @param stock             le stock restant de jours
     * @param anneeTempo        l'année Tempo courante
     * @param historique        les jours déjà placés cette saison
     * @return le résultat complet de la décision
     */
    public DecisionResult decider(LocalDate date, NetConsumption consommationNette,
                                   DayStock stock, TempoYear anneeTempo,
                                   List<TempoDay> historique) {

        // Étape 1 : Normalisation
        NormalizedConsumption cstd = normalizationService.normaliser(consommationNette);

        // Étape 2 : Calcul des seuils
        int jourTempo = anneeTempo.jourTempo(date);
        ThresholdResult seuils = thresholdCalculator.calculer(jourTempo, stock);

        // Étape 3 : Arbre de décision
        TempoColor couleur = appliquerArbreDecision(date, cstd, seuils, stock, anneeTempo, historique);

        log.info("Décision pour le {} : {} (Cstd={:.4f}, seuilBR={:.4f}, seuilR={:.4f})",
                date, couleur.libelle(), cstd.valeur(), seuils.seuilBlancRouge(), seuils.seuilRouge());

        return new DecisionResult(couleur, cstd, seuils);
    }

    /**
     * Applique l'arbre de décision de la fiche RTE.
     */
    private TempoColor appliquerArbreDecision(LocalDate date, NormalizedConsumption cstd,
                                               ThresholdResult seuils, DayStock stock,
                                               TempoYear anneeTempo, List<TempoDay> historique) {

        // Premier seuil : blanc+rouge
        if (!seuils.franchitSeuilBlancRouge(cstd.valeur())) {
            return TempoColor.BLEU;
        }

        // Deuxième seuil : rouge
        if (seuils.franchitSeuilRouge(cstd.valeur())) {
            // Vérification contraintes rouges
            if (constraintChecker.peutEtreRouge(date, anneeTempo, stock, historique)) {
                return TempoColor.ROUGE;
            }
            // Fallback : vérification contraintes blanches
            if (constraintChecker.peutEtreBlanc(date, anneeTempo, stock)) {
                return TempoColor.BLANC;
            }
            return TempoColor.BLEU;
        }

        // Seuil blanc+rouge franchi mais pas le rouge : vérification contraintes blanches
        if (constraintChecker.peutEtreBlanc(date, anneeTempo, stock)) {
            return TempoColor.BLANC;
        }

        return TempoColor.BLEU;
    }

    /**
     * Résultat intermédiaire de la décision du moteur Tempo.
     *
     * @param couleur                  la couleur décidée
     * @param consommationNormalisee   la consommation normalisée
     * @param seuils                   les seuils calculés
     */
    public record DecisionResult(
            TempoColor couleur,
            NormalizedConsumption consommationNormalisee,
            ThresholdResult seuils
    ) {}
}

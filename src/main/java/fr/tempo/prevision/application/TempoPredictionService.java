package fr.tempo.prevision.application;

import fr.tempo.prevision.domain.model.*;
import fr.tempo.prevision.domain.port.in.PredictTempoColorUseCase;
import fr.tempo.prevision.domain.port.out.ConsumptionDataPort;
import fr.tempo.prevision.domain.port.out.TempoCalendarPort;
import fr.tempo.prevision.domain.service.TempoDecisionEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service applicatif orchestrant la prévision Tempo.
 *
 * <p>Ce service coordonne les appels aux différents ports de sortie (données de consommation,
 * calendrier Tempo) et utilise le moteur de décision du domaine pour produire une prévision.</p>
 *
 * <p>Flux principal :</p>
 * <ol>
 *   <li>Récupération du stock restant via le calendrier officiel EDF</li>
 *   <li>Récupération de la consommation nette (réelle ou prévisionnelle)</li>
 *   <li>Application de l'algorithme RTE (normalisation → seuils → décision)</li>
 *   <li>Comparaison avec la couleur officielle si disponible</li>
 * </ol>
 */
@Service
public class TempoPredictionService implements PredictTempoColorUseCase {

    private static final Logger log = LoggerFactory.getLogger(TempoPredictionService.class);

    /** Confiance de base du modèle simplifié (estimation) */
    private static final double CONFIANCE_BASE = 0.70;

    /** Bonus de confiance lorsque les données réelles sont utilisées */
    private static final double BONUS_DONNEES_REELLES = 0.10;

    /** Bonus de confiance lorsque la marge sur le seuil est large */
    private static final double BONUS_MARGE_LARGE = 0.05;

    private final ConsumptionDataPort consumptionDataPort;
    private final TempoCalendarPort tempoCalendarPort;
    private final TempoDecisionEngine decisionEngine;

    /**
     * Crée le service de prévision Tempo.
     *
     * @param consumptionDataPort le port d'accès aux données de consommation
     * @param tempoCalendarPort   le port d'accès au calendrier Tempo
     * @param decisionEngine      le moteur de décision du domaine
     */
    public TempoPredictionService(ConsumptionDataPort consumptionDataPort,
                                   TempoCalendarPort tempoCalendarPort,
                                   TempoDecisionEngine decisionEngine) {
        this.consumptionDataPort = consumptionDataPort;
        this.tempoCalendarPort = tempoCalendarPort;
        this.decisionEngine = decisionEngine;
    }

    @Override
    public TempoPrediction predireDemain() {
        return predire(LocalDate.now().plusDays(1));
    }

    @Override
    public TempoPrediction predire(LocalDate date) {
        log.info("=== Début prévision Tempo pour le {} ===", date);

        TempoYear anneeTempo = new TempoYear(date);
        String periode = anneeTempo.periode();

        // 1. Récupération du stock restant depuis le calendrier officiel EDF
        DayStock stock = tempoCalendarPort.calculerStockRestant(periode);
        List<TempoDay> historique = tempoCalendarPort.recupererCalendrierSaison(periode);

        // 2. Récupération de la consommation nette
        NetConsumption consommationNette = consumptionDataPort.recupererConsommationNette(date)
                .orElseGet(() -> {
                    log.warn("Consommation indisponible pour le {}, utilisation de J-1", date);
                    return consumptionDataPort.recupererConsommationNette(date.minusDays(1))
                            .orElseGet(() -> {
                                log.warn("Fallback sur consommation par défaut (moyenne)");
                                return NetConsumption.calculer(date, 46050, 0, 0, true);
                            });
                });

        // 3. Application de l'algorithme RTE
        TempoDecisionEngine.DecisionResult decision = decisionEngine.decider(
                date, consommationNette, stock, anneeTempo, historique);

        // 4. Récupération de la couleur officielle (si disponible)
        TempoColor couleurOfficielle = tempoCalendarPort.recupererCouleurOfficielle(date).orElse(null);

        // 5. Calcul de la confiance
        double confiance = calculerConfiance(consommationNette, decision);

        TempoPrediction prediction = new TempoPrediction(
                date,
                decision.couleur(),
                couleurOfficielle,
                confiance,
                consommationNette,
                decision.consommationNormalisee(),
                decision.seuils(),
                stock,
                LocalDateTime.now()
        );

        log.info("=== Prévision {} : {} (confiance {:.0f}%, officiel : {}) ===",
                date, prediction.couleurPredite().libelle(),
                prediction.confiance() * 100,
                couleurOfficielle != null ? couleurOfficielle.libelle() : "N/A");

        return prediction;
    }

    @Override
    public DayStock recupererStockRestant() {
        TempoYear anneeTempo = new TempoYear(LocalDate.now());
        return tempoCalendarPort.calculerStockRestant(anneeTempo.periode());
    }

    /**
     * Calcule le niveau de confiance de la prévision.
     *
     * <p>La confiance est estimée à partir de :</p>
     * <ul>
     *   <li>La base du modèle simplifié (~70%)</li>
     *   <li>Un bonus si les données réelles sont utilisées (+10%)</li>
     *   <li>Un bonus si la marge par rapport au seuil est large (+5%)</li>
     * </ul>
     *
     * @param consommation la consommation nette utilisée
     * @param decision     le résultat de la décision
     * @return la confiance entre 0.0 et 1.0
     */
    private double calculerConfiance(NetConsumption consommation,
                                      TempoDecisionEngine.DecisionResult decision) {
        double confiance = CONFIANCE_BASE;

        // Bonus données réelles
        if (!consommation.estPrevision()) {
            confiance += BONUS_DONNEES_REELLES;
        }

        // Bonus marge large (>0.5 au-dessus ou en-dessous du seuil)
        double cstd = decision.consommationNormalisee().valeur();
        double seuilBR = decision.seuils().seuilBlancRouge();
        if (Math.abs(cstd - seuilBR) > 0.5) {
            confiance += BONUS_MARGE_LARGE;
        }

        return Math.min(confiance, 0.95);
    }
}

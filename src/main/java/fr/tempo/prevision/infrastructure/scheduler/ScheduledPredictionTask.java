package fr.tempo.prevision.infrastructure.scheduler;

import fr.tempo.prevision.domain.model.TempoPrediction;
import fr.tempo.prevision.domain.port.in.PredictTempoColorUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Tache planifiee de prediction quotidienne Tempo.
 *
 * <p>Execute automatiquement la prediction de la couleur de demain
 * aux horaires configures dans {@code application.yml}.</p>
 *
 * <p>Horaires recommandes (configures par defaut) :</p>
 * <ul>
 *   <li><b>08h00</b> : apres la publication RTE (~7h-7h30), premiere prediction du matin</li>
 *   <li><b>11h30</b> : apres l'annonce contractuelle EDF (~11h), verification de concordance</li>
 * </ul>
 *
 * <p>Chronologie quotidienne des publications Tempo :</p>
 * <ol>
 *   <li><b>~7h00-7h30</b> : RTE calcule et publie sa prevision interne</li>
 *   <li><b>~11h00</b> : EDF fait l'annonce contractuelle et finale de la couleur de J+1</li>
 *   <li><b>~17h00</b> : La couleur officielle de J+1 est publiee sur les APIs publiques</li>
 * </ol>
 */
@Component
@EnableScheduling
public class ScheduledPredictionTask {

    private static final Logger log = LoggerFactory.getLogger(ScheduledPredictionTask.class);

    private final PredictTempoColorUseCase predictUseCase;

    /**
     * Cree la tache planifiee.
     *
     * @param predictUseCase le cas d'utilisation de prediction
     */
    public ScheduledPredictionTask(PredictTempoColorUseCase predictUseCase) {
        this.predictUseCase = predictUseCase;
    }

    /**
     * Prediction principale : executee apres la publication RTE du matin.
     *
     * <p>A 08h00, les donnees de consommation de la veille sont disponibles sur ODRE
     * et RTE a deja calcule sa prevision interne. C'est le moment optimal pour
     * obtenir une premiere prediction fiable.</p>
     */
    @Scheduled(cron = "${scheduler.prediction-principale.cron}")
    public void predictionPrincipale() {
        log.info("=== Prediction planifiee principale (post-RTE) ===");
        try {
            TempoPrediction prediction = predictUseCase.predireDemain();
            log.info("Resultat : {} -> {} (confiance {}%)",
                    prediction.date(),
                    prediction.couleurPredite().libelle(),
                    Math.round(prediction.confiance() * 100));
        } catch (Exception e) {
            log.error("Erreur lors de la prediction planifiee : {}", e.getMessage(), e);
        }
    }

    /**
     * Verification : executee apres l'annonce contractuelle EDF.
     *
     * <p>A 11h30, EDF a publie l'annonce officielle (~11h). Cette execution
     * permet de comparer notre prediction avec le resultat officiel et
     * de detecter les divergences.</p>
     */
    @Scheduled(cron = "${scheduler.verification.cron}")
    public void verification() {
        log.info("=== Verification planifiee (post-EDF) ===");
        try {
            TempoPrediction prediction = predictUseCase.predireDemain();

            if (prediction.couleurOfficielleDisponible()) {
                boolean concordant = prediction.correspondAuResultatOfficiel();
                log.info("Comparaison : prediction={}, officiel={} -> {}",
                        prediction.couleurPredite().libelle(),
                        prediction.couleurOfficielle().libelle(),
                        concordant ? "CONCORDANT" : "DIVERGENT");

                if (!concordant) {
                    log.warn("DIVERGENCE detectee pour le {} : notre algo dit {}, EDF dit {}",
                            prediction.date(),
                            prediction.couleurPredite().libelle(),
                            prediction.couleurOfficielle().libelle());
                }
            } else {
                log.info("Couleur officielle pas encore disponible pour le {}",
                        prediction.date());
            }
        } catch (Exception e) {
            log.error("Erreur lors de la verification planifiee : {}", e.getMessage(), e);
        }
    }
}

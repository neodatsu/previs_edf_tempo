package fr.tempo.prevision.infrastructure.adapter.in.rest;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.TempoPrediction;
import fr.tempo.prevision.domain.port.in.PredictTempoColorUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Contrôleur REST exposant les endpoints de prévision Tempo.
 *
 * <p>Endpoints disponibles :</p>
 * <ul>
 *   <li>{@code GET /api/tempo/prediction/demain} : prévision pour demain</li>
 *   <li>{@code GET /api/tempo/prediction/{date}} : prévision pour une date</li>
 *   <li>{@code GET /api/tempo/stock} : stock restant de jours</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/tempo")
public class TempoPredictionController {

    private final PredictTempoColorUseCase predictUseCase;

    /**
     * Crée le contrôleur de prévision Tempo.
     *
     * @param predictUseCase le cas d'utilisation de prévision
     */
    public TempoPredictionController(PredictTempoColorUseCase predictUseCase) {
        this.predictUseCase = predictUseCase;
    }

    /**
     * Prédit la couleur Tempo pour demain.
     *
     * @return la prévision complète au format JSON
     */
    @GetMapping("/prediction/demain")
    public ResponseEntity<PredictionResponse> predireDemain() {
        TempoPrediction prediction = predictUseCase.predireDemain();
        return ResponseEntity.ok(PredictionResponse.fromDomain(prediction));
    }

    /**
     * Prédit la couleur Tempo pour une date spécifique.
     *
     * @param dateStr la date au format YYYY-MM-DD
     * @return la prévision complète au format JSON
     */
    @GetMapping("/prediction/{date}")
    public ResponseEntity<?> predire(@PathVariable("date") String dateStr) {
        try {
            LocalDate date = LocalDate.parse(dateStr);
            TempoPrediction prediction = predictUseCase.predire(date);
            return ResponseEntity.ok(PredictionResponse.fromDomain(prediction));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("erreur", "Format de date invalide. Utilisez YYYY-MM-DD."));
        }
    }

    /**
     * Retourne le stock restant de jours Tempo pour la saison en cours.
     *
     * @return le stock par couleur
     */
    @GetMapping("/stock")
    public ResponseEntity<StockResponse> stockRestant() {
        DayStock stock = predictUseCase.recupererStockRestant();
        return ResponseEntity.ok(StockResponse.fromDomain(stock));
    }

    /**
     * DTO de réponse pour une prévision Tempo.
     */
    public record PredictionResponse(
            String date,
            String couleurPredite,
            String couleurOfficielle,
            double confiancePourcent,
            double consommationNetteMW,
            double consommationNormalisee,
            SeuilsResponse seuils,
            StockResponse stock,
            String horodatage
    ) {

        /**
         * Convertit un objet domaine en DTO de réponse.
         *
         * @param p la prévision du domaine
         * @return le DTO de réponse
         */
        static PredictionResponse fromDomain(TempoPrediction p) {
            return new PredictionResponse(
                    p.date().toString(),
                    p.couleurPredite().libelle(),
                    p.couleurOfficielle() != null ? p.couleurOfficielle().libelle() : null,
                    Math.round(p.confiance() * 100.0),
                    p.consommationNette() != null ? p.consommationNette().valeurMW() : 0,
                    p.consommationNormalisee() != null ? p.consommationNormalisee().valeur() : 0,
                    p.seuils() != null ? new SeuilsResponse(
                            p.seuils().seuilBlancRouge(),
                            p.seuils().seuilRouge(),
                            p.seuils().jourTempo()) : null,
                    p.stock() != null ? StockResponse.fromDomain(p.stock()) : null,
                    p.horodatage().toString()
            );
        }
    }

    /**
     * DTO de réponse pour les seuils calculés.
     */
    public record SeuilsResponse(
            double seuilBlancRouge,
            double seuilRouge,
            int jourTempo
    ) {}

    /**
     * DTO de réponse pour le stock de jours restants.
     */
    public record StockResponse(
            int restantsRouge,
            int restantsBlanc,
            int totalRestants
    ) {

        /**
         * Convertit un objet domaine en DTO de réponse.
         *
         * @param stock le stock du domaine
         * @return le DTO de réponse
         */
        static StockResponse fromDomain(DayStock stock) {
            return new StockResponse(
                    stock.restantsRouge(),
                    stock.restantsBlanc(),
                    stock.totalBlancRouge()
            );
        }
    }
}

package fr.tempo.prevision.domain.port.in;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.TempoPrediction;

import java.time.LocalDate;

/**
 * Cas d'utilisation : prédire la couleur Tempo d'un jour donné.
 *
 * <p>Ce port d'entrée expose les opérations métier disponibles pour les
 * consommateurs de l'application (API REST, CLI, etc.).</p>
 */
public interface PredictTempoColorUseCase {

    /**
     * Prédit la couleur Tempo pour le lendemain.
     *
     * @return la prévision complète
     */
    TempoPrediction predireDemain();

    /**
     * Prédit la couleur Tempo pour une date spécifique.
     *
     * @param date la date à prédire
     * @return la prévision complète
     */
    TempoPrediction predire(LocalDate date);

    /**
     * Récupère le stock restant de jours Tempo pour la saison en cours.
     *
     * @return le stock de jours rouges et blancs restants
     */
    DayStock recupererStockRestant();
}

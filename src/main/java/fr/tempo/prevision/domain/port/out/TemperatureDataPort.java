package fr.tempo.prevision.domain.port.out;

import java.time.LocalDate;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Port de sortie pour la récupération des données de température.
 *
 * <p>Les données de température sont utilisées dans le processus de normalisation
 * complet de l'algorithme RTE (correction par le quantile 30% de la température).</p>
 */
public interface TemperatureDataPort {

    /**
     * Récupère la température moyenne journalière en France pour une date donnée.
     *
     * @param date la date souhaitée
     * @return la température en °C, ou vide si indisponible
     */
    OptionalDouble recupererTemperatureMoyenne(LocalDate date);

    /**
     * Récupère l'historique des températures moyennes journalières sur une période.
     *
     * @param debut date de début (incluse)
     * @param fin   date de fin (incluse)
     * @return une map date → température (°C)
     */
    Map<LocalDate, Double> recupererHistoriqueTemperatures(LocalDate debut, LocalDate fin);
}

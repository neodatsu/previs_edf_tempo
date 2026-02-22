package fr.tempo.prevision.domain.port.out;

import fr.tempo.prevision.domain.model.NetConsumption;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Port de sortie pour la récupération des données de consommation électrique.
 *
 * <p>Ce port abstrait l'accès aux données éCO2mix (consommation nationale,
 * production éolienne et photovoltaïque) indépendamment de la source.</p>
 */
public interface ConsumptionDataPort {

    /**
     * Récupère la consommation nette pour une date donnée.
     *
     * <p>Pour les dates futures (J+1), retourne les prévisions disponibles.
     * Pour les dates passées, retourne les données consolidées.</p>
     *
     * @param date la date souhaitée
     * @return la consommation nette, ou vide si indisponible
     */
    Optional<NetConsumption> recupererConsommationNette(LocalDate date);
}

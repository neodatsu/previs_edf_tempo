package fr.tempo.prevision.domain.port.out;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.TempoColor;
import fr.tempo.prevision.domain.model.TempoDay;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Port de sortie pour l'accès au calendrier Tempo officiel EDF/RTE.
 *
 * <p>Ce port permet de récupérer les couleurs déjà attribuées par EDF
 * et de calculer le stock restant de jours par couleur.</p>
 */
public interface TempoCalendarPort {

    /**
     * Récupère la couleur officielle EDF pour un jour donné.
     *
     * @param date la date à vérifier
     * @return la couleur officielle, ou vide si pas encore publiée
     */
    Optional<TempoColor> recupererCouleurOfficielle(LocalDate date);

    /**
     * Récupère le calendrier complet de la saison Tempo en cours.
     *
     * @param periode la période (ex: "2025-2026")
     * @return la liste des jours Tempo déjà colorés
     */
    List<TempoDay> recupererCalendrierSaison(String periode);

    /**
     * Calcule le stock restant de jours par couleur pour la saison en cours.
     *
     * <p>S'appuie sur le calendrier officiel EDF pour déterminer combien de jours
     * rouges et blancs restent à placer.</p>
     *
     * @param periode la période (ex: "2025-2026")
     * @return le stock restant
     */
    DayStock calculerStockRestant(String periode);
}

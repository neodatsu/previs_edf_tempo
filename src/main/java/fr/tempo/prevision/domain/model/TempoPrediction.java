package fr.tempo.prevision.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Résultat de la prévision de couleur Tempo pour un jour donné.
 *
 * <p>Contient la couleur prédite, le niveau de confiance, et les données intermédiaires
 * ayant conduit à la décision (seuils, consommation, stock).</p>
 *
 * @param date                      la date prédite
 * @param couleurPredite            la couleur Tempo prédite
 * @param couleurOfficielle         la couleur officielle EDF (si disponible, {@code null} sinon)
 * @param confiance                 le niveau de confiance entre 0.0 et 1.0
 * @param consommationNette         la consommation nette utilisée
 * @param consommationNormalisee    la consommation nette normalisée
 * @param seuils                    les seuils calculés
 * @param stock                     le stock de jours restants
 * @param horodatage                la date/heure de la prévision
 */
public record TempoPrediction(
        LocalDate date,
        TempoColor couleurPredite,
        TempoColor couleurOfficielle,
        double confiance,
        NetConsumption consommationNette,
        NormalizedConsumption consommationNormalisee,
        ThresholdResult seuils,
        DayStock stock,
        LocalDateTime horodatage
) {

    /**
     * Constructeur avec validation.
     */
    public TempoPrediction {
        Objects.requireNonNull(date, "La date ne peut pas être nulle");
        Objects.requireNonNull(couleurPredite, "La couleur prédite ne peut pas être nulle");
        Objects.requireNonNull(horodatage, "L'horodatage ne peut pas être nul");
    }

    /**
     * Indique si la prévision correspond à la couleur officielle EDF.
     *
     * @return {@code true} si les couleurs correspondent, {@code false} si elles diffèrent
     *         ou si la couleur officielle n'est pas disponible
     */
    public boolean correspondAuResultatOfficiel() {
        return couleurOfficielle != null && couleurPredite == couleurOfficielle;
    }

    /**
     * Indique si la couleur officielle est disponible.
     *
     * @return {@code true} si la couleur officielle a été récupérée
     */
    public boolean couleurOfficielleDisponible() {
        return couleurOfficielle != null;
    }
}

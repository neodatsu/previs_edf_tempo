package fr.tempo.prevision.domain.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Consommation nette journalière en MW.
 *
 * <p>La consommation nette est calculée comme la différence entre la consommation
 * nationale et la production d'électricité fatale (éolien + photovoltaïque),
 * sur une journée Tempo (06h - 06h).</p>
 *
 * <p>Formule : {@code Cnette = Consommation - (Production_éolienne + Production_solaire)}</p>
 *
 * @param date              la date de la journée Tempo
 * @param valeurMW          la consommation nette moyenne en MW
 * @param consommationMW    la consommation totale en MW
 * @param eolienMW          la production éolienne en MW
 * @param solaireMW         la production solaire en MW
 * @param estPrevision      {@code true} si basé sur des prévisions J+1
 */
public record NetConsumption(
        LocalDate date,
        double valeurMW,
        double consommationMW,
        double eolienMW,
        double solaireMW,
        boolean estPrevision
) {

    /**
     * Constructeur avec validation et calcul automatique de la consommation nette.
     */
    public NetConsumption {
        Objects.requireNonNull(date, "La date ne peut pas être nulle");
    }

    /**
     * Crée une consommation nette à partir des composantes.
     *
     * @param date           la date
     * @param consommationMW la consommation totale en MW
     * @param eolienMW       la production éolienne en MW
     * @param solaireMW      la production solaire en MW
     * @param estPrevision   {@code true} si données prévisionnelles
     * @return la consommation nette calculée
     */
    public static NetConsumption calculer(LocalDate date, double consommationMW,
                                          double eolienMW, double solaireMW,
                                          boolean estPrevision) {
        double valeur = consommationMW - (eolienMW + solaireMW);
        return new NetConsumption(date, valeur, consommationMW, eolienMW, solaireMW, estPrevision);
    }
}

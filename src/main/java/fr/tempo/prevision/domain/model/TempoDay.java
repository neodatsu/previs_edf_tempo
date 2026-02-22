package fr.tempo.prevision.domain.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Représente un jour du calendrier Tempo avec sa couleur.
 *
 * <p>Un jour Tempo est défini par sa date et la couleur qui lui est attribuée.
 * La journée Tempo s'étend de 06h00 à 06h00 le lendemain.</p>
 *
 * @param date    la date du jour
 * @param couleur la couleur attribuée au jour
 * @param periode la période Tempo (ex: "2025-2026")
 */
public record TempoDay(
        LocalDate date,
        TempoColor couleur,
        String periode
) {

    /**
     * Constructeur avec validation.
     */
    public TempoDay {
        Objects.requireNonNull(date, "La date ne peut pas être nulle");
        Objects.requireNonNull(couleur, "La couleur ne peut pas être nulle");
        Objects.requireNonNull(periode, "La période ne peut pas être nulle");
    }

    /**
     * Indique si ce jour est un jour rouge.
     *
     * @return {@code true} si le jour est rouge
     */
    public boolean estRouge() {
        return couleur == TempoColor.ROUGE;
    }

    /**
     * Indique si ce jour est un jour blanc.
     *
     * @return {@code true} si le jour est blanc
     */
    public boolean estBlanc() {
        return couleur == TempoColor.BLANC;
    }

    /**
     * Indique si ce jour est un jour bleu.
     *
     * @return {@code true} si le jour est bleu
     */
    public boolean estBleu() {
        return couleur == TempoColor.BLEU;
    }
}

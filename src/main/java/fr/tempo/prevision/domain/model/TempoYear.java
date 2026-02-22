package fr.tempo.prevision.domain.model;

import fr.tempo.prevision.shared.TempoConstants;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Agrégat représentant une année Tempo.
 *
 * <p>Une année Tempo s'étend du 1er septembre au 31 août de l'année suivante.
 * Elle contient 22 jours rouges et 43 jours blancs, le reste étant bleu.</p>
 *
 * <p>Cet agrégat est responsable du calcul du numéro de jour dans l'année Tempo
 * et de la validation des contraintes de placement.</p>
 */
public class TempoYear {

    private final LocalDate debut;
    private final LocalDate fin;
    private final String periode;

    /**
     * Crée une année Tempo à partir d'une date quelconque.
     *
     * @param date une date appartenant à l'année Tempo
     */
    public TempoYear(LocalDate date) {
        Objects.requireNonNull(date, "La date ne peut pas être nulle");

        if (date.getMonthValue() >= TempoConstants.MOIS_DEBUT_ANNEE_TEMPO) {
            this.debut = LocalDate.of(date.getYear(), TempoConstants.MOIS_DEBUT_ANNEE_TEMPO,
                    TempoConstants.JOUR_DEBUT_ANNEE_TEMPO);
            this.fin = LocalDate.of(date.getYear() + 1, 8, 31);
            this.periode = date.getYear() + "-" + (date.getYear() + 1);
        } else {
            this.debut = LocalDate.of(date.getYear() - 1, TempoConstants.MOIS_DEBUT_ANNEE_TEMPO,
                    TempoConstants.JOUR_DEBUT_ANNEE_TEMPO);
            this.fin = LocalDate.of(date.getYear(), 8, 31);
            this.periode = (date.getYear() - 1) + "-" + date.getYear();
        }
    }

    /**
     * Calcule le numéro du jour dans l'année Tempo (1 = 1er septembre).
     *
     * @param date la date à évaluer
     * @return le numéro du jour (à partir de 1)
     * @throws IllegalArgumentException si la date n'appartient pas à cette année Tempo
     */
    public int jourTempo(LocalDate date) {
        validerDateDansAnnee(date);
        return (int) ChronoUnit.DAYS.between(debut, date) + 1;
    }

    /**
     * Indique si un jour est éligible pour la couleur rouge.
     *
     * <p>Contraintes : entre le 1er novembre et le 31 mars, pas le week-end.</p>
     *
     * @param date la date à vérifier
     * @return {@code true} si le jour peut être rouge
     */
    public boolean estEligibleRouge(LocalDate date) {
        validerDateDansAnnee(date);
        return estDansPeriodeRouge(date) && !estWeekend(date);
    }

    /**
     * Indique si un jour est éligible pour la couleur blanche.
     *
     * <p>Contrainte : pas le dimanche.</p>
     *
     * @param date la date à vérifier
     * @return {@code true} si le jour peut être blanc
     */
    public boolean estEligibleBlanc(LocalDate date) {
        validerDateDansAnnee(date);
        return date.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    /**
     * Retourne la date de début de l'année Tempo.
     *
     * @return le 1er septembre
     */
    public LocalDate debut() {
        return debut;
    }

    /**
     * Retourne la date de fin de l'année Tempo.
     *
     * @return le 31 août
     */
    public LocalDate fin() {
        return fin;
    }

    /**
     * Retourne l'identifiant de la période (ex: "2025-2026").
     *
     * @return la période au format "YYYY-YYYY"
     */
    public String periode() {
        return periode;
    }

    /**
     * Calcule le nombre total de jours dans l'année Tempo.
     *
     * @return le nombre de jours
     */
    public int nombreTotalJours() {
        return (int) ChronoUnit.DAYS.between(debut, fin) + 1;
    }

    private boolean estDansPeriodeRouge(LocalDate date) {
        MonthDay md = MonthDay.from(date);
        // Nov 1 - Dec 31 OU Jan 1 - Mar 31
        return (md.compareTo(TempoConstants.DEBUT_PERIODE_ROUGE) >= 0 && date.getMonthValue() >= 11)
                || (md.compareTo(TempoConstants.FIN_PERIODE_ROUGE) <= 0 && date.getMonthValue() <= 3);
    }

    private boolean estWeekend(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        return dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
    }

    private void validerDateDansAnnee(LocalDate date) {
        if (date.isBefore(debut) || date.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La date %s n'appartient pas à l'année Tempo %s".formatted(date, periode));
        }
    }
}

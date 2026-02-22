package fr.tempo.prevision.shared;

import java.time.MonthDay;

/**
 * Constantes définissant les règles du système Tempo EDF.
 *
 * <p>Basé sur la délibération de la CRE du 30 octobre 2014 et
 * la fiche explicative RTE indice 2 du 07/01/2025.</p>
 */
public final class TempoConstants {

    private TempoConstants() {
        // Classe utilitaire non instanciable
    }

    /** Nombre total de jours rouges par année Tempo */
    public static final int JOURS_ROUGES_PAR_AN = 22;

    /** Nombre total de jours blancs par année Tempo */
    public static final int JOURS_BLANCS_PAR_AN = 43;

    /** Nombre maximum de jours rouges consécutifs */
    public static final int MAX_ROUGES_CONSECUTIFS = 5;

    /** Début de la période rouge (1er novembre) */
    public static final MonthDay DEBUT_PERIODE_ROUGE = MonthDay.of(11, 1);

    /** Fin de la période rouge (31 mars) */
    public static final MonthDay FIN_PERIODE_ROUGE = MonthDay.of(3, 31);

    /** Mois de début d'une année Tempo (septembre) */
    public static final int MOIS_DEBUT_ANNEE_TEMPO = 9;

    /** Jour de début d'une année Tempo (1er septembre) */
    public static final int JOUR_DEBUT_ANNEE_TEMPO = 1;

    /** Heure de début d'une journée Tempo (06h00) */
    public static final int HEURE_DEBUT_JOURNEE_TEMPO = 6;

    /** Heure de fin d'une journée Tempo (06h00 le lendemain, soit 30h ou 5h+1) */
    public static final int HEURE_FIN_JOURNEE_TEMPO = 6;
}

package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du record TempoPrediction.
 */
class TempoPredictionTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);
    private static final LocalDateTime HORODATAGE = LocalDateTime.of(2026, 1, 14, 8, 0);

    @Test
    @DisplayName("correspondAuResultatOfficiel() retourne true si les couleurs correspondent")
    void correspondAuResultatOfficielVrai() {
        TempoPrediction prediction = new TempoPrediction(
                DATE, TempoColor.ROUGE, TempoColor.ROUGE, 0.85,
                null, null, null, null, HORODATAGE);

        assertTrue(prediction.correspondAuResultatOfficiel());
    }

    @Test
    @DisplayName("correspondAuResultatOfficiel() retourne false si divergence")
    void correspondAuResultatOfficielFaux() {
        TempoPrediction prediction = new TempoPrediction(
                DATE, TempoColor.ROUGE, TempoColor.BLANC, 0.85,
                null, null, null, null, HORODATAGE);

        assertFalse(prediction.correspondAuResultatOfficiel());
    }

    @Test
    @DisplayName("correspondAuResultatOfficiel() retourne false si officielle absente")
    void correspondAuResultatOfficielFauxSiAbsent() {
        TempoPrediction prediction = new TempoPrediction(
                DATE, TempoColor.ROUGE, null, 0.85,
                null, null, null, null, HORODATAGE);

        assertFalse(prediction.correspondAuResultatOfficiel());
    }

    @Test
    @DisplayName("couleurOfficielleDisponible() détecte la présence/absence")
    void couleurOfficielleDisponible() {
        TempoPrediction avecOfficielle = new TempoPrediction(
                DATE, TempoColor.BLEU, TempoColor.BLEU, 0.75,
                null, null, null, null, HORODATAGE);
        TempoPrediction sansOfficielle = new TempoPrediction(
                DATE, TempoColor.BLEU, null, 0.75,
                null, null, null, null, HORODATAGE);

        assertTrue(avecOfficielle.couleurOfficielleDisponible());
        assertFalse(sansOfficielle.couleurOfficielleDisponible());
    }

    @Test
    @DisplayName("Constructeur rejette date nulle")
    void constructeurRejetteDateNulle() {
        assertThrows(NullPointerException.class,
                () -> new TempoPrediction(null, TempoColor.BLEU, null, 0.7,
                        null, null, null, null, HORODATAGE));
    }

    @Test
    @DisplayName("Constructeur rejette couleur prédite nulle")
    void constructeurRejetteCouleurPrediteNulle() {
        assertThrows(NullPointerException.class,
                () -> new TempoPrediction(DATE, null, null, 0.7,
                        null, null, null, null, HORODATAGE));
    }

    @Test
    @DisplayName("Constructeur rejette horodatage nul")
    void constructeurRejetteHorodatageNul() {
        assertThrows(NullPointerException.class,
                () -> new TempoPrediction(DATE, TempoColor.BLEU, null, 0.7,
                        null, null, null, null, null));
    }
}

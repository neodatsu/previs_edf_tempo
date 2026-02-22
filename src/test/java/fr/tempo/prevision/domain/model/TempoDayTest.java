package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du record TempoDay.
 */
class TempoDayTest {

    @Test
    @DisplayName("estRouge() retourne true pour un jour rouge")
    void estRougePourJourRouge() {
        TempoDay jour = new TempoDay(LocalDate.of(2026, 1, 5), TempoColor.ROUGE, "2025-2026");

        assertTrue(jour.estRouge());
        assertFalse(jour.estBlanc());
        assertFalse(jour.estBleu());
    }

    @Test
    @DisplayName("estBlanc() retourne true pour un jour blanc")
    void estBlancPourJourBlanc() {
        TempoDay jour = new TempoDay(LocalDate.of(2026, 1, 10), TempoColor.BLANC, "2025-2026");

        assertFalse(jour.estRouge());
        assertTrue(jour.estBlanc());
        assertFalse(jour.estBleu());
    }

    @Test
    @DisplayName("estBleu() retourne true pour un jour bleu")
    void estBleuPourJourBleu() {
        TempoDay jour = new TempoDay(LocalDate.of(2026, 6, 15), TempoColor.BLEU, "2025-2026");

        assertFalse(jour.estRouge());
        assertFalse(jour.estBlanc());
        assertTrue(jour.estBleu());
    }

    @Test
    @DisplayName("Constructeur rejette les valeurs nulles")
    void constructeurRejetteValeursNulles() {
        assertThrows(NullPointerException.class,
                () -> new TempoDay(null, TempoColor.BLEU, "2025-2026"));
        assertThrows(NullPointerException.class,
                () -> new TempoDay(LocalDate.of(2026, 1, 1), null, "2025-2026"));
        assertThrows(NullPointerException.class,
                () -> new TempoDay(LocalDate.of(2026, 1, 1), TempoColor.BLEU, null));
    }
}

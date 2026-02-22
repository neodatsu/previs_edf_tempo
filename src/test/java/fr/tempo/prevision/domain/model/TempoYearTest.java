package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires de l'agrégat TempoYear.
 */
class TempoYearTest {

    @Test
    @DisplayName("Une date en janvier appartient à l'année Tempo précédente")
    void dateEnJanvierAppartientAAnneePrecedente() {
        TempoYear annee = new TempoYear(LocalDate.of(2026, 1, 15));

        assertEquals("2025-2026", annee.periode());
        assertEquals(LocalDate.of(2025, 9, 1), annee.debut());
        assertEquals(LocalDate.of(2026, 8, 31), annee.fin());
    }

    @Test
    @DisplayName("Une date en septembre appartient à la nouvelle année Tempo")
    void dateEnSeptembreAppartientNouvelleAnnee() {
        TempoYear annee = new TempoYear(LocalDate.of(2025, 9, 1));

        assertEquals("2025-2026", annee.periode());
    }

    @Test
    @DisplayName("Le jour Tempo 1 est le 1er septembre")
    void jourTempo1EstPremierSeptembre() {
        TempoYear annee = new TempoYear(LocalDate.of(2025, 9, 1));

        assertEquals(1, annee.jourTempo(LocalDate.of(2025, 9, 1)));
    }

    @Test
    @DisplayName("Le 1er janvier est le jour Tempo 123")
    void premierJanvierEstJour123() {
        TempoYear annee = new TempoYear(LocalDate.of(2026, 1, 1));

        // Du 1er sept au 1er jan = 122 jours, donc jour 123
        assertEquals(123, annee.jourTempo(LocalDate.of(2026, 1, 1)));
    }

    @Test
    @DisplayName("Eligibilité rouge respecte la période novembre-mars")
    void eligibiliteRougeRespectePerioide() {
        TempoYear annee = new TempoYear(LocalDate.of(2026, 1, 15));

        // Lundi 19 janvier 2026 - dans la période, en semaine
        assertTrue(annee.estEligibleRouge(LocalDate.of(2026, 1, 19)));

        // Lundi 4 mai 2026 - hors période
        assertFalse(annee.estEligibleRouge(LocalDate.of(2026, 5, 4)));

        // Samedi 17 janvier 2026 - weekend
        assertFalse(annee.estEligibleRouge(LocalDate.of(2026, 1, 17)));
    }

    @Test
    @DisplayName("Eligibilité blanc exclut le dimanche")
    void eligibiliteBlancExclutDimanche() {
        TempoYear annee = new TempoYear(LocalDate.of(2026, 1, 15));

        // Dimanche
        assertFalse(annee.estEligibleBlanc(LocalDate.of(2026, 1, 18)));
        // Samedi
        assertTrue(annee.estEligibleBlanc(LocalDate.of(2026, 1, 17)));
        // Lundi
        assertTrue(annee.estEligibleBlanc(LocalDate.of(2026, 1, 19)));
    }

    @Test
    @DisplayName("Date hors de l'année Tempo lève une exception")
    void dateHorsAnneeLanceException() {
        TempoYear annee = new TempoYear(LocalDate.of(2026, 1, 15));

        assertThrows(IllegalArgumentException.class,
                () -> annee.jourTempo(LocalDate.of(2024, 1, 1)));
    }
}

package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.TempoColor;
import fr.tempo.prevision.domain.model.TempoDay;
import fr.tempo.prevision.domain.model.TempoYear;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du vérificateur de contraintes de placement.
 */
class PlacementConstraintCheckerTest {

    private PlacementConstraintChecker checker;
    private TempoYear anneeTempo;
    private DayStock stockComplet;

    @BeforeEach
    void setUp() {
        checker = new PlacementConstraintChecker();
        anneeTempo = new TempoYear(LocalDate.of(2026, 1, 15));
        stockComplet = DayStock.initial();
    }

    @Test
    @DisplayName("Un jour en semaine dans la période rouge est éligible rouge")
    void jourSemaineEnPeriodeRougeEstEligible() {
        LocalDate lundi = LocalDate.of(2026, 1, 19); // Lundi

        assertTrue(checker.peutEtreRouge(lundi, anneeTempo, stockComplet, List.of()));
    }

    @Test
    @DisplayName("Un samedi n'est pas éligible rouge")
    void samediNonEligibleRouge() {
        LocalDate samedi = LocalDate.of(2026, 1, 17); // Samedi

        assertFalse(checker.peutEtreRouge(samedi, anneeTempo, stockComplet, List.of()));
    }

    @Test
    @DisplayName("Un dimanche n'est pas éligible rouge ni blanc")
    void dimancheNonEligible() {
        LocalDate dimanche = LocalDate.of(2026, 1, 18); // Dimanche

        assertFalse(checker.peutEtreRouge(dimanche, anneeTempo, stockComplet, List.of()));
        assertFalse(checker.peutEtreBlanc(dimanche, anneeTempo, stockComplet));
    }

    @Test
    @DisplayName("Un jour hors période rouge (mai) n'est pas éligible rouge")
    void horsPeriodeRougeNonEligible() {
        LocalDate mai = LocalDate.of(2026, 5, 4); // Lundi de mai

        assertFalse(checker.peutEtreRouge(mai, anneeTempo, stockComplet, List.of()));
    }

    @Test
    @DisplayName("Un jour hors période rouge peut être blanc")
    void horsPeriodeRougePeutEtreBlanc() {
        LocalDate mai = LocalDate.of(2026, 5, 4); // Lundi de mai

        assertTrue(checker.peutEtreBlanc(mai, anneeTempo, stockComplet));
    }

    @Test
    @DisplayName("5 jours rouges consécutifs empêchent un 6ème")
    void cinqConsecutifsEmpechentSixieme() {
        LocalDate lundi = LocalDate.of(2026, 1, 12);
        List<TempoDay> historique = new ArrayList<>();

        // 5 jours rouges consécutifs avant le lundi
        for (int i = 5; i >= 1; i--) {
            historique.add(new TempoDay(lundi.minusDays(i), TempoColor.ROUGE, "2025-2026"));
        }

        assertFalse(checker.peutEtreRouge(lundi, anneeTempo, stockComplet, historique));
    }

    @Test
    @DisplayName("4 jours rouges consécutifs permettent un 5ème")
    void quatreConsecutifsPermetCinquieme() {
        LocalDate vendredi = LocalDate.of(2026, 1, 16);
        List<TempoDay> historique = new ArrayList<>();

        // 4 jours rouges consécutifs avant le vendredi
        for (int i = 4; i >= 1; i--) {
            historique.add(new TempoDay(vendredi.minusDays(i), TempoColor.ROUGE, "2025-2026"));
        }

        assertTrue(checker.peutEtreRouge(vendredi, anneeTempo, stockComplet, historique));
    }

    @Test
    @DisplayName("Stock rouge épuisé empêche le placement")
    void stockEpuiseEmpechePlacement() {
        DayStock stockVide = new DayStock(0, 10);
        LocalDate lundi = LocalDate.of(2026, 1, 19);

        assertFalse(checker.peutEtreRouge(lundi, anneeTempo, stockVide, List.of()));
    }

    @Test
    @DisplayName("Stock blanc épuisé empêche le placement blanc")
    void stockBlancEpuiseEmpechePlacement() {
        DayStock stockVide = new DayStock(10, 0);
        LocalDate lundi = LocalDate.of(2026, 1, 19);

        assertFalse(checker.peutEtreBlanc(lundi, anneeTempo, stockVide));
    }
}

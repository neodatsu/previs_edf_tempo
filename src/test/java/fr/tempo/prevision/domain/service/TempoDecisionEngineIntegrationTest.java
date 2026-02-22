package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test d'intégration du moteur de décision avec les 9 jours rouges réels 2025-2026.
 *
 * <p>Valide que l'algorithme prédit correctement ROUGE pour chacun des 9 jours
 * rouges placés par EDF/RTE entre septembre 2025 et février 2026.</p>
 *
 * <p>Les données Cnette proviennent de l'API ODRE eco2mix (valeurs réelles).</p>
 */
class TempoDecisionEngineIntegrationTest {

    private TempoDecisionEngine engine;

    @BeforeEach
    void setUp() {
        NormalizationService normalizationService = new NormalizationService(46050, 2160);
        ThresholdCalculator thresholdCalculator = new ThresholdCalculator(
                3.15, -0.010, -0.031, 4.00, -0.015, -0.026);
        PlacementConstraintChecker constraintChecker = new PlacementConstraintChecker();

        engine = new TempoDecisionEngine(normalizationService, thresholdCalculator, constraintChecker);
    }

    /**
     * Fournit les 9 jours rouges de la saison 2025-2026 avec leurs données réelles.
     *
     * <p>Format : date, consommation(MW), éolien(MW), solaire(MW), stockRouge, stockBlanc</p>
     */
    static Stream<Arguments> joursRougesReels() {
        return Stream.of(
                // 29/12/2025 - Lundi, jour Tempo 120, stock R=22 B=33
                Arguments.of(LocalDate.of(2025, 12, 29), 67761, 4475, 2130, 22, 33),
                // 31/12/2025 - Mercredi, jour Tempo 122, stock R=21 B=32
                Arguments.of(LocalDate.of(2025, 12, 31), 69173, 4615, 2308, 21, 32),
                // 05/01/2026 - Lundi, jour Tempo 127, stock R=20 B=30
                Arguments.of(LocalDate.of(2026, 1, 5), 80192, 3454, 2076, 20, 30),
                // 06/01/2026 - Mardi, jour Tempo 128, stock R=19 B=30
                Arguments.of(LocalDate.of(2026, 1, 6), 82171, 3859, 1742, 19, 30),
                // 07/01/2026 - Mercredi, jour Tempo 129, stock R=18 B=30
                Arguments.of(LocalDate.of(2026, 1, 7), 80810, 9896, 1372, 18, 30),
                // 26/01/2026 - Lundi, jour Tempo 148, stock R=17 B=22
                Arguments.of(LocalDate.of(2026, 1, 26), 65899, 4295, 1848, 17, 22),
                // 28/01/2026 - Mercredi, jour Tempo 150, stock R=16 B=21
                Arguments.of(LocalDate.of(2026, 1, 28), 66296, 2750, 1845, 16, 21),
                // 29/01/2026 - Jeudi, jour Tempo 151, stock R=15 B=21
                Arguments.of(LocalDate.of(2026, 1, 29), 67636, 3904, 1830, 15, 21),
                // 17/02/2026 - Mardi, jour Tempo 170, stock R=14 B=12
                Arguments.of(LocalDate.of(2026, 2, 17), 62953, 8796, 2305, 14, 12)
        );
    }

    @ParameterizedTest(name = "{0} → doit être ROUGE")
    @MethodSource("joursRougesReels")
    @DisplayName("L'algorithme prédit ROUGE pour les 9 jours rouges réels de la saison 2025-2026")
    void algorithmePreditRouge(LocalDate date, int consommation, int eolien, int solaire,
                                int stockRouge, int stockBlanc) {
        TempoYear annee = new TempoYear(date);
        DayStock stock = new DayStock(stockRouge, stockBlanc);
        NetConsumption conso = NetConsumption.calculer(date, consommation, eolien, solaire, false);

        TempoDecisionEngine.DecisionResult result = engine.decider(
                date, conso, stock, annee, List.of());

        assertEquals(TempoColor.ROUGE, result.couleur(),
                "Le jour %s devrait être ROUGE (Cstd=%.2f, seuilBR=%.2f, seuilR=%.2f)".formatted(
                        date,
                        result.consommationNormalisee().valeur(),
                        result.seuils().seuilBlancRouge(),
                        result.seuils().seuilRouge()));
    }
}

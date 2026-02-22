package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du moteur de décision Tempo.
 */
class TempoDecisionEngineTest {

    private TempoDecisionEngine engine;

    @BeforeEach
    void setUp() {
        NormalizationService normalizationService = new NormalizationService(46050, 2160);
        ThresholdCalculator thresholdCalculator = new ThresholdCalculator(
                3.15, -0.010, -0.031, 4.00, -0.015, -0.026);
        PlacementConstraintChecker constraintChecker = new PlacementConstraintChecker();

        engine = new TempoDecisionEngine(normalizationService, thresholdCalculator, constraintChecker);
    }

    @Test
    @DisplayName("Consommation très élevée en semaine d'hiver → ROUGE")
    void consommationTresEleveeEnHiverDonneRouge() {
        LocalDate lundi = LocalDate.of(2026, 1, 19); // Lundi en hiver
        TempoYear annee = new TempoYear(lundi);
        DayStock stock = new DayStock(10, 20);

        // 55000 MW → Cstd = (55000-46050)/2160 ≈ 4.14 → très au-dessus des seuils
        NetConsumption conso = NetConsumption.calculer(lundi, 55000, 0, 0, false);

        TempoDecisionEngine.DecisionResult result = engine.decider(
                lundi, conso, stock, annee, List.of());

        assertEquals(TempoColor.ROUGE, result.couleur());
    }

    @Test
    @DisplayName("Consommation faible → BLEU")
    void consommationFaibleDonneBleu() {
        LocalDate lundi = LocalDate.of(2026, 1, 19);
        TempoYear annee = new TempoYear(lundi);
        DayStock stock = new DayStock(10, 20);

        // 35000 MW → Cstd = (35000-46050)/2160 ≈ -5.12 → bien sous les seuils
        NetConsumption conso = NetConsumption.calculer(lundi, 35000, 0, 0, false);

        TempoDecisionEngine.DecisionResult result = engine.decider(
                lundi, conso, stock, annee, List.of());

        assertEquals(TempoColor.BLEU, result.couleur());
    }

    @Test
    @DisplayName("Consommation au-dessus du seuil BR mais sous rouge → BLANC")
    void consommationMoyenneDonneBlanc() {
        LocalDate lundi = LocalDate.of(2026, 1, 19);
        TempoYear annee = new TempoYear(lundi);
        DayStock stock = new DayStock(10, 20);

        // Calcul du seuil BR : 4.00 + (-0.015)*141 + (-0.026)*30 = 4.00 - 2.115 - 0.78 = 1.105
        // Calcul du seuil R  : 3.15 + (-0.01)*141 + (-0.031)*10 = 3.15 - 1.41 - 0.31 = 1.43
        // On veut Cstd entre BR et R : par ex 1.3 → conso = 1.3 * 2160 + 46050 = 48858
        NetConsumption conso = NetConsumption.calculer(lundi, 48858, 0, 0, false);

        TempoDecisionEngine.DecisionResult result = engine.decider(
                lundi, conso, stock, annee, List.of());

        assertEquals(TempoColor.BLANC, result.couleur());
    }

    @Test
    @DisplayName("Consommation élevée un dimanche → BLEU (contrainte dimanche)")
    void consommationEleveeDimancheDonneBleu() {
        LocalDate dimanche = LocalDate.of(2026, 1, 18);
        TempoYear annee = new TempoYear(dimanche);
        DayStock stock = new DayStock(10, 20);

        // Très haute consommation mais dimanche : ni rouge ni blanc possible
        NetConsumption conso = NetConsumption.calculer(dimanche, 60000, 0, 0, false);

        TempoDecisionEngine.DecisionResult result = engine.decider(
                dimanche, conso, stock, annee, List.of());

        assertEquals(TempoColor.BLEU, result.couleur());
    }
}

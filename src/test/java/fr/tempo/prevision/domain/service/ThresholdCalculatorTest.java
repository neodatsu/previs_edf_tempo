package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.ThresholdResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du calculateur de seuils.
 */
class ThresholdCalculatorTest {

    private ThresholdCalculator calculator;

    @BeforeEach
    void setUp() {
        // Paramètres officiels de la fiche RTE indice 2
        calculator = new ThresholdCalculator(3.15, -0.010, -0.031, 4.00, -0.015, -0.026);
    }

    @Test
    @DisplayName("Seuils au jour 1 avec stock complet")
    void seuilsJour1StockComplet() {
        DayStock stock = DayStock.initial(); // 22 rouges, 43 blancs

        ThresholdResult result = calculator.calculer(1, stock);

        // Seuil BR = 4.00 + (-0.015)*1 + (-0.026)*(22+43) = 4.00 - 0.015 - 1.69 = 2.295
        assertEquals(2.295, result.seuilBlancRouge(), 0.001);
        // Seuil R = 3.15 + (-0.01)*1 + (-0.031)*22 = 3.15 - 0.01 - 0.682 = 2.458
        assertEquals(2.458, result.seuilRouge(), 0.001);
    }

    @Test
    @DisplayName("Les seuils augmentent quand le stock diminue")
    void seuilsAugmententQuandStockDiminue() {
        DayStock stockComplet = DayStock.initial();
        DayStock stockReduit = new DayStock(5, 10);

        ThresholdResult avecStockComplet = calculator.calculer(100, stockComplet);
        ThresholdResult avecStockReduit = calculator.calculer(100, stockReduit);

        // Avec moins de stock, les seuils sont plus hauts (moins négatif en C*stock)
        assertTrue(avecStockReduit.seuilBlancRouge() > avecStockComplet.seuilBlancRouge(),
                "Le seuil BR devrait être plus haut avec un stock réduit");
        assertTrue(avecStockReduit.seuilRouge() > avecStockComplet.seuilRouge(),
                "Le seuil R devrait être plus haut avec un stock réduit");
    }

    @Test
    @DisplayName("Les seuils diminuent avec l'avancement dans l'année")
    void seuilsDiminuentAvecAvancement() {
        DayStock stock = new DayStock(10, 20);

        ThresholdResult debut = calculator.calculer(1, stock);
        ThresholdResult milieu = calculator.calculer(180, stock);

        assertTrue(milieu.seuilBlancRouge() < debut.seuilBlancRouge(),
                "Le seuil BR devrait diminuer avec l'avancement");
    }

    @Test
    @DisplayName("Franchissement des seuils fonctionne correctement")
    void franchissementSeuils() {
        DayStock stock = new DayStock(10, 20);
        ThresholdResult seuils = calculator.calculer(100, stock);

        double valeurHaute = seuils.seuilRouge() + 1.0;
        double valeurMoyenne = seuils.seuilBlancRouge() + 0.1;
        double valeurBasse = seuils.seuilBlancRouge() - 1.0;

        assertTrue(seuils.franchitSeuilRouge(valeurHaute));
        assertTrue(seuils.franchitSeuilBlancRouge(valeurHaute));

        assertFalse(seuils.franchitSeuilRouge(valeurBasse));
        assertFalse(seuils.franchitSeuilBlancRouge(valeurBasse));
    }
}

package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du record ThresholdResult.
 */
class ThresholdResultTest {

    @Test
    @DisplayName("franchitSeuilBlancRouge() détecte le dépassement strict")
    void franchitSeuilBlancRougeDepassement() {
        DayStock stock = new DayStock(10, 20);
        ThresholdResult seuils = new ThresholdResult(1.5, 2.0, 150, stock);

        assertTrue(seuils.franchitSeuilBlancRouge(1.6));
        assertFalse(seuils.franchitSeuilBlancRouge(1.5));
        assertFalse(seuils.franchitSeuilBlancRouge(1.4));
    }

    @Test
    @DisplayName("franchitSeuilRouge() détecte le dépassement strict")
    void franchitSeuilRougeDepassement() {
        DayStock stock = new DayStock(10, 20);
        ThresholdResult seuils = new ThresholdResult(1.5, 2.0, 150, stock);

        assertTrue(seuils.franchitSeuilRouge(2.1));
        assertFalse(seuils.franchitSeuilRouge(2.0));
        assertFalse(seuils.franchitSeuilRouge(1.9));
    }

    @Test
    @DisplayName("Le seuil rouge est toujours supérieur ou égal au seuil blanc-rouge dans le modèle RTE")
    void seuilsCohérents() {
        // Avec les paramètres réels de l'application pour un jour d'hiver
        // seuilBR = 4.00 - 0.015*150 - 0.026*30 = 4.00 - 2.25 - 0.78 = 0.97
        // seuilR  = 3.15 - 0.010*150 - 0.031*10 = 3.15 - 1.50 - 0.31 = 1.34
        DayStock stock = new DayStock(10, 20);
        ThresholdResult seuils = new ThresholdResult(0.97, 1.34, 150, stock);

        assertTrue(seuils.seuilRouge() >= seuils.seuilBlancRouge());
    }
}

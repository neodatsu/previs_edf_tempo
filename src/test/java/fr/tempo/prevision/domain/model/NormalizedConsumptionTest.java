package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du record NormalizedConsumption.
 */
class NormalizedConsumptionTest {

    @Test
    @DisplayName("Construction avec méthode SIMPLIFIEE")
    void constructionSimplifiee() {
        NormalizedConsumption cstd = new NormalizedConsumption(2.5, NormalizedConsumption.Methode.SIMPLIFIEE);

        assertEquals(2.5, cstd.valeur(), 0.001);
        assertEquals(NormalizedConsumption.Methode.SIMPLIFIEE, cstd.methode());
    }

    @Test
    @DisplayName("Construction avec méthode COMPLETE")
    void constructionComplete() {
        NormalizedConsumption cstd = new NormalizedConsumption(-1.2, NormalizedConsumption.Methode.COMPLETE);

        assertEquals(-1.2, cstd.valeur(), 0.001);
        assertEquals(NormalizedConsumption.Methode.COMPLETE, cstd.methode());
    }

    @Test
    @DisplayName("L'enum Methode contient les deux valeurs")
    void enumMethodeContientDeuxValeurs() {
        NormalizedConsumption.Methode[] valeurs = NormalizedConsumption.Methode.values();

        assertEquals(2, valeurs.length);
        assertNotNull(NormalizedConsumption.Methode.valueOf("SIMPLIFIEE"));
        assertNotNull(NormalizedConsumption.Methode.valueOf("COMPLETE"));
    }
}

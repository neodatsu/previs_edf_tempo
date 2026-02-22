package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du record NetConsumption.
 */
class NetConsumptionTest {

    @Test
    @DisplayName("calculer() retourne la consommation nette correcte")
    void calculerRetourneConsommationNetteCorrecte() {
        LocalDate date = LocalDate.of(2026, 1, 15);
        NetConsumption conso = NetConsumption.calculer(date, 60000, 5000, 2000, false);

        assertEquals(53000, conso.valeurMW(), 0.01);
        assertEquals(60000, conso.consommationMW());
        assertEquals(5000, conso.eolienMW());
        assertEquals(2000, conso.solaireMW());
        assertFalse(conso.estPrevision());
    }

    @Test
    @DisplayName("calculer() avec flag prévision")
    void calculerAvecFlagPrevision() {
        LocalDate date = LocalDate.of(2026, 1, 15);
        NetConsumption conso = NetConsumption.calculer(date, 50000, 3000, 1000, true);

        assertEquals(46000, conso.valeurMW(), 0.01);
        assertTrue(conso.estPrevision());
    }

    @Test
    @DisplayName("Date nulle lance une exception")
    void dateNulleLanceException() {
        assertThrows(NullPointerException.class,
                () -> NetConsumption.calculer(null, 50000, 3000, 1000, false));
    }

    @Test
    @DisplayName("calculer() avec production supérieure à la consommation donne un négatif")
    void calculerAvecProductionSuperieureDonneNegatif() {
        LocalDate date = LocalDate.of(2026, 6, 15);
        NetConsumption conso = NetConsumption.calculer(date, 30000, 20000, 15000, false);

        assertTrue(conso.valeurMW() < 0);
        assertEquals(-5000, conso.valeurMW(), 0.01);
    }
}

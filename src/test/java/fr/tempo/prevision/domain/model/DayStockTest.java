package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du record DayStock.
 */
class DayStockTest {

    @Test
    @DisplayName("initial() crée un stock complet (22 rouges, 43 blancs)")
    void initialCreeStockComplet() {
        DayStock stock = DayStock.initial();

        assertEquals(22, stock.restantsRouge());
        assertEquals(43, stock.restantsBlanc());
    }

    @Test
    @DisplayName("totalBlancRouge() retourne la somme des deux stocks")
    void totalBlancRougeRetourneSomme() {
        DayStock stock = new DayStock(10, 20);

        assertEquals(30, stock.totalBlancRouge());
    }

    @Test
    @DisplayName("apresJourRouge() décrémente le stock de rouges")
    void apresJourRougeDecremente() {
        DayStock stock = new DayStock(5, 10);
        DayStock apres = stock.apresJourRouge();

        assertEquals(4, apres.restantsRouge());
        assertEquals(10, apres.restantsBlanc());
    }

    @Test
    @DisplayName("apresJourBlanc() décrémente le stock de blancs")
    void apresJourBlancDecremente() {
        DayStock stock = new DayStock(5, 10);
        DayStock apres = stock.apresJourBlanc();

        assertEquals(5, apres.restantsRouge());
        assertEquals(9, apres.restantsBlanc());
    }

    @Test
    @DisplayName("apresJourRouge() lance exception si stock épuisé")
    void apresJourRougeLanceExceptionSiEpuise() {
        DayStock stock = new DayStock(0, 10);

        assertThrows(IllegalStateException.class, stock::apresJourRouge);
    }

    @Test
    @DisplayName("apresJourBlanc() lance exception si stock épuisé")
    void apresJourBlancLanceExceptionSiEpuise() {
        DayStock stock = new DayStock(5, 0);

        assertThrows(IllegalStateException.class, stock::apresJourBlanc);
    }

    @Test
    @DisplayName("Constructeur rejette un stock négatif de rouges")
    void constructeurRejetteStockRougeNegatif() {
        assertThrows(IllegalArgumentException.class, () -> new DayStock(-1, 10));
    }

    @Test
    @DisplayName("Constructeur rejette un stock négatif de blancs")
    void constructeurRejetteStockBlancNegatif() {
        assertThrows(IllegalArgumentException.class, () -> new DayStock(10, -1));
    }

    @Test
    @DisplayName("aDesRougesDisponibles() retourne true si stock > 0")
    void aDesRougesDisponiblesVrai() {
        assertTrue(new DayStock(1, 0).aDesRougesDisponibles());
        assertFalse(new DayStock(0, 10).aDesRougesDisponibles());
    }

    @Test
    @DisplayName("aDesBlancsDisponibles() retourne true si stock > 0")
    void aDesBlancsDisponiblesVrai() {
        assertTrue(new DayStock(0, 1).aDesBlancsDisponibles());
        assertFalse(new DayStock(10, 0).aDesBlancsDisponibles());
    }
}

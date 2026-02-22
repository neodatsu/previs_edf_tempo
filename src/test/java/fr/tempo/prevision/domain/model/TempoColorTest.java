package fr.tempo.prevision.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires de l'enum TempoColor.
 */
class TempoColorTest {

    @Test
    @DisplayName("fromCode() convertit les codes valides")
    void fromCodeConvertitCodesValides() {
        assertEquals(TempoColor.BLEU, TempoColor.fromCode(1));
        assertEquals(TempoColor.BLANC, TempoColor.fromCode(2));
        assertEquals(TempoColor.ROUGE, TempoColor.fromCode(3));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 4, 100})
    @DisplayName("fromCode() lance exception pour code invalide")
    void fromCodeLanceExceptionPourCodeInvalide(int code) {
        assertThrows(IllegalArgumentException.class, () -> TempoColor.fromCode(code));
    }

    @Test
    @DisplayName("fromLibelle() convertit les libellés valides (insensible à la casse)")
    void fromLibelleConvertitLibellesValides() {
        assertEquals(TempoColor.BLEU, TempoColor.fromLibelle("Bleu"));
        assertEquals(TempoColor.BLANC, TempoColor.fromLibelle("BLANC"));
        assertEquals(TempoColor.ROUGE, TempoColor.fromLibelle("rouge"));
    }

    @Test
    @DisplayName("fromLibelle() lance exception pour libellé invalide")
    void fromLibelleLanceExceptionPourLibelleInvalide() {
        assertThrows(IllegalArgumentException.class, () -> TempoColor.fromLibelle("Vert"));
    }

    @Test
    @DisplayName("Les codes et libellés sont cohérents")
    void codesEtLibellesCoherents() {
        assertEquals(1, TempoColor.BLEU.code());
        assertEquals("Bleu", TempoColor.BLEU.libelle());
        assertEquals(2, TempoColor.BLANC.code());
        assertEquals("Blanc", TempoColor.BLANC.libelle());
        assertEquals(3, TempoColor.ROUGE.code());
        assertEquals("Rouge", TempoColor.ROUGE.libelle());
    }
}

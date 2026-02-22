package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.NetConsumption;
import fr.tempo.prevision.domain.model.NormalizedConsumption;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du service de normalisation.
 */
class NormalizationServiceTest {

    private NormalizationService service;

    @BeforeEach
    void setUp() {
        // Paramètres de la fiche RTE (version simplifiée)
        service = new NormalizationService(46050, 2160);
    }

    @Test
    @DisplayName("La consommation moyenne donne une valeur normalisée de 0")
    void consommationMoyenneDonneZero() {
        NetConsumption conso = NetConsumption.calculer(
                LocalDate.of(2026, 1, 15), 46050, 0, 0, false);

        NormalizedConsumption result = service.normaliser(conso);

        assertEquals(0.0, result.valeur(), 0.0001);
        assertEquals(NormalizedConsumption.Methode.SIMPLIFIEE, result.methode());
    }

    @Test
    @DisplayName("Une consommation élevée donne une valeur normalisée positive")
    void consommationEleveeDonnePositif() {
        // 50000 MW → (50000 - 46050) / 2160 ≈ 1.8287
        NetConsumption conso = NetConsumption.calculer(
                LocalDate.of(2026, 1, 15), 50000, 0, 0, false);

        NormalizedConsumption result = service.normaliser(conso);

        assertTrue(result.valeur() > 0);
        assertEquals(1.8287, result.valeur(), 0.001);
    }

    @Test
    @DisplayName("Une consommation faible donne une valeur normalisée négative")
    void consommationFaibleDonneNegatif() {
        // 40000 MW → (40000 - 46050) / 2160 ≈ -2.8009
        NetConsumption conso = NetConsumption.calculer(
                LocalDate.of(2026, 7, 15), 40000, 0, 0, false);

        NormalizedConsumption result = service.normaliser(conso);

        assertTrue(result.valeur() < 0);
        assertEquals(-2.8009, result.valeur(), 0.001);
    }

    @Test
    @DisplayName("La production renouvelable réduit la consommation nette")
    void productionRenouvelableReduitConsoNette() {
        // 50000 MW conso - 5000 MW éolien - 2000 MW solaire = 43000 MW net
        NetConsumption conso = NetConsumption.calculer(
                LocalDate.of(2026, 3, 15), 50000, 5000, 2000, false);

        assertEquals(43000, conso.valeurMW(), 0.001);

        NormalizedConsumption result = service.normaliser(conso);
        // (43000 - 46050) / 2160 ≈ -1.4120
        assertEquals(-1.4120, result.valeur(), 0.001);
    }
}

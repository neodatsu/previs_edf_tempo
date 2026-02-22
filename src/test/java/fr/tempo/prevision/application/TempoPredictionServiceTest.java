package fr.tempo.prevision.application;

import fr.tempo.prevision.domain.model.*;
import fr.tempo.prevision.domain.port.out.ConsumptionDataPort;
import fr.tempo.prevision.domain.port.out.TempoCalendarPort;
import fr.tempo.prevision.domain.service.TempoDecisionEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du service applicatif TempoPredictionService.
 */
@ExtendWith(MockitoExtension.class)
class TempoPredictionServiceTest {

    @Mock
    private ConsumptionDataPort consumptionDataPort;

    @Mock
    private TempoCalendarPort tempoCalendarPort;

    @Mock
    private TempoDecisionEngine decisionEngine;

    private TempoPredictionService service;

    private static final DayStock STOCK = new DayStock(10, 20);
    private static final LocalDate DATE_DEMAIN = LocalDate.now().plusDays(1);

    @BeforeEach
    void setUp() {
        service = new TempoPredictionService(consumptionDataPort, tempoCalendarPort, decisionEngine);
    }

    @Test
    @DisplayName("predireDemain() délègue à predire() avec la date de demain")
    void predireDemainDelegueAPredire() {
        configurerMocksStandard(DATE_DEMAIN);

        TempoPrediction result = service.predireDemain();

        assertNotNull(result);
        assertEquals(DATE_DEMAIN, result.date());
    }

    @Test
    @DisplayName("predire() retourne une prédiction avec les données réelles")
    void predireRetournePredictionAvecDonneesReelles() {
        LocalDate date = LocalDate.of(2026, 1, 19);
        configurerMocksStandard(date);

        TempoPrediction result = service.predire(date);

        assertNotNull(result);
        assertEquals(TempoColor.ROUGE, result.couleurPredite());
        assertEquals(date, result.date());
    }

    @Test
    @DisplayName("predire() utilise le fallback J-1 si données indisponibles")
    void predireUtiliseFallbackJMoins1() {
        LocalDate date = LocalDate.of(2026, 1, 19);
        NetConsumption consoJMoins1 = NetConsumption.calculer(date.minusDays(1), 55000, 3000, 1000, false);

        when(tempoCalendarPort.calculerStockRestant(anyString())).thenReturn(STOCK);
        when(tempoCalendarPort.recupererCalendrierSaison(anyString())).thenReturn(List.of());
        when(consumptionDataPort.recupererConsommationNette(date)).thenReturn(Optional.empty());
        when(consumptionDataPort.recupererConsommationNette(date.minusDays(1))).thenReturn(Optional.of(consoJMoins1));
        configurerDecisionEngine(TempoColor.ROUGE);
        when(tempoCalendarPort.recupererCouleurOfficielle(date)).thenReturn(Optional.empty());

        TempoPrediction result = service.predire(date);

        assertNotNull(result);
        verify(consumptionDataPort).recupererConsommationNette(date.minusDays(1));
    }

    @Test
    @DisplayName("predire() utilise la consommation par défaut si tout échoue")
    void predireUtiliseConsommationParDefaut() {
        LocalDate date = LocalDate.of(2026, 1, 19);

        when(tempoCalendarPort.calculerStockRestant(anyString())).thenReturn(STOCK);
        when(tempoCalendarPort.recupererCalendrierSaison(anyString())).thenReturn(List.of());
        when(consumptionDataPort.recupererConsommationNette(any())).thenReturn(Optional.empty());
        configurerDecisionEngine(TempoColor.BLEU);
        when(tempoCalendarPort.recupererCouleurOfficielle(date)).thenReturn(Optional.empty());

        TempoPrediction result = service.predire(date);

        assertNotNull(result);
    }

    @Test
    @DisplayName("predire() ajoute un bonus de confiance pour données réelles")
    void predireAjouteBonusConfianceDonneesReelles() {
        LocalDate date = LocalDate.of(2026, 1, 19);
        NetConsumption consoReelle = NetConsumption.calculer(date, 55000, 3000, 1000, false);

        when(tempoCalendarPort.calculerStockRestant(anyString())).thenReturn(STOCK);
        when(tempoCalendarPort.recupererCalendrierSaison(anyString())).thenReturn(List.of());
        when(consumptionDataPort.recupererConsommationNette(date)).thenReturn(Optional.of(consoReelle));

        NormalizedConsumption cstd = new NormalizedConsumption(5.0, NormalizedConsumption.Methode.SIMPLIFIEE);
        ThresholdResult seuils = new ThresholdResult(1.0, 1.5, 141, STOCK);
        when(decisionEngine.decider(any(), any(), any(), any(), any()))
                .thenReturn(new TempoDecisionEngine.DecisionResult(TempoColor.ROUGE, cstd, seuils));
        when(tempoCalendarPort.recupererCouleurOfficielle(date)).thenReturn(Optional.empty());

        TempoPrediction result = service.predire(date);

        // Base 70% + 10% (données réelles) + 5% (marge large: |5.0-1.0| > 0.5) = 85%
        assertEquals(0.85, result.confiance(), 0.01);
    }

    @Test
    @DisplayName("predire() plafonne la confiance à 95%")
    void predirePlafonneConfianceA95() {
        LocalDate date = LocalDate.of(2026, 1, 19);
        NetConsumption consoReelle = NetConsumption.calculer(date, 65000, 0, 0, false);

        when(tempoCalendarPort.calculerStockRestant(anyString())).thenReturn(STOCK);
        when(tempoCalendarPort.recupererCalendrierSaison(anyString())).thenReturn(List.of());
        when(consumptionDataPort.recupererConsommationNette(date)).thenReturn(Optional.of(consoReelle));

        NormalizedConsumption cstd = new NormalizedConsumption(10.0, NormalizedConsumption.Methode.SIMPLIFIEE);
        ThresholdResult seuils = new ThresholdResult(1.0, 1.5, 141, STOCK);
        when(decisionEngine.decider(any(), any(), any(), any(), any()))
                .thenReturn(new TempoDecisionEngine.DecisionResult(TempoColor.ROUGE, cstd, seuils));
        when(tempoCalendarPort.recupererCouleurOfficielle(date)).thenReturn(Optional.empty());

        TempoPrediction result = service.predire(date);

        assertTrue(result.confiance() <= 0.95);
    }

    @Test
    @DisplayName("predire() récupère la couleur officielle si disponible")
    void predireRecupereCouleurOfficielle() {
        LocalDate date = LocalDate.of(2026, 1, 19);
        configurerMocksStandard(date);
        when(tempoCalendarPort.recupererCouleurOfficielle(date)).thenReturn(Optional.of(TempoColor.ROUGE));

        TempoPrediction result = service.predire(date);

        assertEquals(TempoColor.ROUGE, result.couleurOfficielle());
        assertTrue(result.couleurOfficielleDisponible());
    }

    @Test
    @DisplayName("recupererStockRestant() délègue au port calendrier")
    void recupererStockRestantDelegueAuPort() {
        when(tempoCalendarPort.calculerStockRestant(anyString())).thenReturn(STOCK);

        DayStock result = service.recupererStockRestant();

        assertEquals(10, result.restantsRouge());
        assertEquals(20, result.restantsBlanc());
    }

    private void configurerMocksStandard(LocalDate date) {
        NetConsumption conso = NetConsumption.calculer(date, 55000, 3000, 1000, false);
        when(tempoCalendarPort.calculerStockRestant(anyString())).thenReturn(STOCK);
        when(tempoCalendarPort.recupererCalendrierSaison(anyString())).thenReturn(List.of());
        when(consumptionDataPort.recupererConsommationNette(date)).thenReturn(Optional.of(conso));
        configurerDecisionEngine(TempoColor.ROUGE);
        when(tempoCalendarPort.recupererCouleurOfficielle(date)).thenReturn(Optional.empty());
    }

    private void configurerDecisionEngine(TempoColor couleur) {
        NormalizedConsumption cstd = new NormalizedConsumption(5.0, NormalizedConsumption.Methode.SIMPLIFIEE);
        ThresholdResult seuils = new ThresholdResult(1.0, 1.5, 141, STOCK);
        when(decisionEngine.decider(any(), any(), any(), any(), any()))
                .thenReturn(new TempoDecisionEngine.DecisionResult(couleur, cstd, seuils));
    }
}

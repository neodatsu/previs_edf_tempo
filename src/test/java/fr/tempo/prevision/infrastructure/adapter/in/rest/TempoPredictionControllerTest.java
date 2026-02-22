package fr.tempo.prevision.infrastructure.adapter.in.rest;

import fr.tempo.prevision.domain.model.*;
import fr.tempo.prevision.domain.port.in.PredictTempoColorUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests du contrôleur REST TempoPredictionController.
 */
@WebMvcTest(TempoPredictionController.class)
class TempoPredictionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PredictTempoColorUseCase predictUseCase;

    private TempoPrediction creerPrediction(LocalDate date, TempoColor couleur) {
        NetConsumption conso = NetConsumption.calculer(date, 55000, 3000, 1000, false);
        NormalizedConsumption cstd = new NormalizedConsumption(4.14, NormalizedConsumption.Methode.SIMPLIFIEE);
        DayStock stock = new DayStock(10, 20);
        ThresholdResult seuils = new ThresholdResult(1.0, 1.5, 141, stock);
        return new TempoPrediction(date, couleur, null, 0.85, conso, cstd, seuils, stock,
                LocalDateTime.of(2026, 1, 14, 8, 0));
    }

    @Test
    @DisplayName("GET /api/tempo/prediction/demain retourne 200 avec la prédiction")
    void predireDemainRetourne200() throws Exception {
        LocalDate demain = LocalDate.now().plusDays(1);
        when(predictUseCase.predireDemain()).thenReturn(creerPrediction(demain, TempoColor.BLEU));

        mockMvc.perform(get("/api/tempo/prediction/demain"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couleurPredite").value("Bleu"))
                .andExpect(jsonPath("$.date").value(demain.toString()));
    }

    @Test
    @DisplayName("GET /api/tempo/prediction/{date} retourne 200 pour une date valide")
    void predireDateRetourne200() throws Exception {
        LocalDate date = LocalDate.of(2026, 1, 19);
        when(predictUseCase.predire(any(LocalDate.class))).thenReturn(creerPrediction(date, TempoColor.ROUGE));

        mockMvc.perform(get("/api/tempo/prediction/2026-01-19"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couleurPredite").value("Rouge"))
                .andExpect(jsonPath("$.seuils.seuilRouge").value(1.5));
    }

    @Test
    @DisplayName("GET /api/tempo/prediction/{date} retourne 400 pour une date invalide")
    void predireDateInvalideRetourne400() throws Exception {
        mockMvc.perform(get("/api/tempo/prediction/pas-une-date"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    @DisplayName("GET /api/tempo/stock retourne 200 avec le stock")
    void stockRetourne200() throws Exception {
        DayStock stock = new DayStock(8, 15);
        when(predictUseCase.recupererStockRestant()).thenReturn(stock);

        mockMvc.perform(get("/api/tempo/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restantsRouge").value(8))
                .andExpect(jsonPath("$.restantsBlanc").value(15))
                .andExpect(jsonPath("$.totalRestants").value(23));
    }
}

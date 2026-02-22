package fr.tempo.prevision.infrastructure.adapter.in.web;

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
 * Tests du contrôleur web Thymeleaf TempoWebController.
 */
@WebMvcTest(TempoWebController.class)
class TempoWebControllerTest {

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
    @DisplayName("GET / retourne la page d'accueil avec le modèle peuplé")
    void accueilRetournePageAvecModele() throws Exception {
        LocalDate demain = LocalDate.now().plusDays(1);
        when(predictUseCase.predireDemain()).thenReturn(creerPrediction(demain, TempoColor.BLEU));
        when(predictUseCase.recupererStockRestant()).thenReturn(new DayStock(10, 20));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("prediction"))
                .andExpect(model().attributeExists("prediction", "stock", "cstd", "seuilBR", "seuilR",
                        "franchitBR", "franchitR", "dateFormatee", "classeCouleur"));
    }

    @Test
    @DisplayName("GET /prediction/{date} retourne la prédiction pour la date")
    void predictionDateRetournePage() throws Exception {
        LocalDate date = LocalDate.of(2026, 1, 19);
        when(predictUseCase.predire(any(LocalDate.class))).thenReturn(creerPrediction(date, TempoColor.ROUGE));
        when(predictUseCase.recupererStockRestant()).thenReturn(new DayStock(10, 20));

        mockMvc.perform(get("/prediction/2026-01-19"))
                .andExpect(status().isOk())
                .andExpect(view().name("prediction"))
                .andExpect(model().attribute("classeCouleur", "rouge"));
    }

    @Test
    @DisplayName("GET /prediction/{date} retourne la page d'erreur pour une date invalide")
    void predictionDateInvalideRetourneErreur() throws Exception {
        mockMvc.perform(get("/prediction/invalide"))
                .andExpect(status().isOk())
                .andExpect(view().name("erreur"))
                .andExpect(model().attributeExists("erreur"));
    }
}

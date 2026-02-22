package fr.tempo.prevision.infrastructure.scheduler;

import fr.tempo.prevision.domain.model.*;
import fr.tempo.prevision.domain.port.in.PredictTempoColorUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de la tâche planifiée ScheduledPredictionTask.
 */
@ExtendWith(MockitoExtension.class)
class ScheduledPredictionTaskTest {

    @Mock
    private PredictTempoColorUseCase predictUseCase;

    @InjectMocks
    private ScheduledPredictionTask task;

    private TempoPrediction creerPrediction(TempoColor couleur, TempoColor officielle) {
        LocalDate demain = LocalDate.now().plusDays(1);
        return new TempoPrediction(demain, couleur, officielle, 0.85,
                null, null, null, null, LocalDateTime.now());
    }

    @Test
    @DisplayName("predictionPrincipale() appelle predireDemain()")
    void predictionPrincipaleAppellePredire() {
        when(predictUseCase.predireDemain()).thenReturn(creerPrediction(TempoColor.BLEU, null));

        task.predictionPrincipale();

        verify(predictUseCase).predireDemain();
    }

    @Test
    @DisplayName("predictionPrincipale() gère les exceptions sans propager")
    void predictionPrincipaleGereExceptions() {
        when(predictUseCase.predireDemain()).thenThrow(new RuntimeException("Erreur API"));

        assertDoesNotThrow(() -> task.predictionPrincipale());
    }

    @Test
    @DisplayName("verification() appelle predireDemain() et gère les exceptions")
    void verificationAppellePredire() {
        when(predictUseCase.predireDemain()).thenReturn(
                creerPrediction(TempoColor.ROUGE, TempoColor.ROUGE));

        task.verification();

        verify(predictUseCase).predireDemain();
    }

    @Test
    @DisplayName("verification() gère les exceptions sans propager")
    void verificationGereExceptions() {
        when(predictUseCase.predireDemain()).thenThrow(new RuntimeException("Erreur"));

        assertDoesNotThrow(() -> task.verification());
    }
}

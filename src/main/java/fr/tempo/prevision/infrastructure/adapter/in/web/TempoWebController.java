package fr.tempo.prevision.infrastructure.adapter.in.web;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.TempoPrediction;
import fr.tempo.prevision.domain.model.TempoYear;
import fr.tempo.prevision.domain.port.in.PredictTempoColorUseCase;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Controleur web servant l'interface utilisateur Thymeleaf.
 *
 * <p>Fournit une IHM accessible (RGAA) pour les utilisateurs non-techniques,
 * avec un arbre decisionnel visuel expliquant la prediction.</p>
 */
@Controller
public class TempoWebController {

    private static final DateTimeFormatter FORMAT_FR =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    private final PredictTempoColorUseCase predictUseCase;

    public TempoWebController(PredictTempoColorUseCase predictUseCase) {
        this.predictUseCase = predictUseCase;
    }

    @GetMapping("/")
    public String accueil(Model model) {
        TempoPrediction prediction = predictUseCase.predireDemain();
        DayStock stock = predictUseCase.recupererStockRestant();
        alimenterModele(model, prediction, stock);
        return "prediction";
    }

    @GetMapping("/prediction/{date}")
    public String predictionDate(@PathVariable("date") String dateStr, Model model) {
        try {
            LocalDate date = LocalDate.parse(dateStr);
            TempoPrediction prediction = predictUseCase.predire(date);
            DayStock stock = predictUseCase.recupererStockRestant();
            alimenterModele(model, prediction, stock);
            return "prediction";
        } catch (DateTimeParseException e) {
            model.addAttribute("erreur", "Format de date invalide. Utilisez le format AAAA-MM-JJ.");
            return "erreur";
        }
    }

    private void alimenterModele(Model model, TempoPrediction prediction, DayStock stock) {
        model.addAttribute("prediction", prediction);
        model.addAttribute("stock", stock);

        // Valeurs pour l'arbre decisionnel SVG
        double cstd = prediction.consommationNormalisee() != null
                ? prediction.consommationNormalisee().valeur() : 0;
        double seuilBR = prediction.seuils() != null
                ? prediction.seuils().seuilBlancRouge() : 0;
        double seuilR = prediction.seuils() != null
                ? prediction.seuils().seuilRouge() : 0;

        model.addAttribute("cstd", cstd);
        model.addAttribute("seuilBR", seuilBR);
        model.addAttribute("seuilR", seuilR);
        model.addAttribute("franchitBR", cstd > seuilBR);
        model.addAttribute("franchitR", cstd > seuilR);
        model.addAttribute("dateFormatee", prediction.date().format(FORMAT_FR));

        // Classe CSS de la couleur
        model.addAttribute("classeCouleur",
                prediction.couleurPredite().libelle().toLowerCase());

        // Informations de deadline pour le stock
        TempoYear anneeTempo = new TempoYear(prediction.date());
        LocalDate finPeriodeRouge = calculerFinPeriodeRouge(prediction.date());
        LocalDate finAnneeTempo = anneeTempo.fin();

        long joursAvantFinRouge = ChronoUnit.DAYS.between(prediction.date(), finPeriodeRouge);
        long joursAvantFinBlanc = ChronoUnit.DAYS.between(prediction.date(), finAnneeTempo);
        int joursEligiblesRougeRestants = compterJoursOuvresEntre(prediction.date(), finPeriodeRouge);
        int joursEligiblesBlancRestants = compterJoursNonDimancheEntre(prediction.date(), finAnneeTempo);

        model.addAttribute("finPeriodeRouge", finPeriodeRouge.format(FORMAT_FR));
        model.addAttribute("finAnneeTempo", finAnneeTempo.format(FORMAT_FR));
        model.addAttribute("joursAvantFinRouge", Math.max(0, joursAvantFinRouge));
        model.addAttribute("joursAvantFinBlanc", Math.max(0, joursAvantFinBlanc));
        model.addAttribute("joursEligiblesRougeRestants", joursEligiblesRougeRestants);
        model.addAttribute("joursEligiblesBlancRestants", joursEligiblesBlancRestants);
        model.addAttribute("estDansPeriodeRouge", joursAvantFinRouge > 0);
        model.addAttribute("periodeRouge", anneeTempo.periode());

        // Alerte si stock serre par rapport aux jours eligibles restants
        boolean alerteRouge = stock.restantsRouge() > 0
                && joursEligiblesRougeRestants > 0
                && joursEligiblesRougeRestants <= stock.restantsRouge() * 3;
        boolean alerteBlanc = stock.restantsBlanc() > 0
                && joursEligiblesBlancRestants > 0
                && joursEligiblesBlancRestants <= stock.restantsBlanc() * 3;
        model.addAttribute("alerteRouge", alerteRouge);
        model.addAttribute("alerteBlanc", alerteBlanc);
    }

    /**
     * Calcule la date de fin de la periode rouge pour une date donnee.
     * La periode rouge est du 1er novembre au 31 mars.
     */
    private LocalDate calculerFinPeriodeRouge(LocalDate date) {
        if (date.getMonthValue() >= 11) {
            // Nov-Dec : fin rouge = 31 mars de l'annee suivante
            return LocalDate.of(date.getYear() + 1, 3, 31);
        } else if (date.getMonthValue() <= 3) {
            // Jan-Mars : fin rouge = 31 mars de cette annee
            return LocalDate.of(date.getYear(), 3, 31);
        } else {
            // Avril-Oct : hors periode rouge, prochaine fin = 31 mars prochain
            return LocalDate.of(date.getYear() + 1, 3, 31);
        }
    }

    /**
     * Compte les jours ouvres (lundi-vendredi) entre deux dates.
     */
    private int compterJoursOuvresEntre(LocalDate debut, LocalDate fin) {
        if (!debut.isBefore(fin)) return 0;
        int count = 0;
        LocalDate cursor = debut.plusDays(1);
        while (!cursor.isAfter(fin)) {
            DayOfWeek dow = cursor.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                count++;
            }
            cursor = cursor.plusDays(1);
        }
        return count;
    }

    /**
     * Compte les jours non-dimanche entre deux dates.
     */
    private int compterJoursNonDimancheEntre(LocalDate debut, LocalDate fin) {
        if (!debut.isBefore(fin)) return 0;
        int count = 0;
        LocalDate cursor = debut.plusDays(1);
        while (!cursor.isAfter(fin)) {
            if (cursor.getDayOfWeek() != DayOfWeek.SUNDAY) {
                count++;
            }
            cursor = cursor.plusDays(1);
        }
        return count;
    }
}

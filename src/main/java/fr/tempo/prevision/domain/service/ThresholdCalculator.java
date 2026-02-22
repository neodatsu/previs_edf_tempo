package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.ThresholdResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Calculateur des seuils de déclenchement Tempo.
 *
 * <p>Implémente les deux fonctions de seuil linéaires de l'algorithme RTE :</p>
 * <pre>
 *   Seuil_blanc+rouge = A_br - B_br * jour_tempo - C_br * stock_blanc_rouge
 *   Seuil_rouge       = A_r  - B_r  * jour_tempo - C_r  * stock_rouge
 * </pre>
 *
 * <p>Paramètres calibrés (indice 2 du 07/01/2025) :</p>
 * <table>
 *   <tr><th>Couleur</th><th>A</th><th>B</th><th>C</th></tr>
 *   <tr><td>Rouge</td><td>3.15</td><td>-0.010</td><td>-0.031</td></tr>
 *   <tr><td>Blanc+Rouge</td><td>4.00</td><td>-0.015</td><td>-0.026</td></tr>
 * </table>
 */
@Service
public class ThresholdCalculator {

    private static final Logger log = LoggerFactory.getLogger(ThresholdCalculator.class);

    private final double rougeA;
    private final double rougeB;
    private final double rougeC;
    private final double blancRougeA;
    private final double blancRougeB;
    private final double blancRougeC;

    /**
     * Crée le calculateur de seuils avec les paramètres calibrés.
     *
     * @param rougeA      coefficient A du seuil rouge
     * @param rougeB      coefficient B du seuil rouge
     * @param rougeC      coefficient C du seuil rouge
     * @param blancRougeA coefficient A du seuil blanc+rouge
     * @param blancRougeB coefficient B du seuil blanc+rouge
     * @param blancRougeC coefficient C du seuil blanc+rouge
     */
    public ThresholdCalculator(
            @Value("${algorithme.seuils.rouge.a}") double rougeA,
            @Value("${algorithme.seuils.rouge.b}") double rougeB,
            @Value("${algorithme.seuils.rouge.c}") double rougeC,
            @Value("${algorithme.seuils.blanc-rouge.a}") double blancRougeA,
            @Value("${algorithme.seuils.blanc-rouge.b}") double blancRougeB,
            @Value("${algorithme.seuils.blanc-rouge.c}") double blancRougeC) {
        this.rougeA = rougeA;
        this.rougeB = rougeB;
        this.rougeC = rougeC;
        this.blancRougeA = blancRougeA;
        this.blancRougeB = blancRougeB;
        this.blancRougeC = blancRougeC;
    }

    /**
     * Calcule les seuils de déclenchement pour un jour donné.
     *
     * @param jourTempo numéro du jour dans l'année Tempo (1 = 1er septembre)
     * @param stock     stock restant de jours rouges et blancs
     * @return les deux seuils calculés
     */
    public ThresholdResult calculer(int jourTempo, DayStock stock) {
        // Seuil blanc+rouge = A + B * jour + C * stock_total
        double seuilBR = blancRougeA + blancRougeB * jourTempo + blancRougeC * stock.totalBlancRouge();

        // Seuil rouge = A + B * jour + C * stock_rouge
        double seuilR = rougeA + rougeB * jourTempo + rougeC * stock.restantsRouge();

        log.debug("Seuils calculés (jour={}, stockR={}, stockBR={}) : seuilBR={:.4f}, seuilR={:.4f}",
                jourTempo, stock.restantsRouge(), stock.totalBlancRouge(), seuilBR, seuilR);

        return new ThresholdResult(seuilBR, seuilR, jourTempo, stock);
    }
}

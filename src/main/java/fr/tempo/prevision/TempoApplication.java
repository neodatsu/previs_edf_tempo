package fr.tempo.prevision;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application de prévision Tempo EDF.
 *
 * <p>Cette application implémente l'algorithme RTE de choix des couleurs des jours Tempo
 * en s'appuyant sur les données publiques de consommation et de production d'énergie.</p>
 */
@SpringBootApplication
public class TempoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TempoApplication.class, args);
    }
}

package fr.tempo.prevision.domain.service;

import fr.tempo.prevision.domain.model.NetConsumption;
import fr.tempo.prevision.domain.model.NormalizedConsumption;
import fr.tempo.prevision.domain.model.NormalizedConsumption.Methode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service de normalisation de la consommation nette.
 *
 * <p>Implémente la normalisation simplifiée décrite dans la fiche RTE indice 2 :</p>
 * <pre>
 *   Conso_nette_std = (Conso_nette - moyenne) / écart-type
 * </pre>
 *
 * <p>Les valeurs par défaut (moyenne=46050 MW, écart-type=2160 MW) sont issues
 * de l'historique 2014-2015 et peuvent varier significativement d'une année à l'autre.</p>
 *
 * @see <a href="https://www.services-rte.com">Fiche explicative RTE - Méthode de choix des jours Tempo</a>
 */
@Service
public class NormalizationService {

    private static final Logger log = LoggerFactory.getLogger(NormalizationService.class);

    private final double moyenne;
    private final double ecartType;

    /**
     * Crée le service de normalisation avec les paramètres configurés.
     *
     * @param moyenne   la moyenne de consommation nette en MW
     * @param ecartType l'écart-type de consommation nette en MW
     */
    public NormalizationService(
            @Value("${algorithme.normalisation.moyenne}") double moyenne,
            @Value("${algorithme.normalisation.ecart-type}") double ecartType) {
        this.moyenne = moyenne;
        this.ecartType = ecartType;
    }

    /**
     * Normalise la consommation nette avec la méthode simplifiée.
     *
     * <p>Formule : {@code (Cnette - 46050) / 2160}</p>
     *
     * @param consommationNette la consommation nette brute
     * @return la consommation normalisée
     */
    public NormalizedConsumption normaliser(NetConsumption consommationNette) {
        double valeurNormalisee = (consommationNette.valeurMW() - moyenne) / ecartType;

        log.debug("Normalisation : Cnette={} MW → Cstd={:.4f} (moyenne={}, écart-type={})",
                consommationNette.valeurMW(), valeurNormalisee, moyenne, ecartType);

        return new NormalizedConsumption(valeurNormalisee, Methode.SIMPLIFIEE);
    }
}

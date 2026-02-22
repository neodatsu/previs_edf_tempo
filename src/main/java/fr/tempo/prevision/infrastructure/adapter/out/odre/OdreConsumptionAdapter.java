package fr.tempo.prevision.infrastructure.adapter.out.odre;

import fr.tempo.prevision.domain.model.NetConsumption;
import fr.tempo.prevision.domain.port.out.ConsumptionDataPort;
import fr.tempo.prevision.infrastructure.config.CacheConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Adaptateur ODRE pour les données de consommation éCO2mix.
 *
 * <p>Interroge l'API publique ODRE (Open Data Réseaux Énergies) pour récupérer
 * les données de consommation nationale et de production éolienne/solaire.</p>
 *
 * <p>Sources de données :</p>
 * <ul>
 *   <li><b>Temps réel</b> : {@code eco2mix-national-tr} (rafraîchi toutes les 15 min)</li>
 *   <li><b>Consolidé</b> : {@code eco2mix-national-cons-def} (données définitives)</li>
 * </ul>
 *
 * @see <a href="https://odre.opendatasoft.com/explore/dataset/eco2mix-national-tr/api/">API ODRE éCO2mix</a>
 */
@Component
public class OdreConsumptionAdapter implements ConsumptionDataPort {

    private static final Logger log = LoggerFactory.getLogger(OdreConsumptionAdapter.class);

    private final RestClient restClient;
    private final String datasetRealtime;
    private final String datasetConsolidated;

    /**
     * Crée l'adaptateur ODRE.
     *
     * @param restClient          le client REST configuré pour ODRE
     * @param datasetRealtime     l'identifiant du dataset temps réel
     * @param datasetConsolidated l'identifiant du dataset consolidé
     */
    public OdreConsumptionAdapter(
            @Qualifier("odreRestClient") RestClient restClient,
            @Value("${api.odre.dataset-realtime}") String datasetRealtime,
            @Value("${api.odre.dataset-consolidated}") String datasetConsolidated) {
        this.restClient = restClient;
        this.datasetRealtime = datasetRealtime;
        this.datasetConsolidated = datasetConsolidated;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Stratégie : utilise le dataset temps réel pour les données récentes (J, J-1)
     * et le dataset consolidé pour les données historiques.</p>
     */
    @Override
    @Cacheable(value = CacheConfig.CACHE_CONSOMMATION, key = "#date")
    public Optional<NetConsumption> recupererConsommationNette(LocalDate date) {
        log.info("Récupération de la consommation nette pour le {}", date);

        try {
            // Choix du dataset en fonction de la fraîcheur des données
            String dataset = date.isAfter(LocalDate.now().minusDays(7))
                    ? datasetRealtime
                    : datasetConsolidated;

            OdreResponse response = restClient.get()
                    .uri("/{dataset}/records?select=consommation,eolien,solaire,date,heure"
                                    + "&where=date='{dateStr}'"
                                    + "&order_by=heure asc&limit=100",
                            dataset, date.toString())
                    .retrieve()
                    .body(OdreResponse.class);

            if (response == null || response.results().isEmpty()) {
                log.warn("Aucune donnée ODRE disponible pour le {}", date);
                return Optional.empty();
            }

            return calculerConsommationNetteJournaliere(date, response, false);

        } catch (RestClientException e) {
            log.error("Erreur lors de l'appel à l'API ODRE pour le {} : {}", date, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Calcule la consommation nette journalière à partir des enregistrements horaires.
     *
     * <p>La consommation nette est la moyenne des valeurs horaires :
     * {@code Cnette = Consommation - (Éolien + Solaire)}</p>
     */
    private Optional<NetConsumption> calculerConsommationNetteJournaliere(
            LocalDate date, OdreResponse response, boolean estPrevision) {

        var records = response.results().stream()
                .filter(OdreResponse.OdreRecord::estExploitable)
                .toList();

        if (records.isEmpty()) {
            return Optional.empty();
        }

        double consoMoyenne = records.stream()
                .mapToInt(OdreResponse.OdreRecord::consommation)
                .average()
                .orElse(0);

        double eolienMoyen = records.stream()
                .mapToInt(OdreResponse.OdreRecord::eolienOuZero)
                .average()
                .orElse(0);

        double solaireMoyen = records.stream()
                .mapToInt(OdreResponse.OdreRecord::solaireOuZero)
                .average()
                .orElse(0);

        log.debug("ODRE {} : conso={:.0f} MW, éolien={:.0f} MW, solaire={:.0f} MW ({} points)",
                date, consoMoyenne, eolienMoyen, solaireMoyen, records.size());

        return Optional.of(NetConsumption.calculer(date, consoMoyenne, eolienMoyen, solaireMoyen, estPrevision));
    }
}

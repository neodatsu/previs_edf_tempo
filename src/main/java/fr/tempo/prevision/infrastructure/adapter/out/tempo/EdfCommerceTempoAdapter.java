package fr.tempo.prevision.infrastructure.adapter.out.tempo;

import fr.tempo.prevision.domain.model.DayStock;
import fr.tempo.prevision.domain.model.TempoColor;
import fr.tempo.prevision.domain.model.TempoDay;
import fr.tempo.prevision.domain.port.out.TempoCalendarPort;
import fr.tempo.prevision.infrastructure.config.CacheConfig;
import fr.tempo.prevision.shared.TempoConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Adaptateur pour l'API EDF Commerce (calendrier Tempo officiel).
 *
 * <p>Interroge l'API publique {@code api-commerce.edf.fr} pour récupérer
 * les données officielles des jours Tempo EDF.</p>
 *
 * <p>Endpoints utilisés :</p>
 * <ul>
 *   <li>{@code /commerce/activet/v1/saisons/search?option=TEMPO&dateReference=YYYY-MM-DD} :
 *       stock de jours par couleur (nombreJours, nombreJoursTirés)</li>
 *   <li>{@code /commerce/activet/v1/calendrier-jours-effacement?option=TEMPO} :
 *       calendrier détaillé avec couleur par jour</li>
 * </ul>
 *
 * <p>Format de date de l'API : ISO {@code YYYY-MM-DD}.</p>
 *
 * @see <a href="https://api-commerce.edf.fr">API EDF Commerce</a>
 */
@Component
public class EdfCommerceTempoAdapter implements TempoCalendarPort {

    private static final Logger log = LoggerFactory.getLogger(EdfCommerceTempoAdapter.class);

    private static final String OPTION_TEMPO = "TEMPO";
    private static final String PARAM_OPTION = "option";
    private static final String STATUT_ROUGE = "TEMPO_ROUGE";
    private static final String STATUT_BLANC = "TEMPO_BLANC";
    private static final String STATUT_BLEU = "TEMPO_BLEU";

    private final RestClient restClient;

    /**
     * Crée l'adaptateur API EDF Commerce.
     *
     * @param restClient le client REST configuré pour l'API EDF Commerce
     */
    public EdfCommerceTempoAdapter(@Qualifier("tempoRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<TempoColor> recupererCouleurOfficielle(LocalDate date) {
        log.info("Récupération de la couleur officielle EDF Commerce pour le {}", date);

        try {
            EdfCommerceCalendrierResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/commerce/activet/v1/calendrier-jours-effacement")
                            .queryParam(PARAM_OPTION, OPTION_TEMPO)
                            .queryParam("dateApplicationBorneInf", date.toString())
                            .queryParam("dateApplicationBorneSup", date.toString())
                            .build())
                    .retrieve()
                    .body(EdfCommerceCalendrierResponse.class);

            if (response != null && response.hasCalendrier()) {
                return response.extraireJours().stream()
                        .filter(j -> parseDate(j.dateApplication()).equals(date))
                        .findFirst()
                        .map(j -> convertirStatut(j.statut()));
            }

            log.debug("Aucune couleur officielle disponible pour le {}", date);
            return Optional.empty();

        } catch (RestClientException e) {
            log.warn("Couleur officielle indisponible pour le {} : {}", date, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_CALENDRIER_TEMPO, key = "#periode")
    public List<TempoDay> recupererCalendrierSaison(String periode) {
        log.info("Récupération du calendrier Tempo EDF Commerce pour la saison {}", periode);

        try {
            String[] annees = periode.split("-");
            LocalDate debut = LocalDate.of(Integer.parseInt(annees[0]), 9, 1);
            LocalDate fin = LocalDate.of(Integer.parseInt(annees[1]), 8, 31);

            EdfCommerceCalendrierResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/commerce/activet/v1/calendrier-jours-effacement")
                            .queryParam(PARAM_OPTION, OPTION_TEMPO)
                            .queryParam("dateApplicationBorneInf", debut.toString())
                            .queryParam("dateApplicationBorneSup", fin.toString())
                            .build())
                    .retrieve()
                    .body(EdfCommerceCalendrierResponse.class);

            if (response == null || !response.hasCalendrier()) {
                log.warn("Calendrier Tempo vide pour la saison {}", periode);
                return Collections.emptyList();
            }

            List<TempoDay> jours = response.extraireJours().stream()
                    .filter(j -> isStatutConnu(j.statut()))
                    .map(j -> new TempoDay(
                            parseDate(j.dateApplication()),
                            convertirStatut(j.statut()),
                            periode))
                    .toList();

            log.info("Calendrier EDF Commerce {} : {} jours colorés récupérés", periode, jours.size());
            return jours;

        } catch (RestClientException e) {
            log.warn("Calendrier Tempo indisponible pour la saison {} : {}", periode, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Utilise l'endpoint {@code saisons/search} qui fournit directement le nombre
     * de jours tirés par couleur, permettant un calcul précis du stock restant.</p>
     */
    @Override
    public DayStock calculerStockRestant(String periode) {
        log.info("Récupération du stock Tempo via saisons/search pour la saison {}", periode);

        try {
            EdfCommerceSaisonResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/commerce/activet/v1/saisons/search")
                            .queryParam(PARAM_OPTION, OPTION_TEMPO)
                            .queryParam("dateReference", LocalDate.now().toString())
                            .build())
                    .retrieve()
                    .body(EdfCommerceSaisonResponse.class);

            if (response == null || !response.hasContent()) {
                log.warn("Aucune donnée de saison disponible, utilisation du stock initial");
                return DayStock.initial();
            }

            int rougesTires = response.nombreJoursTires(STATUT_ROUGE);
            int blancsTires = response.nombreJoursTires(STATUT_BLANC);

            int restantsRouge = Math.max(0, TempoConstants.JOURS_ROUGES_PAR_AN - rougesTires);
            int restantsBlanc = Math.max(0, TempoConstants.JOURS_BLANCS_PAR_AN - blancsTires);

            DayStock stock = new DayStock(restantsRouge, restantsBlanc);

            log.info("Stock EDF Commerce saison {} : {} rouges restants (tirés {}), {} blancs restants (tirés {})",
                    periode, stock.restantsRouge(), rougesTires, stock.restantsBlanc(), blancsTires);

            return stock;

        } catch (RestClientException e) {
            log.error("Erreur API saisons/search : {}", e.getMessage());
            return DayStock.initial();
        }
    }

    /**
     * Parse une date au format ISO ou EDF Commerce.
     *
     * @param dateStr la date (ex: "2025-09-01" ou "2025-9-1")
     * @return la date parsée
     */
    private static LocalDate parseDate(String dateStr) {
        // Gère à la fois le format ISO (2025-09-01) et le format sans zéro (2025-9-1)
        String[] parts = dateStr.split("-");
        return LocalDate.of(
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]));
    }

    /**
     * Convertit un statut EDF Commerce en couleur Tempo du domaine.
     *
     * @param statut le statut EDF ({@code TEMPO_BLEU}, {@code TEMPO_BLANC}, {@code TEMPO_ROUGE})
     * @return la couleur Tempo correspondante
     * @throws IllegalArgumentException si le statut est inconnu
     */
    private static TempoColor convertirStatut(String statut) {
        if (STATUT_BLEU.equals(statut)) return TempoColor.BLEU;
        if (STATUT_BLANC.equals(statut)) return TempoColor.BLANC;
        if (STATUT_ROUGE.equals(statut)) return TempoColor.ROUGE;
        throw new IllegalArgumentException("Statut Tempo EDF inconnu : " + statut);
    }

    /**
     * Vérifie si un statut correspond à une couleur Tempo connue.
     *
     * @param statut le statut à vérifier
     * @return {@code true} si le statut est un des trois statuts Tempo connus
     */
    private static boolean isStatutConnu(String statut) {
        return STATUT_BLEU.equals(statut)
                || STATUT_BLANC.equals(statut)
                || STATUT_ROUGE.equals(statut);
    }
}

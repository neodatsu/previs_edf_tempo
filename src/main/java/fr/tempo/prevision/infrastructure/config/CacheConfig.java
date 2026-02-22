package fr.tempo.prevision.infrastructure.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configuration du cache applicatif.
 *
 * <p>Utilise Caffeine pour mettre en cache les appels aux APIs externes
 * et réduire la charge sur les services tiers.</p>
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /** Nom du cache pour les données de consommation */
    public static final String CACHE_CONSOMMATION = "consommation";

    /** Nom du cache pour les données de température */
    public static final String CACHE_TEMPERATURE = "temperature";

    /** Nom du cache pour le calendrier Tempo */
    public static final String CACHE_CALENDRIER_TEMPO = "calendrierTempo";

    /**
     * Gestionnaire de cache basé sur Caffeine.
     *
     * @return le gestionnaire de cache configuré
     */
    @Bean
    CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                CACHE_CONSOMMATION, CACHE_TEMPERATURE, CACHE_CALENDRIER_TEMPO);
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(200)
                .expireAfterWrite(30, TimeUnit.MINUTES));
        return cacheManager;
    }
}

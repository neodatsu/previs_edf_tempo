# Prévision Tempo EDF

Application de prévision de la couleur des jours **Tempo EDF** basée sur l'algorithme officiel RTE (Réseau de Transport d'Électricité).

![Capture d'ecran de l'IHM](docs/screenshot-ihm.png)

## But du programme

Ce programme implémente la **version simplifiée de l'algorithme RTE** de choix des couleurs des jours Tempo, tel que décrit dans la [fiche explicative RTE (indice 2 du 07/01/2025)](Specs/Méthode%20de%20choix%20des%20jours%20Tempo%20indice%202.pdf).

L'application :
1. **Récupère** les données de consommation électrique nationale et de production renouvelable (éolien + solaire) via l'API publique ODRE
2. **Calcule** la consommation nette normalisée selon la formule RTE
3. **Compare** cette valeur à deux seuils dynamiques dépendant du jour dans l'année et du stock restant
4. **Détermine** la couleur prédite (Bleu, Blanc ou Rouge)
5. **Confronte** sa prédiction avec le résultat officiel EDF en temps réel

### Rappel des règles Tempo (CRE)

| Règle | Détail |
|---|---|
| Année Tempo | 1er septembre → 31 août |
| Jours rouges | **22** par an, du 1er nov au 31 mars, pas le week-end, max 5 consécutifs |
| Jours blancs | **43** par an, toute l'année sauf dimanche |
| Jours bleus | Tous les autres jours |
| Critère | Consommation nette = consommation nationale - production fatale (éolien + solaire) |

## Stack technique

| Composant | Version | Description |
|---|---|---|
| **Java** | JDK 25 | Dernière version LTS+ avec records, sealed classes, virtual threads |
| **Spring Boot** | 4.0.0 | Framework applicatif (Spring Framework 7, Jakarta EE 11) |
| **Spring Web** | RestClient | Client HTTP natif JDK avec threads virtuels |
| **Cache** | Caffeine | Cache en mémoire pour limiter les appels API |
| **Build** | Maven | Gestion des dépendances et build |
| **Architecture** | DDD / Hexagonale | Domain-Driven Design avec ports & adapters |

## APIs consommées (sans authentification)

### 1. ODRE - éCO2mix (consommation + production)

| Propriété | Valeur |
|---|---|
| **Source** | [Open Data Réseaux Énergies (ODRÉ)](https://odre.opendatasoft.com) |
| **Dataset temps réel** | `eco2mix-national-tr` |
| **Dataset consolidé** | `eco2mix-national-cons-def` |
| **Rafraîchissement** | Toutes les **15 minutes** (temps réel) |
| **Authentification** | Aucune (quota : 50 000 appels/mois) |
| **Données utilisées** | `consommation` (MW), `eolien` (MW), `solaire` (MW) |

### 2. Open-Meteo - Températures (normalisation)

| Propriété | Valeur |
|---|---|
| **Source** | [Open-Meteo (modèle Météo-France AROME)](https://open-meteo.com) |
| **Endpoint** | `/v1/meteofrance` |
| **Rafraîchissement** | Quotidien |
| **Authentification** | Aucune |
| **Données utilisées** | `temperature_2m_mean` (°C) |
| **Point de mesure** | Centre France (46.23°N, 2.21°E) |

### 3. EDF Commerce - Calendrier officiel Tempo

| Propriete | Valeur |
|---|---|
| **Source** | [api-commerce.edf.fr](https://api-commerce.edf.fr) |
| **Calendrier** | `/commerce/activet/v1/calendrier-jours-effacement?option=TEMPO&dateApplicationBorneInf=...&dateApplicationBorneSup=...` |
| **Saison** | `/commerce/activet/v1/saisons/search?option=TEMPO&dateReference=...` |
| **Rafraichissement** | Quotidien (couleur de demain disponible apres **11h00**) |
| **Authentification** | Aucune |
| **Donnees utilisees** | Couleur par jour, totaux par couleur pour la saison |
| **Note** | Format de date ISO : `YYYY-MM-DD` |

## Fraîcheur des données

| Source | Fraîcheur | Impact sur la prédiction |
|---|---|---|
| éCO2mix temps réel | **15 min** | Consommation quasi temps réel |
| éCO2mix consolidé | **24h** | Données historiques définitives |
| Open-Meteo | **6h** | Prévisions météo |
| EDF Commerce (calendrier jour) | **~30 min** | Couleur officielle EDF |
| EDF Commerce (saisons/search) | **24h** | Stock restant (nombreJoursTirés par couleur) |
| **Cache applicatif** | **30 min TTL** | Réduit les appels API, les données ont au max 30 min de retard |

> **Note** : La couleur officielle de J+1 est publiée par RTE **la veille vers 17h00**. Avant cette heure, la prédiction de demain repose uniquement sur l'algorithme.

## Fiabilité de la prédiction

### Estimation de concordance avec EDF : **~70-75%**

| Facteur | Impact | Détail |
|---|---|---|
| **Modèle simplifié** | **-15 à -20%** | Nous utilisons la normalisation simplifiée `(Cnette - 46050) / 2160` avec des valeurs fixes de 2014-2015. L'algorithme réel utilise des quantiles glissants sur 1 an avec correction de température. |
| **Données de consommation** | **-5 à -10%** | L'algorithme RTE utilise des prévisions J+1 internes. Nous utilisons les données éCO2mix publiques qui peuvent différer des prévisions internes RTE. |
| **Stock officiel EDF** | **+10 à +15%** | En consommant le calendrier officiel EDF, nous connaissons le stock exact de jours restants, ce qui aligne nos seuils sur ceux de RTE. |
| **Contraintes de placement** | **+5%** | Les contraintes calendaires (période rouge, week-end, consécutifs) sont implémentées fidèlement. |
| **Fin de période** | **-5%** | L'algorithme réel a une logique d'écoulement forcé du stock en fin de période que nous simplifions. |

### Quand la prédiction est-elle la plus fiable ?

| Situation | Confiance estimée |
|---|---|
| Jour d'hiver très froid (consommation très élevée) | **~85%** - large dépassement des seuils |
| Jour d'été (consommation faible) | **~90%** - bien en-dessous des seuils → BLEU quasi certain |
| Jour proche des seuils (mi-saison, temps doux) | **~55-65%** - zone d'incertitude |
| Dimanche | **~95%** - ni rouge ni blanc possible → BLEU certain |
| Stock rouge épuisé | **~90%** - impossible d'être rouge |

### Pourquoi pas 100% ?

L'algorithme RTE réel diffère de la version simplifiée sur trois points principaux :
1. **Normalisation** : utilise des quantiles glissants recalculés sur 1 an d'historique (pas des valeurs fixes)
2. **Données** : utilise les prévisions internes RTE J+1 (non publiques)
3. **Gestion de stock en fin de période** : logique plus sophistiquée d'écoulement forcé

## Backtesting - Saison 2025-2026

L'algorithme a ete valide contre les **9 jours rouges** places par EDF/RTE entre decembre 2025 et fevrier 2026.

**Resultat : 9/9 correct** avec des marges confortables.

| Date | Cstd | Seuil R | Marge | Resultat |
|------|------|---------|-------|----------|
| 29/12/2025 | 6.99 | 1.27 | +5.72 | ROUGE |
| 31/12/2025 | 7.50 | 1.28 | +6.22 | ROUGE |
| 05/01/2026 | 13.25 | 1.26 | +11.99 | ROUGE |
| 06/01/2026 | 14.13 | 1.28 | +12.85 | ROUGE |
| 07/01/2026 | 10.88 | 1.30 | +9.58 | ROUGE |
| 26/01/2026 | 6.35 | 1.14 | +5.21 | ROUGE |
| 28/01/2026 | 7.25 | 1.15 | +6.10 | ROUGE |
| 29/01/2026 | 7.34 | 1.18 | +6.16 | ROUGE |
| 17/02/2026 | 2.69 | 1.02 | +1.67 | ROUGE |

> Analyse detaillee : [docs/backtesting-jours-rouges-2025-2026.md](docs/backtesting-jours-rouges-2025-2026.md)

## Scheduling quotidien

L'application execute automatiquement la prediction aux horaires alignes sur les publications RTE/EDF.

| Horaire | Source | Action |
|---------|--------|--------|
| ~7h00-7h30 | **RTE** calcule sa prevision interne | - |
| **08h00** | Cron `prediction-principale` | Premiere prediction (post-RTE) |
| ~11h00 | **EDF** fait l'annonce contractuelle | - |
| **11h30** | Cron `verification` | Verification concordance prediction vs officiel |
| ~17h00 | Couleur officielle publiee sur les APIs | Mise a jour automatique via cache (TTL 30min) |

## Interface utilisateur (IHM)

L'application propose une IHM web accessible a l'adresse `http://localhost:8080/`.

![Vue complete de l'IHM](docs/screenshot-ihm-full.png)

**Fonctionnalites :**

- Carte coloree avec le resultat de la prediction et explication du tarif
- Encart pedagogique "Comment fonctionne Tempo ?" pour les non-inities
- Indicateurs de tension reseau avec explications vulgarisees
- Stock restant avec dates limites (rouges avant le 31 mars, blancs avant le 31 aout) et alertes
- Arbre de decision SVG interactif (chemin actif en vert)
- Tableau recapitulatif technique
- Selecteur de date pour consulter d'autres jours
- Mode sombre/clair automatique + toggle manuel

**Conformite RGAA :**
- `lang="fr"`, skip-link, HTML semantique, landmarks ARIA
- Couleur jamais seul vecteur d'information (texte + couleur)
- Contrastes >= 4.5:1, focus visible sur tous les elements interactifs
- Labels sur le formulaire de date, `role="img"` + `aria-label` sur le SVG
- Tableau avec `caption`, `scope="col"` sur les headers

## Architecture DDD

```
src/main/java/fr/tempo/prevision/
├── domain/                          # Coeur métier (aucune dépendance technique)
│   ├── model/                       # Value Objects, Entities, Aggregates
│   │   ├── TempoColor.java          # Enum : BLEU, BLANC, ROUGE
│   │   ├── TempoDay.java            # Record : jour + couleur
│   │   ├── DayStock.java            # Record : stock restant
│   │   ├── NetConsumption.java       # Record : consommation nette
│   │   ├── NormalizedConsumption.java # Record : consommation normalisée
│   │   ├── ThresholdResult.java      # Record : seuils calculés
│   │   ├── TempoPrediction.java      # Record : résultat de prévision
│   │   └── TempoYear.java           # Aggregate : année Tempo
│   ├── port/
│   │   ├── in/
│   │   │   └── PredictTempoColorUseCase.java  # Port d'entrée
│   │   └── out/
│   │       ├── ConsumptionDataPort.java       # Port données conso
│   │       ├── TemperatureDataPort.java       # Port données température
│   │       └── TempoCalendarPort.java         # Port calendrier Tempo
│   └── service/                     # Services de domaine
│       ├── NormalizationService.java          # Normalisation Cnette
│       ├── ThresholdCalculator.java           # Calcul des seuils
│       ├── PlacementConstraintChecker.java    # Contraintes CRE
│       └── TempoDecisionEngine.java           # Arbre de décision
├── application/                     # Orchestration des cas d'utilisation
│   └── TempoPredictionService.java
├── infrastructure/                  # Adaptateurs techniques
│   ├── adapter/
│   │   ├── in/
│   │   │   ├── rest/
│   │   │   │   └── TempoPredictionController.java # API REST
│   │   │   └── web/
│   │   │       └── TempoWebController.java        # IHM Thymeleaf
│   │   └── out/
│   │       ├── odre/                # Adaptateur ODRE éCO2mix
│   │       ├── meteo/              # Adaptateur Open-Meteo
│   │       └── tempo/              # Adaptateur EDF Commerce (calendrier Tempo)
│   ├── scheduler/
│   │   └── ScheduledPredictionTask.java  # Taches planifiees (08h00, 11h30)
│   └── config/
│       ├── RestClientConfig.java    # Configuration clients HTTP
│       └── CacheConfig.java         # Configuration cache Caffeine
└── shared/
    └── TempoConstants.java          # Constantes métier
```

## Diagrammes

- [Diagramme de classes](docs/class-diagram.md) - Architecture hexagonale complète
- [Diagrammes de séquence](docs/sequence-diagram.md) - Flux de prédiction et calcul des seuils

## Démarrage rapide

### Prérequis

- JDK 25+
- Maven 3.9+

### Lancer l'application

```bash
mvn spring-boot:run
```

### Endpoints

| Méthode | URL | Description |
|---|---|---|
| `GET` | `/` | IHM : prevision de demain (page d'accueil) |
| `GET` | `/prediction/{YYYY-MM-DD}` | IHM : prevision pour une date |
| `GET` | `/api/tempo/prediction/demain` | API REST : prevision de demain |
| `GET` | `/api/tempo/prediction/{YYYY-MM-DD}` | API REST : prevision pour une date |
| `GET` | `/api/tempo/stock` | API REST : stock restant par couleur |

### Exemple de réponse

```json
{
  "date": "2026-02-23",
  "couleurPredite": "Bleu",
  "couleurOfficielle": "Bleu",
  "confiancePourcent": 80.0,
  "consommationNetteMW": 42150.0,
  "consommationNormalisee": -1.8056,
  "seuils": {
    "seuilBlancRouge": 1.287,
    "seuilRouge": 1.492,
    "jourTempo": 176
  },
  "stock": {
    "restantsRouge": 6,
    "restantsBlanc": 12,
    "totalRestants": 18
  },
  "horodatage": "2026-02-22T18:30:00"
}
```

### Lancer les tests

```bash
mvn test           # Tests unitaires + integration
mvn verify         # Tests + verification JaCoCo >= 85%
```

**Couverture de code** : 95 tests, JaCoCo >= 85% (lignes) avec exclusion des adaptateurs HTTP sortants et de la configuration.

## References

- [Fiche RTE - Methode de choix des jours Tempo (indice 2)](Specs/Méthode%20de%20choix%20des%20jours%20Tempo%20indice%202.pdf)
- [Deliberation CRE du 30 octobre 2014](https://www.cre.fr)
- [API ODRE eCO2mix](https://odre.opendatasoft.com/explore/dataset/eco2mix-national-tr/api/)
- [API Open-Meteo](https://open-meteo.com/en/docs/meteofrance-api)
- [EDF Commerce API](https://api-commerce.edf.fr) (calendrier Tempo officiel)
- [Backtesting jours rouges 2025-2026](docs/backtesting-jours-rouges-2025-2026.md)

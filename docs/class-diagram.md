# Diagramme de classes - Prévision Tempo EDF

## Architecture hexagonale (DDD)

```mermaid
classDiagram
    direction TB

    %% ═══════════════════════════════════════════
    %% COUCHE DOMAINE (domain)
    %% ═══════════════════════════════════════════

    namespace Domaine_Modèle {
        class TempoColor {
            <<enumeration>>
            BLEU
            BLANC
            ROUGE
            +code() int
            +libelle() String
            +fromCode(int) TempoColor$
            +fromLibelle(String) TempoColor$
        }

        class TempoDay {
            <<record>>
            +date : LocalDate
            +couleur : TempoColor
            +periode : String
            +estRouge() boolean
            +estBlanc() boolean
            +estBleu() boolean
        }

        class DayStock {
            <<record>>
            +restantsRouge : int
            +restantsBlanc : int
            +initial() DayStock$
            +totalBlancRouge() int
            +apresJourRouge() DayStock
            +apresJourBlanc() DayStock
            +aDesRougesDisponibles() boolean
            +aDesBlancsDisponibles() boolean
        }

        class NetConsumption {
            <<record>>
            +date : LocalDate
            +valeurMW : double
            +consommationMW : double
            +eolienMW : double
            +solaireMW : double
            +estPrevision : boolean
            +calculer(...)$ NetConsumption
        }

        class NormalizedConsumption {
            <<record>>
            +valeur : double
            +methode : Methode
        }

        class ThresholdResult {
            <<record>>
            +seuilBlancRouge : double
            +seuilRouge : double
            +jourTempo : int
            +stockUtilise : DayStock
            +franchitSeuilBlancRouge(double) boolean
            +franchitSeuilRouge(double) boolean
        }

        class TempoPrediction {
            <<record>>
            +date : LocalDate
            +couleurPredite : TempoColor
            +couleurOfficielle : TempoColor
            +confiance : double
            +consommationNette : NetConsumption
            +consommationNormalisee : NormalizedConsumption
            +seuils : ThresholdResult
            +stock : DayStock
            +horodatage : LocalDateTime
            +correspondAuResultatOfficiel() boolean
        }

        class TempoYear {
            <<aggregate>>
            -debut : LocalDate
            -fin : LocalDate
            -periode : String
            +TempoYear(LocalDate)
            +jourTempo(LocalDate) int
            +estEligibleRouge(LocalDate) boolean
            +estEligibleBlanc(LocalDate) boolean
            +debut() LocalDate
            +fin() LocalDate
            +periode() String
        }
    }

    namespace Domaine_Ports_In {
        class PredictTempoColorUseCase {
            <<interface>>
            +predireDemain() TempoPrediction
            +predire(LocalDate) TempoPrediction
            +recupererStockRestant() DayStock
        }
    }

    namespace Domaine_Ports_Out {
        class ConsumptionDataPort {
            <<interface>>
            +recupererConsommationNette(LocalDate) Optional~NetConsumption~
        }

        class TemperatureDataPort {
            <<interface>>
            +recupererTemperatureMoyenne(LocalDate) OptionalDouble
            +recupererHistoriqueTemperatures(LocalDate, LocalDate) Map
        }

        class TempoCalendarPort {
            <<interface>>
            +recupererCouleurOfficielle(LocalDate) Optional~TempoColor~
            +recupererCalendrierSaison(String) List~TempoDay~
            +calculerStockRestant(String) DayStock
        }
    }

    namespace Domaine_Services {
        class NormalizationService {
            -moyenne : double
            -ecartType : double
            +normaliser(NetConsumption) NormalizedConsumption
        }

        class ThresholdCalculator {
            -rougeA : double
            -rougeB : double
            -rougeC : double
            -blancRougeA : double
            -blancRougeB : double
            -blancRougeC : double
            +calculer(int, DayStock) ThresholdResult
        }

        class PlacementConstraintChecker {
            +peutEtreRouge(LocalDate, TempoYear, DayStock, List) boolean
            +peutEtreBlanc(LocalDate, TempoYear, DayStock) boolean
        }

        class TempoDecisionEngine {
            +decider(...) DecisionResult
        }
    }

    %% ═══════════════════════════════════════════
    %% COUCHE APPLICATION
    %% ═══════════════════════════════════════════

    namespace Application {
        class TempoPredictionService {
            +predireDemain() TempoPrediction
            +predire(LocalDate) TempoPrediction
            +recupererStockRestant() DayStock
        }
    }

    %% ═══════════════════════════════════════════
    %% COUCHE INFRASTRUCTURE
    %% ═══════════════════════════════════════════

    namespace Infrastructure_Adapters_In {
        class TempoPredictionController {
            <<REST>>
            +predireDemain() PredictionResponse
            +predire(String) PredictionResponse
            +stockRestant() StockResponse
        }
    }

    namespace Infrastructure_Adapters_Out {
        class OdreConsumptionAdapter {
            +recupererConsommationNette(LocalDate) Optional~NetConsumption~
        }

        class OpenMeteoTemperatureAdapter {
            +recupererTemperatureMoyenne(LocalDate) OptionalDouble
            +recupererHistoriqueTemperatures(LocalDate, LocalDate) Map
        }

        class EdfCommerceTempoAdapter {
            +recupererCouleurOfficielle(LocalDate) Optional~TempoColor~
            +recupererCalendrierSaison(String) List~TempoDay~
            +calculerStockRestant(String) DayStock
        }
    }

    %% ═══════════════════════════════════════════
    %% RELATIONS
    %% ═══════════════════════════════════════════

    %% Domaine interne
    TempoDay --> TempoColor
    TempoPrediction --> TempoColor
    TempoPrediction --> NetConsumption
    TempoPrediction --> NormalizedConsumption
    TempoPrediction --> ThresholdResult
    TempoPrediction --> DayStock
    ThresholdResult --> DayStock
    TempoDecisionEngine --> NormalizationService
    TempoDecisionEngine --> ThresholdCalculator
    TempoDecisionEngine --> PlacementConstraintChecker

    %% Application implémente le port in
    TempoPredictionService ..|> PredictTempoColorUseCase : implements

    %% Application utilise les ports out et le moteur de décision
    TempoPredictionService --> ConsumptionDataPort : utilise
    TempoPredictionService --> TempoCalendarPort : utilise
    TempoPredictionService --> TempoDecisionEngine : utilise

    %% Infrastructure adapters out implémentent les ports out
    OdreConsumptionAdapter ..|> ConsumptionDataPort : implements
    OpenMeteoTemperatureAdapter ..|> TemperatureDataPort : implements
    EdfCommerceTempoAdapter ..|> TempoCalendarPort : implements

    %% Contrôleur REST utilise le port in
    TempoPredictionController --> PredictTempoColorUseCase : utilise
```

## Légende

| Couleur/Style | Signification |
|---|---|
| `<<record>>` | Value Object immuable (Java record) |
| `<<enumeration>>` | Type énuméré |
| `<<aggregate>>` | Agrégat DDD (racine d'agrégat) |
| `<<interface>>` | Port hexagonal |
| `<<REST>>` | Adaptateur d'entrée HTTP |
| Trait plein (`-->`) | Dépendance directe |
| Trait pointillé (`..|>`) | Implémentation d'interface |

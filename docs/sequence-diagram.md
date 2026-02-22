# Diagrammes de séquence - Prévision Tempo EDF

## 1. Prévision de la couleur de demain

```mermaid
sequenceDiagram
    actor Client
    participant Ctrl as TempoPredictionController
    participant Svc as TempoPredictionService
    participant Cal as EdfCommerceTempoAdapter
    participant Conso as OdreConsumptionAdapter
    participant Engine as TempoDecisionEngine
    participant Norm as NormalizationService
    participant Seuil as ThresholdCalculator
    participant Contr as PlacementConstraintChecker

    Client->>+Ctrl: GET /api/tempo/prediction/demain
    Ctrl->>+Svc: predireDemain()

    Note over Svc: Calcul date = demain<br/>Création TempoYear

    par Récupération des données en parallèle
        Svc->>+Cal: calculerStockRestant("2025-2026")
        Note over Cal: GET api-commerce.edf.fr<br/>/commerce/activet/v1/saisons/search<br/>?option=TEMPO&dateReference=2026-02-22
        Cal-->>-Svc: DayStock(restantsRouge, restantsBlanc)
    and
        Svc->>+Cal: recupererCalendrierSaison("2025-2026")
        Cal-->>-Svc: List<TempoDay> historique
    and
        Svc->>+Conso: recupererConsommationNette(demain)
        Note over Conso: GET odre.opendatasoft.com<br/>/eco2mix-national-tr/records<br/>?where=date='2026-02-23'
        Conso-->>-Svc: Optional<NetConsumption>
    end

    Svc->>+Engine: decider(date, conso, stock, annee, historique)

    Engine->>+Norm: normaliser(consommationNette)
    Note over Norm: Cstd = (Cnette - 46050) / 2160
    Norm-->>-Engine: NormalizedConsumption

    Engine->>+Seuil: calculer(jourTempo, stock)
    Note over Seuil: SeuilBR = 4.00 - 0.015j - 0.026·Stock<br/>SeuilR = 3.15 - 0.01j - 0.031·StockR
    Seuil-->>-Engine: ThresholdResult

    alt Cstd > SeuilBR
        alt Cstd > SeuilR
            Engine->>+Contr: peutEtreRouge(date, annee, stock, hist)
            Contr-->>-Engine: boolean
            alt Contraintes rouge OK
                Note over Engine: Décision : ROUGE
            else Contraintes rouge KO
                Engine->>+Contr: peutEtreBlanc(date, annee, stock)
                Contr-->>-Engine: boolean
                Note over Engine: Décision : BLANC ou BLEU
            end
        else Cstd <= SeuilR
            Engine->>+Contr: peutEtreBlanc(date, annee, stock)
            Contr-->>-Engine: boolean
            Note over Engine: Décision : BLANC ou BLEU
        end
    else Cstd <= SeuilBR
        Note over Engine: Décision : BLEU
    end

    Engine-->>-Svc: DecisionResult(couleur, cstd, seuils)

    Svc->>+Cal: recupererCouleurOfficielle(demain)
    Note over Cal: GET api-commerce.edf.fr<br/>/commerce/activet/v1/calendrier-jours-effacement<br/>?option=TEMPO&dateApplicationBorneInf=...&...Sup=...
    Cal-->>-Svc: Optional<TempoColor>

    Note over Svc: Calcul confiance (70-85%)

    Svc-->>-Ctrl: TempoPrediction
    Ctrl-->>-Client: 200 OK PredictionResponse (JSON)
```

## 2. Récupération du stock restant

```mermaid
sequenceDiagram
    actor Client
    participant Ctrl as TempoPredictionController
    participant Svc as TempoPredictionService
    participant Cal as EdfCommerceTempoAdapter
    participant API as api-commerce.edf.fr

    Client->>+Ctrl: GET /api/tempo/stock
    Ctrl->>+Svc: recupererStockRestant()

    Note over Svc: Création TempoYear(aujourd'hui)<br/>période = "2025-2026"

    Svc->>+Cal: calculerStockRestant("2025-2026")
    Cal->>+API: GET /commerce/activet/v1/saisons/search?option=TEMPO&dateReference=2026-02-22
    API-->>-Cal: EdfCommerceSaisonResponse (JSON)

    Note over Cal: Extraction des jours tirés :<br/>rougesTirés = content[TEMPO_ROUGE].nombreJoursTirés<br/>blancsTirés = content[TEMPO_BLANC].nombreJoursTirés<br/>restantsRouge = 22 - rougesTirés<br/>restantsBlanc = 43 - blancsTirés

    Cal-->>-Svc: DayStock
    Svc-->>-Ctrl: DayStock
    Ctrl-->>-Client: 200 OK StockResponse (JSON)
```

## 3. Normalisation et calcul des seuils (détail)

```mermaid
sequenceDiagram
    participant Engine as TempoDecisionEngine
    participant Norm as NormalizationService
    participant Seuil as ThresholdCalculator

    Note over Engine: Entrée : Cnette = 52000 MW<br/>jourTempo = 141<br/>stock = {rouge: 8, blanc: 15}

    Engine->>+Norm: normaliser(Cnette=52000)
    Note over Norm: Cstd = (52000 - 46050) / 2160<br/>Cstd = 5950 / 2160<br/>Cstd = 2.7546
    Norm-->>-Engine: NormalizedConsumption(2.7546, SIMPLIFIEE)

    Engine->>+Seuil: calculer(141, {rouge:8, blanc:15})
    Note over Seuil: SeuilBR = 4.00 + (-0.015)×141 + (-0.026)×23<br/>= 4.00 - 2.115 - 0.598 = 1.287
    Note over Seuil: SeuilR = 3.15 + (-0.01)×141 + (-0.031)×8<br/>= 3.15 - 1.41 - 0.248 = 1.492
    Seuil-->>-Engine: ThresholdResult(1.287, 1.492, 141, stock)

    Note over Engine: Cstd (2.7546) > SeuilBR (1.287) ✓<br/>Cstd (2.7546) > SeuilR (1.492) ✓<br/>→ Candidat ROUGE<br/>(sous réserve des contraintes)
```

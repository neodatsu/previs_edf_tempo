package fr.tempo.prevision.domain.model;

/**
 * Couleur d'un jour Tempo.
 *
 * <p>Chaque jour de l'année Tempo est classé selon trois couleurs correspondant
 * à des niveaux de tarification croissants :</p>
 * <ul>
 *   <li>{@link #BLEU} : tarif le plus bas (jours restants après placement des blancs et rouges)</li>
 *   <li>{@link #BLANC} : tarif intermédiaire (43 jours par an, sauf dimanche)</li>
 *   <li>{@link #ROUGE} : tarif le plus élevé (22 jours par an, nov-mars, hors week-end)</li>
 * </ul>
 */
public enum TempoColor {

    /** Jour bleu - tarif le plus avantageux */
    BLEU(1, "Bleu"),

    /** Jour blanc - tarif intermédiaire */
    BLANC(2, "Blanc"),

    /** Jour rouge - tarif le plus élevé */
    ROUGE(3, "Rouge");

    private final int code;
    private final String libelle;

    TempoColor(int code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    /**
     * Retourne le code numérique de la couleur (compatible API EDF).
     *
     * @return le code : 1=Bleu, 2=Blanc, 3=Rouge
     */
    public int code() {
        return code;
    }

    /**
     * Retourne le libellé français de la couleur.
     *
     * @return le libellé
     */
    public String libelle() {
        return libelle;
    }

    /**
     * Convertit un code numérique en couleur Tempo.
     *
     * @param code le code numérique (1, 2 ou 3)
     * @return la couleur correspondante
     * @throws IllegalArgumentException si le code est invalide
     */
    public static TempoColor fromCode(int code) {
        return switch (code) {
            case 1 -> BLEU;
            case 2 -> BLANC;
            case 3 -> ROUGE;
            default -> throw new IllegalArgumentException("Code couleur Tempo invalide : " + code);
        };
    }

    /**
     * Convertit un libellé en couleur Tempo (insensible à la casse).
     *
     * @param libelle le libellé ("Bleu", "Blanc", "Rouge")
     * @return la couleur correspondante
     * @throws IllegalArgumentException si le libellé est invalide
     */
    public static TempoColor fromLibelle(String libelle) {
        return switch (libelle.toLowerCase()) {
            case "bleu" -> BLEU;
            case "blanc" -> BLANC;
            case "rouge" -> ROUGE;
            default -> throw new IllegalArgumentException("Libellé couleur Tempo invalide : " + libelle);
        };
    }
}

package ui;

import java.awt.Color;

/**
 * Jetons de design du jeu (couleurs, surfaces).
 *
 * <p>Règles suivies, tirées des recommandations pour les thèmes sombres :
 * pas de noir pur (#0E1116 plutôt que #000000), texte blanc cassé plutôt que
 * blanc pur, profondeur exprimée par des surfaces de plus en plus claires,
 * couleurs désaturées, contraste texte/fond ≥ 4,5:1. Les deux états faciles à
 * confondre gardent une teinte ET une luminosité très différentes, plus un
 * symbole par état.</p>
 */
final class Palette {

    private Palette() {
    }

    /** Fond général. */
    static final Color FOND = new Color(0x0E, 0x11, 0x16);
    /** Surface de niveau 1 : barre du haut, cartes. */
    static final Color SURFACE_1 = new Color(0x15, 0x1A, 0x21);
    /** Surface de niveau 2 : cases vides, touches du clavier. */
    static final Color SURFACE_2 = new Color(0x1C, 0x22, 0x2B);
    /** Surface de niveau 3 : survol, appui. */
    static final Color SURFACE_3 = new Color(0x25, 0x2C, 0x37);

    static final Color BORDURE = new Color(255, 255, 255, 20);
    static final Color BORDURE_FORTE = new Color(255, 255, 255, 48);

    static final Color TEXTE = new Color(0xE7, 0xEA, 0xF0);
    static final Color TEXTE_DOUX = new Color(0x97, 0xA0, 0xAE);
    static final Color TEXTE_FAIBLE = new Color(0x6B, 0x74, 0x84);

    /** Accent unique de l'interface (bouton principal, focus). */
    static final Color ACCENT = new Color(0x4B, 0x84, 0xF7);
    static final Color ACCENT_BORD = new Color(0x86, 0xAE, 0xFC);

    /** Bien placé : bleu profond + texte blanc. */
    static final Color OK = new Color(0x2F, 0x5F, 0xD0);
    static final Color OK_BORD = new Color(0x7F, 0xA3, 0xF5);
    /** Mal placé : ambre clair + texte presque noir. */
    static final Color PRESENT = new Color(0xE8, 0xA3, 0x3D);
    static final Color PRESENT_TEXTE = new Color(0x24, 0x1A, 0x00);
    /** Absent : gris neutre et terne. */
    static final Color ABSENT = new Color(0x33, 0x3A, 0x45);
    static final Color ABSENT_BORD = new Color(0x46, 0x4E, 0x5B);
    static final Color ABSENT_TEXTE = new Color(0xAA, 0xB3, 0xC0);

    static final Color DANGER = new Color(0xC4, 0x54, 0x4F);
    static final Color SUCCES = new Color(0x4C, 0xC3, 0x8A);

    /** Ancien nom conservé pour les écrans existants. */
    static final Color CARTE = SURFACE_1;

    /** Fond et liseré de la pilule d'alerte (message d'erreur doux). */
    static final Color ALERTE_FOND = new Color(0x2E, 0x25, 0x16);
    static final Color ALERTE_BORD = new Color(0x6B, 0x4F, 0x24);
}

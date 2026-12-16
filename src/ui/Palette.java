package ui;

import java.awt.Color;

/**
 * Couleurs et polices du jeu.
 *
 * <p>Les deux états qui prêtent à confusion (bien placé / mal placé) utilisent
 * un bleu et un orange, une paire lisible par les daltoniens, et chaque état
 * porte en plus un symbole dessiné dans le coin de la case : la couleur ne
 * suffit donc jamais à elle seule à distinguer les trois cas.</p>
 */
final class Palette {

    private Palette() {
    }

    static final Color FOND = new Color(0x10, 0x12, 0x16);
    static final Color CARTE = new Color(0x17, 0x1A, 0x21);
    static final Color VIDE = new Color(0x1A, 0x1D, 0x23);
    static final Color BORD_VIDE = new Color(0x3C, 0x42, 0x50);
    static final Color TEXTE = new Color(0xF4, 0xF6, 0xFA);
    static final Color TEXTE_DOUX = new Color(0x9C, 0xA5, 0xB4);

    /** Bien placé : bleu franc sombre, texte blanc. */
    static final Color OK = new Color(0x1D, 0x4E, 0xD8);
    static final Color OK_BORD = new Color(0x93, 0xB4, 0xFF);
    /** Mal placé : ambre clair, texte presque noir (écart de luminosité net avec le bleu). */
    static final Color PRESENT = new Color(0xF5, 0x9E, 0x0B);
    static final Color PRESENT_TEXTE = new Color(0x1B, 0x14, 0x00);
    /** Absent : gris neutre volontairement terne. */
    static final Color ABSENT = new Color(0x39, 0x3F, 0x49);
    static final Color ABSENT_BORD = new Color(0x4C, 0x53, 0x5F);
    static final Color ABSENT_TEXTE = new Color(0xB9, 0xC1, 0xCE);

    static final Color BOUTON = new Color(0x2A, 0x2F, 0x3A);
    static final Color BOUTON_BORD = new Color(0x44, 0x4B, 0x58);
}

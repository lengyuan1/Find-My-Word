package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Icône de l'application, dessinée à la volée : trois tuiles (bien placé,
 * mal placé, absent) sur un fond sombre. Aucun fichier externe à embarquer,
 * et le rendu reste net à toutes les tailles demandées par Windows.
 */
final class Icone {

    private Icone() {
    }

    static List<BufferedImage> images() {
        int[] tailles = {16, 24, 32, 48, 64, 128, 256};
        List<BufferedImage> liste = new ArrayList<>(tailles.length);
        for (int taille : tailles) {
            liste.add(dessiner(taille));
        }
        return liste;
    }

    private static BufferedImage dessiner(int taille) {
        BufferedImage img = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        float marge = Math.max(1f, taille * 0.06f);
        float rayon = Math.max(2f, taille * 0.22f);
        g.setColor(Palette.FOND);
        g.fill(new java.awt.geom.RoundRectangle2D.Float(marge, marge,
                taille - 2 * marge, taille - 2 * marge, rayon, rayon));

        float interieur = taille - 2 * marge;
        float espace = Math.max(1f, interieur * 0.08f);
        float cote = (interieur - 4 * espace) / 3f;
        float haut = marge + (interieur - cote) / 2f;
        Color[] couleurs = {Palette.OK, Palette.PRESENT, Palette.ABSENT};
        for (int i = 0; i < 3; i++) {
            float x = marge + espace + i * (cote + espace);
            g.setColor(couleurs[i]);
            g.fill(new java.awt.geom.RoundRectangle2D.Float(x, haut, cote, cote,
                    Math.max(1f, cote * 0.28f), Math.max(1f, cote * 0.28f)));
        }

        if (taille >= 48) {
            g.setColor(new Color(255, 255, 255, 30));
            g.setStroke(new BasicStroke(Math.max(1f, taille / 64f)));
            g.draw(new java.awt.geom.RoundRectangle2D.Float(marge, marge,
                    taille - 2 * marge, taille - 2 * marge, rayon, rayon));
        }
        g.dispose();
        return img;
    }
}

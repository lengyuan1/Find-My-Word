import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.geom.RoundRectangle2D;

/**
 * Genere les visuels exiges par la fiche Google Play :
 *   icon-512.png          icone de la fiche (512x512)
 *   feature-1024x500.png  graphique de mise en avant (1024x500, sans transparence)
 *
 * Usage : java PlayAssets.java <dossier-sortie> <dossier-polices>
 */
public class PlayAssets {

    public static void main(String[] args) throws Exception {
        String sortie = args.length > 0 ? args[0] : "play";
        String polices = args.length > 1 ? args[1] : "assets/fonts";
        File dossier = new File(sortie);
        dossier.mkdirs();

        ImageIO.write(icone(512), "png", new File(dossier, "icon-512.png"));
        ImageIO.write(banniere(1024, 500, polices), "png", new File(dossier, "feature-1024x500.png"));
        System.out.println("visuels ecrits dans " + dossier.getAbsolutePath());
    }

    // ------------------------------------------------------------- icone

    private static BufferedImage icone(int taille) {
        BufferedImage image = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        qualite(g);

        float marge = taille * 0.055f;
        float rayon = taille * 0.24f;
        RoundRectangle2D fond = new RoundRectangle2D.Float(
                marge, marge, taille - 2 * marge, taille - 2 * marge, rayon, rayon);
        g.setPaint(new GradientPaint(0, 0, new Color(0x5C, 0x92, 0xFA),
                0, taille, new Color(0x2F, 0x5F, 0xD0)));
        g.fill(fond);

        float cote = taille * 0.17f;
        float ecart = taille * 0.045f;
        float total = 3 * cote + 2 * ecart;
        float depart = (taille - total) / 2f;
        float bas = taille - marge - taille * 0.21f;
        Color[] couleurs = {new Color(255, 255, 255, 235), new Color(0xE8, 0xA3, 0x3D),
                new Color(255, 255, 255, 110)};
        for (int i = 0; i < 3; i++) {
            g.setColor(couleurs[i]);
            g.fill(new RoundRectangle2D.Float(depart + i * (cote + ecart), bas, cote, cote,
                    cote * 0.28f, cote * 0.28f));
        }

        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, (int) (taille * 0.52f)));
        g.setColor(Color.WHITE);
        String lettre = "W";
        int largeur = g.getFontMetrics().stringWidth(lettre);
        int hauteur = g.getFontMetrics().getAscent();
        g.drawString(lettre, (taille - largeur) / 2f,
                marge + (bas - marge) / 2f + hauteur / 2f - taille * 0.02f);

        g.setStroke(new BasicStroke(Math.max(1f, taille * 0.012f)));
        g.setColor(new Color(255, 255, 255, 40));
        g.draw(fond);
        g.dispose();
        return image;
    }

    // --------------------------------------------------------- banniere

    private static BufferedImage banniere(int l, int h, String dossierPolices) {
        BufferedImage image = new BufferedImage(l, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        qualite(g);

        // Fond : meme bleu nuit que le jeu, avec un halo bleu discret a droite.
        g.setColor(new Color(0x0E, 0x11, 0x16));
        g.fillRect(0, 0, l, h);
        g.setPaint(new GradientPaint(l * 0.55f, 0, new Color(0x17, 0x25, 0x3D),
                l, h, new Color(0x0E, 0x11, 0x16)));
        g.fillRect(0, 0, l, h);

        Font gras = police(dossierPolices, "Roboto-Bold.ttf", Font.BOLD, 84f);
        Font normal = police(dossierPolices, "Roboto-Regular.ttf", Font.PLAIN, 27f);
        Font petit = police(dossierPolices, "Roboto-Regular.ttf", Font.PLAIN, 22f);

        g.setFont(gras);
        g.setColor(Color.WHITE);
        g.drawString("FIND MY WORD", 66, 196);

        g.setFont(normal);
        g.setColor(new Color(0x9A, 0xA3, 0xB2));
        g.drawString("Le mot de 5 lettres, six essais", 68, 250);

        g.setFont(petit);
        g.setColor(new Color(0x5B, 0x90, 0xF8));
        g.drawString("5 langues  ·  hors ligne  ·  sans pub", 68, 300);

        // Trois rangees de cinq cases : la grille du jeu, en reduction.
        float cote = 44f;
        float ecart = 9f;
        float largeur = 5 * cote + 4 * ecart;
        float x0 = l - 66 - largeur;
        float y0 = 152f;
        int[][] couleurs = {
                {0x2B, 0x33, 0x40, 0x2B},
                {0x2B, 0x33, 0x40, 0x2B},
                {0x2B, 0x33, 0x40, 0x2B},
        };
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 5; c++) {
                int[] teinte = couleurs[r];
                g.setColor(new Color(teinte[0], teinte[1], teinte[2], teinte[3]));
                g.fill(new RoundRectangle2D.Float(x0 + c * (cote + ecart),
                        y0 + (r + 1) * (cote + ecart), cote, cote, cote * 0.26f, cote * 0.26f));
            }
        }

        // Une ligne resolue : trois bleus, un orange, un gris.
        String mot = "LARME";
        Color[] teintes = {new Color(0x4B, 0x84, 0xF7), new Color(0x4B, 0x84, 0xF7),
                new Color(0x4B, 0x84, 0xF7), new Color(0xE0, 0x9A, 0x33),
                new Color(0x39, 0x42, 0x4F)};
        Font tuile = police(dossierPolices, "Roboto-Bold.ttf", Font.BOLD, 24f);
        g.setFont(tuile);
        for (int c = 0; c < 5; c++) {
            float x = x0 + c * (cote + ecart);
            g.setColor(teintes[c]);
            g.fill(new RoundRectangle2D.Float(x, y0, cote, cote, cote * 0.26f, cote * 0.26f));
            g.setColor(Color.WHITE);
            String s = String.valueOf(mot.charAt(c));
            int lt = g.getFontMetrics().stringWidth(s);
            g.drawString(s, x + (cote - lt) / 2f, y0 + cote * 0.68f);
        }

        g.setFont(petit);
        g.setColor(new Color(0x6B, 0x74, 0x84));
        g.drawString("Android  ·  Windows  ·  macOS  ·  Linux", 68, 400);

        g.dispose();
        return image;
    }

    private static void qualite(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static Font police(String dossier, String nom, int style, float taille) {
        File fichier = new File(dossier, nom);
        if (fichier.isFile()) {
            try {
                return Font.createFont(Font.TRUETYPE_FONT, fichier).deriveFont(style, taille);
            } catch (FontFormatException | IOException ignore) {
                // on retombe sur la police systeme
            }
        }
        return new Font(Font.SANS_SERIF, style, Math.round(taille));
    }
}

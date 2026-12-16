import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Genere les icones de lancement de l'app Android (aucune dependance).
 * Usage : java IconeGen.java <dossier-res>
 */
public class IconeGen {

    public static void main(String[] args) throws Exception {
        String res = args.length > 0 ? args[0] : "res";
        int[][] tailles = {
                {48, 48}, {72, 72}, {96, 96}, {144, 144}, {192, 192}
        };
        String[] dossiers = {"mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi"};
        for (int i = 0; i < tailles.length; i++) {
            int taille = tailles[i][0];
            BufferedImage image = dessiner(taille);
            File dossier = new File(res, dossiers[i]);
            dossier.mkdirs();
            ImageIO.write(image, "png", new File(dossier, "ic_launcher.png"));
        }
        System.out.println("icones ecrites dans " + new File(res).getAbsolutePath());
    }

    private static BufferedImage dessiner(int taille) {
        BufferedImage image = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        float marge = taille * 0.055f;
        float rayon = taille * 0.24f;
        RoundRectangle2D fond = new RoundRectangle2D.Float(
                marge, marge, taille - 2 * marge, taille - 2 * marge, rayon, rayon);
        g.setPaint(new GradientPaint(0, 0, new Color(0x5C, 0x92, 0xFA),
                0, taille, new Color(0x2F, 0x5F, 0xD0)));
        g.fill(fond);

        // Trois petites cases en bas, rappel de la grille du jeu.
        float cote = taille * 0.17f;
        float ecart = taille * 0.045f;
        float total = 3 * cote + 2 * ecart;
        float depart = (taille - total) / 2f;
        float bas = taille - marge - taille * 0.21f;
        Color[] couleurs = {new Color(255, 255, 255, 235), new Color(0xE8, 0xA3, 0x3D), new Color(255, 255, 255, 110)};
        for (int i = 0; i < 3; i++) {
            g.setColor(couleurs[i]);
            g.fill(new RoundRectangle2D.Float(depart + i * (cote + ecart), bas, cote, cote,
                    cote * 0.28f, cote * 0.28f));
        }

        String lettre = "W";
        int tailleLettre = (int) (taille * 0.52f);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tailleLettre));
        g.setColor(Color.WHITE);
        int largeur = g.getFontMetrics().stringWidth(lettre);
        int hauteur = g.getFontMetrics().getAscent();
        g.drawString(lettre, (taille - largeur) / 2f, marge + (bas - marge) / 2f + hauteur / 2f - taille * 0.02f);

        g.setStroke(new BasicStroke(Math.max(1f, taille * 0.012f)));
        g.setColor(new Color(255, 255, 255, 40));
        g.draw(fond);
        g.dispose();
        return image;
    }
}

package ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Une case de la grille.
 *
 * <p>Trois états, distingués à la fois par la couleur et par un symbole dans le
 * coin supérieur droit : crochet blanc pour « bien placé », triangle sombre pour
 * « mal placé », rien pour « absent ».</p>
 */
public class Tuile extends JComponent {

    public enum Etat { VIDE, OK, PRESENT, ABSENT }

    private String lettre = "";
    private Etat etat = Etat.VIDE;
    private final int tailleCase;

    public Tuile() {
        this(64);
    }

    public Tuile(int tailleCase) {
        this.tailleCase = tailleCase;
        setPreferredSize(new Dimension(tailleCase, tailleCase));
        setMinimumSize(new Dimension(tailleCase / 2, tailleCase / 2));
        setOpaque(false);
    }

    public void afficher(String lettre, Etat etat) {
        this.lettre = lettre == null ? "" : lettre;
        this.etat = etat == null ? Etat.VIDE : etat;
        repaint();
    }

    public void vider() {
        afficher("", Etat.VIDE);
    }

    public Etat etat() {
        return etat;
    }

    public String lettre() {
        return lettre;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int marge = 1;
        float arc = Math.max(6f, h * 0.14f);

        Color fond;
        Color bord;
        Color texte;
        switch (etat) {
            case OK -> {
                fond = Palette.OK;
                bord = Palette.OK_BORD;
                texte = Color.WHITE;
            }
            case PRESENT -> {
                fond = Palette.PRESENT;
                bord = Palette.PRESENT;
                texte = Palette.PRESENT_TEXTE;
            }
            case ABSENT -> {
                fond = Palette.ABSENT;
                bord = Palette.ABSENT_BORD;
                texte = Palette.ABSENT_TEXTE;
            }
            default -> {
                fond = Palette.VIDE;
                bord = Palette.BORD_VIDE;
                texte = Palette.TEXTE;
            }
        }

        RoundRectangle2D forme = new RoundRectangle2D.Float(
                marge, marge, w - 2f * marge, h - 2f * marge, arc, arc);
        g2.setColor(fond);
        g2.fill(forme);
        g2.setColor(bord);
        g2.setStroke(new BasicStroke(Math.max(1.5f, h / 32f)));
        g2.draw(forme);

        if (!lettre.isEmpty()) {
            int taille = Math.max(12, (int) (h * 0.50));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, taille));
            g2.setColor(texte);
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(lettre)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(lettre, x, y);
        }

        // Petit symbole dans le coin : la couleur seule ne suffit pas à
        // distinguer « bien placé » de « mal placé ».
        if (etat == Etat.OK || etat == Etat.PRESENT) {
            double s = Math.max(5.0, h * 0.095);
            double ecart = Math.max(5.0, h * 0.11);
            double cx = w - ecart - s * 0.5;
            double cy = h - ecart - s * 0.5;
            if (etat == Etat.OK) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(Math.max(1.5f, h / 30f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D crochet = new Path2D.Double();
                crochet.moveTo(cx - s * 0.55, cy - s * 0.05);
                crochet.lineTo(cx - s * 0.12, cy + s * 0.42);
                crochet.lineTo(cx + s * 0.6, cy - s * 0.5);
                g2.draw(crochet);
            } else {
                g2.setColor(Palette.PRESENT_TEXTE);
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(cx, cy - s * 0.55);
                triangle.lineTo(cx + s * 0.65, cy + s * 0.45);
                triangle.lineTo(cx - s * 0.65, cy + s * 0.45);
                triangle.closePath();
                g2.fill(triangle);
            }
        }

        g2.dispose();
    }
}

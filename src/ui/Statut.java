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
import java.awt.geom.RoundRectangle2D;

/**
 * Ligne d'état dessinée comme une pastille arrondie : indice de jeu en gris,
 * message d'alerte en ambre. On la dessine à la main (plutôt qu'avec un
 * {@code Border} sur un {@code JLabel}) parce que Swing peint la bordure
 * <em>après</em> le texte : un fond opaque masquerait le message.
 */
final class Statut extends JComponent {

    private static final int HAUTEUR = 28;
    private static final int RAYON = 12;
    private static final Font POLICE = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private String texte = " ";
    private Color couleurTexte = Palette.TEXTE_DOUX;
    private Color fond = Palette.SURFACE_1;
    private Color contour = Palette.BORDURE;

    Statut() {
        setOpaque(false);
    }

    void setTexte(String texte) {
        this.texte = texte == null || texte.isEmpty() ? " " : texte;
        revalidate();
        repaint();
    }

    void setAlerte(boolean alerte) {
        couleurTexte = alerte ? Palette.PRESENT : Palette.TEXTE_DOUX;
        fond = alerte ? Palette.ALERTE_FOND : Palette.SURFACE_1;
        contour = alerte ? Palette.ALERTE_BORD : Palette.BORDURE;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(POLICE);
        return new Dimension(fm.stringWidth(texte) + 32, HAUTEUR);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(40, HAUTEUR);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, HAUTEUR);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int dispoTotale = getWidth();
        if (dispoTotale <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setFont(POLICE);
        FontMetrics fm = g2.getFontMetrics();
        String affiche = texte;
        int largeur = Math.min(dispoTotale, Math.max(200, fm.stringWidth(affiche) + 36));
        int dispo = largeur - 24;
        if (fm.stringWidth(affiche) > dispo) {
            while (affiche.length() > 3 && fm.stringWidth(affiche + "\u2026") > dispo) {
                affiche = affiche.substring(0, affiche.length() - 1);
            }
            affiche = affiche + "\u2026";
        }
        int xPilule = (dispoTotale - largeur) / 2;

        RoundRectangle2D forme = new RoundRectangle2D.Float(xPilule + 0.5f, 0.5f, largeur - 1f, HAUTEUR - 1f, RAYON, RAYON);
        g2.setColor(fond);
        g2.fill(forme);
        g2.setColor(contour);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(forme);

        g2.setColor(couleurTexte);
        int x = xPilule + Math.max(8, (largeur - fm.stringWidth(affiche)) / 2);
        int y = (HAUTEUR - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(affiche, x, y);
        g2.dispose();
    }
}

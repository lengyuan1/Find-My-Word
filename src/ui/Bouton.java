package ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Bouton plat dessiné à la main : même rendu quelle que soit l'apparence du
 * système (un JButton classique devient blanc et illisible sous Windows), avec
 * trois variantes — principale, secondaire, discrète — et des états survol /
 * appui / désactivé cohérents avec le reste de l'interface.
 */
final class Bouton extends JButton {

    enum Variante { PRINCIPAL, SECONDAIRE, DISCRET }

    private final Variante variante;
    private boolean survol;
    private boolean appuie;

    Bouton(String libelle, Variante variante) {
        super(libelle);
        this.variante = variante;
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        setForeground(Palette.TEXTE);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                survol = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                survol = false;
                appuie = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                appuie = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                appuie = false;
                repaint();
            }
        });
    }

    private Color fond() {
        if (!isEnabled()) {
            return Palette.SURFACE_2;
        }
        Color base = switch (variante) {
            case PRINCIPAL -> Palette.ACCENT;
            case SECONDAIRE -> Palette.SURFACE_3;
            case DISCRET -> new Color(0, 0, 0, 0);
        };
        if (appuie) {
            return melanger(base, Color.BLACK, 0.18f);
        }
        if (survol) {
            return melanger(base, Color.WHITE, variante == Variante.DISCRET ? 0.10f : 0.14f);
        }
        return base;
    }

    private Color bord() {
        if (!isEnabled()) {
            return Palette.BORDURE;
        }
        return switch (variante) {
            case PRINCIPAL -> new Color(255, 255, 255, 60);
            case SECONDAIRE -> survol ? Palette.BORDURE_FORTE : Palette.BORDURE;
            case DISCRET -> new Color(0, 0, 0, 0);
        };
    }

    private Color texte() {
        if (!isEnabled()) {
            return Palette.TEXTE_FAIBLE;
        }
        return switch (variante) {
            case PRINCIPAL -> Color.WHITE;
            case SECONDAIRE -> Palette.TEXTE;
            case DISCRET -> survol ? Palette.TEXTE : Palette.TEXTE_DOUX;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        RoundRectangle2D forme = new RoundRectangle2D.Float(
                0.75f, 0.75f, getWidth() - 1.5f, getHeight() - 1.5f, 14, 14);
        g2.setColor(fond());
        g2.fill(forme);
        Color b = bord();
        if (b.getAlpha() > 0) {
            g2.setColor(b);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(forme);
        }
        g2.dispose();

        setForeground(texte());
        super.paintComponent(g);
    }

    private static Color melanger(Color base, Color autre, float part) {
        int r = (int) (base.getRed() * (1 - part) + autre.getRed() * part);
        int v = (int) (base.getGreen() * (1 - part) + autre.getGreen() * part);
        int b = (int) (base.getBlue() * (1 - part) + autre.getBlue() * part);
        int a = base.getAlpha();
        return new Color(Math.min(255, r), Math.min(255, v), Math.min(255, b), a);
    }
}

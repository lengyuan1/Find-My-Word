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
 * Bouton plat dessiné à la main : même rendu quelle que soit l'apparence
 * (Look &amp; Feel) du système, contrairement à un JButton classique qui devient
 * blanc et illisible sous Windows.
 */
final class Bouton extends JButton {

    private final Color fond;
    private final Color couleurTexte;
    private boolean survol;
    private boolean appuie;

    Bouton(String libelle, Color fond, Color couleurTexte) {
        super(libelle);
        this.fond = fond;
        this.couleurTexte = couleurTexte;
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        setForeground(couleurTexte);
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

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color f;
        if (!isEnabled()) {
            f = assombrir(fond, 0.45f);
        } else if (appuie) {
            f = assombrir(fond, 0.15f);
        } else if (survol) {
            f = eclaircir(fond, 0.16f);
        } else {
            f = fond;
        }

        RoundRectangle2D forme = new RoundRectangle2D.Float(
                0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12);
        g2.setColor(f);
        g2.fill(forme);
        g2.setColor(new Color(255, 255, 255, 55));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(forme);
        g2.dispose();

        setForeground(isEnabled() ? couleurTexte : new Color(0xC8, 0xC8, 0xC8));
        super.paintComponent(g);
    }

    private static Color eclaircir(Color c, float facteur) {
        int r = Math.min(255, (int) (c.getRed() + 255 * facteur));
        int v = Math.min(255, (int) (c.getGreen() + 255 * facteur));
        int b = Math.min(255, (int) (c.getBlue() + 255 * facteur));
        return new Color(r, v, b);
    }

    private static Color assombrir(Color c, float facteur) {
        return new Color(
                (int) (c.getRed() * (1 - facteur)),
                (int) (c.getGreen() * (1 - facteur)),
                (int) (c.getBlue() * (1 - facteur)));
    }
}

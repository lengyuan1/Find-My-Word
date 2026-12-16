package ui;

import javax.swing.JComponent;
import javax.swing.Timer;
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
 * <p>Quatre apparences : vide, en cours de saisie (bordure d'accent), et les
 * trois résultats. Les résultats sont distingués par la couleur ET par un
 * symbole dans le coin, donc jamais par la seule couleur.</p>
 *
 * <p>La révélation se fait par un retournement horizontal (l'échelle en X part
 * de 1, tombe à 0, la couleur change, puis remonte à 1) : c'est ce détail qui
 * donne l'impression d'une application soignée plutôt que d'un exercice.</p>
 */
public class Tuile extends JComponent {

    public enum Etat { VIDE, SAISIE, OK, PRESENT, ABSENT }

    private static final int DUREE_RETOURNEMENT = 220;
    private static final int DUREE_SECOUSSE = 320;

    private String lettre = "";
    private Etat etat = Etat.VIDE;
    private boolean actif;

    private double echelleX = 1.0;
    private double decalageX = 0.0;
    private double decalageY = 0.0;
    private Timer animation;

    public Tuile() {
        this(62);
    }

    public Tuile(int tailleCase) {
        setPreferredSize(new Dimension(tailleCase, tailleCase));
        setMinimumSize(new Dimension(28, 28));
        setOpaque(false);
        setFocusable(false);
    }

    /** Change immédiatement le contenu (saisie au clavier, remise à zéro). */
    public void afficher(String nouvelleLettre, Etat nouvelEtat) {
        stopperAnimation();
        this.lettre = nouvelleLettre == null ? "" : nouvelleLettre;
        this.etat = nouvelEtat == null ? Etat.VIDE : nouvelEtat;
        this.echelleX = 1.0;
        this.decalageX = 0.0;
        this.decalageY = 0.0;
        repaint();
    }

    public void vider() {
        afficher("", Etat.VIDE);
    }

    /** Met la case en avant lorsqu'elle appartient à la ligne en cours de saisie. */
    public void setActif(boolean actif) {
        this.actif = actif;
        repaint();
    }

    /**
     * Révèle le résultat avec un retournement, après un petit délai : les cases
     * d'une même ligne se retournent ainsi l'une après l'autre.
     */
    public void reveler(String nouvelleLettre, Etat nouvelEtat, int delaiMs) {
        stopperAnimation();
        final String l = nouvelleLettre == null ? "" : nouvelleLettre;
        final Etat e = nouvelEtat == null ? Etat.VIDE : nouvelEtat;
        if (delaiMs <= 0) {
            retourner(l, e);
            return;
        }
        Timer attente = new Timer(delaiMs, null);
        attente.setRepeats(false);
        attente.addActionListener(ev -> retourner(l, e));
        animation = attente;
        attente.start();
    }

    private void retourner(String l, Etat e) {
        final long debut = System.currentTimeMillis();
        boolean[] bascule = {false};
        Timer t = new Timer(15, null);
        t.addActionListener(ev -> {
            double p = Math.min(1.0, (System.currentTimeMillis() - debut) / (double) DUREE_RETOURNEMENT);
            echelleX = Math.abs(1.0 - 2.0 * p);
            if (echelleX < 0.06) {
                echelleX = 0.06;
            }
            if (p >= 0.5 && !bascule[0]) {
                bascule[0] = true;
                lettre = l;
                etat = e;
            }
            repaint();
            if (p >= 1.0) {
                echelleX = 1.0;
                lettre = l;
                etat = e;
                ((Timer) ev.getSource()).stop();
                repaint();
            }
        });
        animation = t;
        t.start();
    }

    /** Petit tremblement horizontal, pour un mot refusé. */
    public void secouer() {
        final long debut = System.currentTimeMillis();
        Timer t = new Timer(12, null);
        t.addActionListener(ev -> {
            double p = Math.min(1.0, (System.currentTimeMillis() - debut) / (double) DUREE_SECOUSSE);
            decalageX = Math.sin(p * Math.PI * 6) * 7.0 * (1.0 - p);
            repaint();
            if (p >= 1.0) {
                decalageX = 0.0;
                ((Timer) ev.getSource()).stop();
                repaint();
            }
        });
        stopperAnimation();
        animation = t;
        t.start();
    }

    /**
     * Petit saut vertical, pour fêter la ligne gagnante : la case décolle de
     * quelques pixels, deux fois, en s'amortissant. Rien ne bouge dans la
     * grille (aucune case ne pousse les autres).
     */
    public void sauter(int delaiMs) {
        if (delaiMs <= 0) {
            sauterMaintenant();
            return;
        }
        Timer attente = new Timer(delaiMs, null);
        attente.setRepeats(false);
        attente.addActionListener(ev -> sauterMaintenant());
        stopperAnimation();
        animation = attente;
        attente.start();
    }

    private void sauterMaintenant() {
        final long debut = System.currentTimeMillis();
        final int duree = 460;
        Timer t = new Timer(14, null);
        t.addActionListener(ev -> {
            double p = Math.min(1.0, (System.currentTimeMillis() - debut) / (double) duree);
            // deux bonds amortis : |sin| sur deux périodes, amplitude décroissante
            double amplitude = Math.abs(Math.sin(p * Math.PI * 2)) * 9.0 * (1.0 - p * 0.65);
            decalageY = -amplitude;
            repaint();
            if (p >= 1.0) {
                decalageY = 0.0;
                ((Timer) ev.getSource()).stop();
                repaint();
            }
        });
        stopperAnimation();
        animation = t;
        t.start();
    }

    private void stopperAnimation() {        if (animation != null) {
            animation.stop();
            animation = null;
        }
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
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        if (w <= 2 || h <= 2) {
            g2.dispose();
            return;
        }

        if (echelleX < 0.999 || decalageX != 0.0) {
            g2.translate(decalageX + w / 2.0, 0);
            g2.scale(Math.max(0.02, echelleX), 1.0);
            g2.translate(-w / 2.0, 0);
        }
        if (decalageY != 0.0) {
            g2.translate(0, decalageY);
        }

        Color fond;
        Color bord;
        Color texte;
        float epaisseurBord;
        switch (etat) {
            case OK -> {
                fond = Palette.OK;
                bord = Palette.OK_BORD;
                texte = Color.WHITE;
                epaisseurBord = 1.5f;
            }
            case PRESENT -> {
                fond = Palette.PRESENT;
                bord = Palette.PRESENT;
                texte = Palette.PRESENT_TEXTE;
                epaisseurBord = 1.5f;
            }
            case ABSENT -> {
                fond = Palette.ABSENT;
                bord = Palette.ABSENT_BORD;
                texte = Palette.ABSENT_TEXTE;
                epaisseurBord = 1.5f;
            }
            case SAISIE -> {
                fond = Palette.SURFACE_3;
                bord = Palette.ACCENT_BORD;
                texte = Palette.TEXTE;
                epaisseurBord = 2.0f;
            }
            default -> {
                fond = actif ? new Color(0x20, 0x2A, 0x3A) : Palette.SURFACE_2;
                bord = actif ? Palette.ACCENT_BORD : Palette.BORDURE;
                texte = Palette.TEXTE;
                epaisseurBord = actif ? 2.0f : 1.5f;
            }
        }

        float marge = 1.5f;
        float arc = Math.max(8f, h * 0.16f);
        RoundRectangle2D forme = new RoundRectangle2D.Float(
                marge, marge, w - 2f * marge, h - 2f * marge, arc, arc);
        g2.setColor(fond);
        g2.fill(forme);
        g2.setColor(bord);
        g2.setStroke(new BasicStroke(epaisseurBord));
        g2.draw(forme);

        if (!lettre.isEmpty()) {
            int taille = Math.max(11, (int) (h * 0.46));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, taille));
            g2.setColor(texte);
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(lettre)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(lettre, x, y);
        }

        // Symbole discret dans le coin : repère lisible même sans percevoir la teinte.
        if (etat == Etat.OK || etat == Etat.PRESENT) {
            double s = Math.max(6.0, h * 0.10);
            double margeSymb = Math.max(6.0, h * 0.10);
            double cx = w - margeSymb - s * 0.45;
            double cy = h - margeSymb - s * 0.45;
            if (etat == Etat.OK) {
                g2.setColor(new Color(255, 255, 255, 235));
                g2.setStroke(new BasicStroke(Math.max(1.6f, h / 34f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D crochet = new Path2D.Double();
                crochet.moveTo(cx - s * 0.55, cy - s * 0.05);
                crochet.lineTo(cx - s * 0.12, cy + s * 0.42);
                crochet.lineTo(cx + s * 0.60, cy - s * 0.50);
                g2.draw(crochet);
            } else {
                g2.setColor(new Color(0x24, 0x1A, 0x00, 220));
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(cx, cy - s * 0.55);
                triangle.lineTo(cx + s * 0.62, cy + s * 0.42);
                triangle.lineTo(cx - s * 0.62, cy + s * 0.42);
                triangle.closePath();
                g2.fill(triangle);
            }
        }

        g2.dispose();
    }
}

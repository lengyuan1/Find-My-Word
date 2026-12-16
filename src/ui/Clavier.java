package ui;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clavier virtuel AZERTY dessiné sur mesure.
 *
 * <p>Il sert deux fois : de moyen de saisie pour ceux qui n'aiment pas taper, et
 * de résumé de la partie, puisque chaque touche prend la couleur de la
 * meilleure information connue sur sa lettre. Cliquer sur une touche écrit la
 * lettre dans la ligne courante.</p>
 */
final class Clavier extends JComponent {

    /** Callback vers la fenêtre du jeu. */
    interface Ecoute {
        void surLettre(char c);

        void surEffacer();

        void surEntree();
    }

    private enum Action { LETTRE, EFFACER, ENTREE }

    private record Touche(String libelle, char lettre, Action action, int x, int y, int w, int h) {
    }

    private static final String[] RANGEES = {
            "AZERTYUIOP",
            "QSDFGHJKLM",
            "<WXCVBN>"
    };

    private static final int ESPACE = 6;

    private final Map<Character, Tuile.Etat> etats = new HashMap<>();
    private final List<Touche> touches = new ArrayList<>();
    private Ecoute ecoute;
    private char touchePressee;
    private char toucheSurvolee;

    Clavier() {
        setOpaque(false);
        setFocusable(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Touche t = toucheSous(e.getX(), e.getY());
                if (t == null) {
                    return;
                }
                touchePressee = t.lettre();
                seMettreAJour(t);
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Touche t = toucheSous(e.getX(), e.getY());
                if (t != null && t.lettre() == touchePressee && ecoute != null) {
                    Touche finale = t;
                    seMettreAJour(finale);
                }
                touchePressee = 0;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                toucheSurvolee = 0;
                touchePressee = 0;
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Touche t = toucheSous(e.getX(), e.getY());
                char nouvelle = t == null ? 0 : t.lettre();
                if (nouvelle != toucheSurvolee) {
                    toucheSurvolee = nouvelle;
                    repaint();
                }
            }
        });
    }

    void setEcoute(Ecoute ecoute) {
        this.ecoute = ecoute;
    }

    /** Applique l'état des lettres (le meilleur résultat connu gagne). */
    void appliquerEtats(Map<Character, Tuile.Etat> nouveaux) {
        etats.clear();
        etats.putAll(nouveaux);
        repaint();
    }

    void reinitialiser() {
        etats.clear();
        repaint();
    }

    /**
     * Allume brièvement une touche, même quand la lettre vient du clavier
     * physique : la main voit où le caractère est parti. Le clavier virtuel
     * reste ainsi cohérent avec la grille, quelle que soit la saisie.
     */
    void simulerAppui(char lettre) {
        char l = Character.toUpperCase(lettre);
        if (l < 'A' || l > 'Z') {
            return;
        }
        touchePressee = l;
        repaint();
        final long debut = System.currentTimeMillis();
        Timer t = new Timer(30, null);
        t.addActionListener(ev -> {
            if (System.currentTimeMillis() - debut >= 110) {
                if (touchePressee == l) {
                    touchePressee = 0;
                    repaint();
                }
                ((Timer) ev.getSource()).stop();
            }
        });
        t.start();
    }

    private void seMettreAJour(Touche t) {
        if (ecoute == null || t == null) {
            return;
        }
        switch (t.action()) {
            case LETTRE -> ecoute.surLettre(t.lettre());
            case EFFACER -> ecoute.surEffacer();
            case ENTREE -> ecoute.surEntree();
        }
    }

    private Touche toucheSous(int px, int py) {
        for (Touche t : touches) {
            if (px >= t.x() && px <= t.x() + t.w() && py >= t.y() && py <= t.y() + t.h()) {
                return t;
            }
        }
        return null;
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        int rangees = RANGEES.length;
        int hauteurTouche = Math.max(28, (h - ESPACE * (rangees - 1)) / rangees);
        int largeurBase = Math.max(24, (w - ESPACE * 9) / 10);

        touches.clear();
        for (int r = 0; r < rangees; r++) {
            String rangee = RANGEES[r];
            int y = r * (hauteurTouche + ESPACE);
            int nbLettres = 0;
            for (char c : rangee.toCharArray()) {
                if (c != '<' && c != '>') {
                    nbLettres++;
                }
            }
            boolean actions = rangee.indexOf('<') >= 0 || rangee.indexOf('>') >= 0;
            double units = actions ? nbLettres + 3.0 : nbLettres;
            double largeurLettre = largeurBase;
            double largeurRangee = units * largeurLettre + (units - 1) * ESPACE;
            if (largeurRangee > w) {
                largeurLettre = Math.max(18, (w - (units - 1) * ESPACE) / units);
                largeurRangee = units * largeurLettre + (units - 1) * ESPACE;
            }
            double x = (w - largeurRangee) / 2.0;

            for (char c : rangee.toCharArray()) {
                double largeur = largeurLettre;
                String libelle;
                Action action;
                char lettre;
                if (c == '<') {
                    largeur = largeurLettre * 1.5;
                    libelle = "\u2190";
                    action = Action.EFFACER;
                    lettre = '\u0008';
                } else if (c == '>') {
                    largeur = largeurLettre * 1.5;
                    libelle = "Entr\u00E9e";
                    action = Action.ENTREE;
                    lettre = '\n';
                } else {
                    libelle = String.valueOf(c);
                    action = Action.LETTRE;
                    lettre = c;
                }
                dessinerTouche(g2, libelle, action, x, y, largeur, hauteurTouche, lettre);
                touches.add(new Touche(libelle, lettre, action,
                        (int) Math.round(x), y, (int) Math.round(largeur), hauteurTouche));
                x += largeur + ESPACE;
            }
        }
        g2.dispose();
    }

    private void dessinerTouche(Graphics2D g2, String libelle, Action action,
                                double x, double y, double w, double h, char lettre) {
        Tuile.Etat etat = action == Action.LETTRE ? etats.get(lettre) : null;
        boolean pressee = touchePressee != 0 && touchePressee == lettre;
        boolean survolee = toucheSurvolee != 0 && toucheSurvolee == lettre;

        Color fond;
        Color bord = Palette.BORDURE;
        Color texte;
        if (etat == Tuile.Etat.OK) {
            fond = Palette.OK;
            bord = Palette.OK_BORD;
            texte = Color.WHITE;
        } else if (etat == Tuile.Etat.PRESENT) {
            fond = Palette.PRESENT;
            bord = Palette.PRESENT;
            texte = Palette.PRESENT_TEXTE;
        } else if (etat == Tuile.Etat.ABSENT) {
            fond = Palette.ABSENT;
            bord = Palette.ABSENT_BORD;
            texte = Palette.ABSENT_TEXTE;
        } else if (action == Action.ENTREE) {
            fond = Palette.ACCENT;
            bord = new Color(255, 255, 255, 70);
            texte = Color.WHITE;
        } else {
            fond = pressee ? Palette.ACCENT : (survolee ? Palette.SURFACE_3 : Palette.SURFACE_2);
            texte = pressee ? Color.WHITE : Palette.TEXTE;
        }

        // Sur une touche déjà colorée par un résultat, le survol et l'appui
        // doivent rester perceptibles : liseré clair au survol, fond assombri
        // à l'appui (on ne peut pas changer la teinte, elle porte l'information).
        if (etat != null && (pressee || survolee)) {
            fond = pressee ? assombrir(fond, 0.82f) : fond.brighter();
            bord = new Color(255, 255, 255, pressee ? 150 : 96);
        } else if (etat == null && survolee && !pressee) {
            bord = new Color(255, 255, 255, 70);
        }

        RoundRectangle2D forme = new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, 9, 9);
        g2.setColor(fond);
        g2.fill(forme);
        g2.setColor(bord);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(forme);

        boolean petit = libelle.length() > 1;
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, (int) Math.max(12, h * (petit ? 0.28 : 0.38))));
        g2.setColor(texte);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (int) Math.round(x + (w - fm.stringWidth(libelle)) / 2.0);
        int ty = (int) Math.round(y + (h - fm.getHeight()) / 2.0 + fm.getAscent());
        g2.drawString(libelle, tx, ty);
    }

    private static Color assombrir(Color c, float facteur) {
        return new Color(Math.round(c.getRed() * facteur),
                Math.round(c.getGreen() * facteur),
                Math.round(c.getBlue() * facteur));
    }
}

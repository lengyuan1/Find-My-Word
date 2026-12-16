package ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Écran de fin de partie.
 *
 * <p>C'est la récompense du joueur : la carte récapitule le résultat (mot,
 * essais, chrono), montre les statistiques conservées d'une partie à l'autre et
 * la répartition des victoires, puis propose trois actions claires — rejouer,
 * copier le résultat, fermer.</p>
 */
final class DialogFin extends JDialog {

    private final Historique historique;
    private boolean rejouer;

    private DialogFin(Window hote, boolean gagne, String mot, int essais, int essaisMax,
                      long secondes, String resume, Historique historique) {
        super(hote, ModalityType.APPLICATION_MODAL);
        this.historique = historique;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        final boolean victoire = gagne;
        JPanel carte = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D ombre = new RoundRectangle2D.Float(
                        3, 5, getWidth() - 6, getHeight() - 6, 26, 26);
                g2.setColor(new Color(0, 0, 0, 90));
                g2.fill(ombre);
                RoundRectangle2D r = new RoundRectangle2D.Float(
                        1, 1, getWidth() - 2, getHeight() - 4, 24, 24);
                java.awt.GradientPaint degrade = new java.awt.GradientPaint(
                        0, 0, Palette.SURFACE_1,
                        0, getHeight(), new Color(0x11, 0x15, 0x1B));
                g2.setPaint(degrade);
                g2.fill(r);
                g2.setColor(victoire ? Palette.OK_BORD : new Color(0x5A, 0x2A, 0x2A));
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(r);
                g2.dispose();
            }
        };
        carte.setOpaque(false);
        carte.setBorder(BorderFactory.createEmptyBorder(26, 28, 20, 28));

        // En-tête -------------------------------------------------------------
        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));

        JLabel titre = new JLabel(gagne ? "BRAVO !" : "DOMMAGE", SwingConstants.CENTER);
        titre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        titre.setForeground(gagne ? Color.WHITE : new Color(0xFF, 0xB4, 0xB0));
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        String sousTitre = gagne
                ? "Trouvé en " + essais + " essai" + (essais > 1 ? "s" : "")
                        + " \u00B7 " + formater(secondes)
                : "Le mot secret \u00E9tait";
        JLabel sous = new JLabel(sousTitre, SwingConstants.CENTER);
        sous.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        sous.setForeground(Palette.TEXTE_DOUX);
        sous.setAlignmentX(Component.CENTER_ALIGNMENT);

        haut.add(titre);
        haut.add(Box.createVerticalStrut(5));
        haut.add(sous);
        haut.add(Box.createVerticalStrut(16));

        JPanel motPanel = new JPanel(new GridLayout(1, 5, 7, 0));
        motPanel.setOpaque(false);
        for (int i = 0; i < 5; i++) {
            Tuile t = new Tuile(48);
            // Le mot secret est une reponse revelee, pas une saisie en cours :
            // il garde donc le style « valide » dans les deux issues.
            t.afficher(String.valueOf(mot.charAt(i)), Tuile.Etat.OK);
            motPanel.add(t);
        }
        motPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        motPanel.setMaximumSize(new Dimension(5 * 48 + 4 * 7, 48));
        motPanel.setPreferredSize(new Dimension(5 * 48 + 4 * 7, 48));
        haut.add(motPanel);
        haut.add(Box.createVerticalStrut(22));

        // Chiffres clés -------------------------------------------------------
        JPanel chiffres = new JPanel(new GridLayout(1, 3, 8, 0));
        chiffres.setOpaque(false);
        chiffres.add(new Bloc(String.valueOf(historique.parties()), "Parties"));
        chiffres.add(new Bloc(historique.pourcentageVictoires() + " %", "Victoires"));
        chiffres.add(new Bloc(String.valueOf(historique.serie()), "S\u00E9rie en cours"));
        chiffres.setAlignmentX(Component.CENTER_ALIGNMENT);
        chiffres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        haut.add(chiffres);
        haut.add(Box.createVerticalStrut(16));

        JLabel titreRepartition = new JLabel("R\u00E9partition des victoires");
        titreRepartition.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        titreRepartition.setForeground(Palette.TEXTE_FAIBLE);
        titreRepartition.setAlignmentX(Component.CENTER_ALIGNMENT);
        haut.add(titreRepartition);
        haut.add(Box.createVerticalStrut(8));

        Repartition graphe = new Repartition(historique, gagne ? essais : -1);
        graphe.setAlignmentX(Component.CENTER_ALIGNMENT);
        graphe.setPreferredSize(new Dimension(360, 6 * 20 + 4));
        graphe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6 * 20 + 4));
        haut.add(graphe);

        carte.add(haut, BorderLayout.CENTER);

        // Actions -------------------------------------------------------------
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        Bouton rejouerBtn = new Bouton("Rejouer", Bouton.Variante.PRINCIPAL);
        Bouton copierBtn = new Bouton("Copier", Bouton.Variante.SECONDAIRE);
        Bouton fermerBtn = new Bouton("Fermer", Bouton.Variante.DISCRET);

        rejouerBtn.addActionListener(e -> {
            rejouer = true;
            dispose();
        });
        copierBtn.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new StringSelection(resume), null);
                copierBtn.setText("Copi\u00E9 !");
                copierBtn.setEnabled(false);
            } catch (RuntimeException ex) {
                copierBtn.setText("Copie impossible");
            }
        });
        fermerBtn.addActionListener(e -> dispose());

        actions.add(rejouerBtn);
        actions.add(copierBtn);
        actions.add(fermerBtn);
        carte.add(actions, BorderLayout.SOUTH);

        // Largeur fixe pour une carte bien proportionnée, hauteur calculée
        // une fois tout le contenu en place.
        Dimension pref = carte.getPreferredSize();
        carte.setPreferredSize(new Dimension(440, pref.height));

        // Voile modal : la fenêtre de jeu reste visible mais s'assombrit, la
        // carte de fin se détache au centre. Sans ce voile, la dernière ligne
        // de cases dépassait derrière la carte, ce qui ressemblait à un bug.
        JPanel voile = new JPanel(new java.awt.GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(8, 10, 14, 170));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        voile.setOpaque(false);
        voile.add(carte);
        voile.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (!carte.getBounds().contains(e.getPoint())) {
                    dispose();
                }
            }
        });

        setContentPane(voile);
        getRootPane().registerKeyboardAction((ActionEvent e) -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(rejouerBtn);
        if (hote != null) {
            setBounds(hote.getBounds());
        } else {
            pack();
            setLocationRelativeTo(null);
        }
        validate();
    }

    /** Petit bloc « valeur + libellé ». */
    private static final class Bloc extends JPanel {
        Bloc(String valeur, String libelle) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
            JLabel v = new JLabel(valeur, SwingConstants.CENTER);
            v.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
            v.setForeground(Palette.TEXTE);
            v.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel l = new JLabel(libelle, SwingConstants.CENTER);
            l.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            l.setForeground(Palette.TEXTE_FAIBLE);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(v);
            add(Box.createVerticalStrut(2));
            add(l);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Palette.SURFACE_2);
            g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Histogramme des victoires selon le nombre d'essais. */
    private static final class Repartition extends JComponent {

        private final Historique historique;
        private final int essaiCourant;

        private float progression;

        Repartition(Historique historique, int essaiCourant) {
            this.historique = historique;
            this.essaiCourant = essaiCourant;
            setOpaque(false);
        }

        /** Les barres poussent à l'ouverture : l'écran de fin se « remplit ». */
        @Override
        public void addNotify() {
            super.addNotify();
            final long debut = System.currentTimeMillis();
            javax.swing.Timer t = new javax.swing.Timer(16, null);
            t.addActionListener(ev -> {
                double p = Math.min(1.0, (System.currentTimeMillis() - debut) / 520.0);
                progression = (float) (1.0 - Math.pow(1.0 - p, 3));
                repaint();
                if (p >= 1.0) {
                    ((javax.swing.Timer) ev.getSource()).stop();
                }
            });
            t.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int hauteurLigne = 20;
            int max = historique.maximumRepartition();
            int largeurEtiquette = 22;
            int largeurValeur = 30;
            int largeurUtile = Math.max(40, getWidth() - largeurEtiquette - largeurValeur - 8);

            for (int i = 1; i <= 6; i++) {
                int y = (i - 1) * hauteurLigne;
                boolean courant = i == essaiCourant;
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                g2.setColor(courant ? Palette.TEXTE : Palette.TEXTE_DOUX);
                g2.drawString(String.valueOf(i), 2, y + 15);

                double part = historique.repartition(i) / (double) max;
                int valeur = historique.repartition(i);
                if (valeur > 0) {
                    int largeur = (int) Math.round(Math.max(6, part * largeurUtile * progression));
                    RoundRectangle2D barre = new RoundRectangle2D.Float(
                            largeurEtiquette, y + 4, largeur, hauteurLigne - 9, 7, 7);
                    g2.setColor(courant ? Palette.ACCENT : Palette.SURFACE_3);
                    g2.fill(barre);
                }

                g2.setColor(Palette.TEXTE_DOUX);
                g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
                FontMetrics fm = g2.getFontMetrics();
                String v = String.valueOf(historique.repartition(i));
                g2.drawString(v, getWidth() - fm.stringWidth(v) - 2, y + 14);
            }
            g2.dispose();
        }
    }

    private static String formater(long secondes) {
        long m = secondes / 60;
        long s = secondes % 60;
        return m > 0 ? m + " min " + s + " s" : s + " s";
    }

    /**
     * Affiche le bilan de fin de partie.
     *
     * @return {@code true} si le joueur a choisi de rejouer.
     */
    static boolean afficher(Window hote, boolean gagne, String mot, int essais, int essaisMax,
                            long secondes, String resume, Historique historique) {
        DialogFin d = new DialogFin(hote, gagne, mot, essais, essaisMax, secondes, resume, historique);
        d.setVisible(true);
        d.dispose();
        return d.rejouer;
    }
}

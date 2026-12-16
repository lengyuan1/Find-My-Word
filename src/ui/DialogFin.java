package ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
 * Fenêtre de fin de partie : plus grande, plus lisible, avec de vraies actions
 * (rejouer, copier le résultat, fermer) au lieu d'une boîte de dialogue système
 * grise et minuscule.
 */
final class DialogFin extends JDialog {

    private boolean rejouer;

    private DialogFin(Window hote, boolean gagne, String mot, int essais, int essaisMax,
                      long secondes, String resume) {
        super(hote, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        final boolean victoire = gagne;
        JPanel carte = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D r = new RoundRectangle2D.Float(
                        1, 1, getWidth() - 2, getHeight() - 2, 22, 22);
                g2.setColor(Palette.CARTE);
                g2.fill(r);
                g2.setColor(victoire ? Palette.OK : new Color(0xB4, 0x3A, 0x3A));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(r);
                g2.dispose();
            }
        };
        carte.setOpaque(false);
        carte.setBorder(BorderFactory.createEmptyBorder(24, 26, 18, 26));

        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));

        JLabel titre = new JLabel(gagne ? "BRAVO !" : "PERDU", SwingConstants.CENTER);
        titre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
        titre.setForeground(gagne ? new Color(0x86, 0xB6, 0xFF) : new Color(0xFF, 0x8B, 0x8B));
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sous = new JLabel(
                gagne
                        ? "Trouvé en " + essais + " essai" + (essais > 1 ? "s" : "")
                                + " / " + essaisMax + " · " + formater(secondes)
                        : "Le mot secret était",
                SwingConstants.CENTER);
        sous.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        sous.setForeground(Palette.TEXTE_DOUX);
        sous.setAlignmentX(Component.CENTER_ALIGNMENT);

        haut.add(titre);
        haut.add(Box.createVerticalStrut(6));
        haut.add(sous);
        haut.add(Box.createVerticalStrut(20));

        if (gagne) {
            JPanel motPanel = new JPanel(new GridLayout(1, 5, 8, 0));
            motPanel.setOpaque(false);
            for (int i = 0; i < 5; i++) {
                Tuile t = new Tuile(50);
                t.afficher(String.valueOf(mot.charAt(i)), Tuile.Etat.OK);
                motPanel.add(t);
            }
            motPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            motPanel.setMaximumSize(new Dimension(5 * 50 + 4 * 8, 50));
            motPanel.setPreferredSize(new Dimension(5 * 50 + 4 * 8, 50));
            haut.add(motPanel);
        } else {
            JLabel motLabel = new JLabel(mot, SwingConstants.CENTER);
            motLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 42));
            motLabel.setForeground(Color.WHITE);
            motLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            haut.add(motLabel);
        }

        carte.add(haut, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(22, 0, 0, 0));

        Bouton rejouerBtn = new Bouton("Rejouer", Palette.OK, Color.WHITE);
        Bouton copierBtn = new Bouton("Copier", Palette.BOUTON, Palette.TEXTE);
        Bouton fermerBtn = new Bouton("Fermer", Palette.BOUTON, Palette.TEXTE);

        rejouerBtn.addActionListener(e -> {
            rejouer = true;
            dispose();
        });
        copierBtn.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new StringSelection(resume), null);
                copierBtn.setText("Copié !");
                copierBtn.setEnabled(false);
            } catch (RuntimeException ex) {
                // Presse-papiers indisponible (session verrouillée, etc.) :
                // on le dit, et on laisse le bouton utilisable.
                copierBtn.setText("Copie impossible");
            }
        });
        fermerBtn.addActionListener(e -> dispose());

        actions.add(rejouerBtn);
        actions.add(copierBtn);
        actions.add(fermerBtn);
        carte.add(actions, BorderLayout.SOUTH);

        setContentPane(carte);
        getRootPane().registerKeyboardAction((ActionEvent e) -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(rejouerBtn);
        pack();
        setLocationRelativeTo(hote);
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
                            long secondes, String resume) {
        DialogFin d = new DialogFin(hote, gagne, mot, essais, essaisMax, secondes, resume);
        d.setVisible(true);
        d.dispose();
        return d.rejouer;
    }
}

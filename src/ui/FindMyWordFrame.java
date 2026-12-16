package ui;

import modele.JsonWordRepository;
import modele.Word;
import modele.WordRepository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Version fenêtrée du jeu : 6 essais, 5 lettres, cases colorées comme dans Wordle.
 *
 * <p>Règles conservées de la version console : un mot de 5 lettres, et
 * interdiction de proposer deux fois la même lettre dans un même essai.</p>
 */
public class FindMyWordFrame extends JFrame {

    private static final Color FOND = new Color(0x12, 0x12, 0x13);
    private static final Color VIDE = new Color(0x2A, 0x2A, 0x2C);
    private static final Color OK = new Color(0x6A, 0xAA, 0x64);
    private static final Color PRESENT = new Color(0xC9, 0xB4, 0x58);
    private static final Color ABSENT = new Color(0x78, 0x7C, 0x7E);
    private static final Color TEXTE = new Color(0xF2, 0xF2, 0xF2);
    private static final int ESSAIS_MAX = 6;
    private static final String FICHIER_MOTS = "mots_fr_5_lettres_equilibres_1000.json";

    private final JLabel[][] tuiles = new JLabel[ESSAIS_MAX][5];
    private final JLabel statut = new JLabel(" ");
    private final JTextField champ = new JTextField();
    private final JButton valider = new JButton("Valider");
    private final JButton nouvelle = new JButton("Nouvelle partie");

    private WordRepository depot;
    private Word motSecret;
    private int essaisUtilises;
    private int ligneCourante;
    private long debutPartie;
    private boolean partieFinie;

    public FindMyWordFrame() {
        super("Find My Word");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(440, 640));
        JPanel racine = new JPanel(new BorderLayout(0, 12));
        racine.setBackground(FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        racine.add(entete(), BorderLayout.NORTH);
        racine.add(grille(), BorderLayout.CENTER);
        racine.add(bas(), BorderLayout.SOUTH);
        setContentPane(racine);
        setLocationRelativeTo(null);
        nouvellePartie();
        pack();
    }

    private JPanel entete() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel titre = new JLabel("FIND MY WORD", SwingConstants.CENTER);
        titre.setForeground(TEXTE);
        titre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        titre.setAlignmentX(0.5f);
        JLabel sous = new JLabel("Devine le mot de 5 lettres en 6 essais", SwingConstants.CENTER);
        sous.setForeground(new Color(0x9A, 0x9A, 0x9A));
        sous.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        sous.setAlignmentX(0.5f);
        p.add(titre);
        p.add(Box.createVerticalStrut(4));
        p.add(sous);
        return p;
    }

    private JPanel grille() {
        JPanel p = new JPanel(new GridLayout(ESSAIS_MAX, 5, 6, 6));
        p.setBackground(FOND);
        for (int l = 0; l < ESSAIS_MAX; l++) {
            for (int c = 0; c < 5; c++) {
                JLabel t = new JLabel("", SwingConstants.CENTER);
                t.setOpaque(true);
                t.setBackground(VIDE);
                t.setForeground(TEXTE);
                t.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
                t.setBorder(BorderFactory.createLineBorder(new Color(0x3A, 0x3A, 0x3C), 2));
                t.setPreferredSize(new Dimension(60, 60));
                tuiles[l][c] = t;
                p.add(t);
            }
        }
        return p;
    }

    private JPanel bas() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        statut.setForeground(TEXTE);
        statut.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        statut.setAlignmentX(0.5f);
        statut.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(statut);
        p.add(Box.createVerticalStrut(10));

        ((AbstractDocument) champ.getDocument()).setDocumentFilter(new FiltreLettres());
        champ.setHorizontalAlignment(SwingConstants.CENTER);
        champ.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        champ.setBackground(new Color(0x1E, 0x1E, 0x20));
        champ.setForeground(TEXTE);
        champ.setCaretColor(TEXTE);
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x4A, 0x4A, 0x4E), 2),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        champ.addActionListener(e -> validerEssai());
        p.add(champ);
        p.add(Box.createVerticalStrut(10));

        JPanel boutons = new JPanel(new GridLayout(1, 2, 8, 0));
        boutons.setOpaque(false);
        styliser(valider, OK);
        styliser(nouvelle, new Color(0x3A, 0x3A, 0x3C));
        valider.addActionListener(e -> validerEssai());
        nouvelle.addActionListener(e -> nouvellePartie());
        boutons.add(valider);
        boutons.add(nouvelle);
        boutons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(boutons);
        return p;
    }

    private void styliser(JButton b, Color fond) {
        b.setBackground(fond);
        b.setForeground(Color.WHITE);
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
    }

    private void nouvellePartie() {
        try {
            if (depot == null) {
                depot = new JsonWordRepository(FICHIER_MOTS);
            }
            motSecret = depot.getWord();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de charger le dictionnaire :\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        essaisUtilises = 0;
        ligneCourante = 0;
        partieFinie = false;
        debutPartie = System.currentTimeMillis();
        champ.setText("");
        champ.setEnabled(true);
        valider.setEnabled(true);
        for (JLabel[] ligne : tuiles) {
            for (JLabel t : ligne) {
                t.setText("");
                t.setBackground(VIDE);
                t.setBorder(BorderFactory.createLineBorder(new Color(0x3A, 0x3A, 0x3C), 2));
            }
        }
        setStatut("Essais restants : " + ESSAIS_MAX);
        SwingUtilities.invokeLater(champ::requestFocusInWindow);
    }

    private void validerEssai() {
        if (partieFinie) {
            return;
        }
        String saisie = normaliser(champ.getText());
        if (saisie.length() != 5) {
            setStatut("Il faut exactement 5 lettres (" + saisie.length() + " pour l'instant).");
            return;
        }
        if (aLettresEnDouble(saisie)) {
            setStatut("Lettre en double refusée : chaque lettre doit être unique dans un essai.");
            return;
        }
        Word proposition = new Word(saisie);
        String[] resultat = proposition.compareWith(motSecret);
        for (int c = 0; c < 5; c++) {
            JLabel t = tuiles[ligneCourante][c];
            t.setText(String.valueOf(saisie.charAt(c)));
            t.setBackground(couleur(resultat[c]));
            t.setBorder(BorderFactory.createLineBorder(couleur(resultat[c]), 2));
        }
        essaisUtilises++;
        ligneCourante++;
        champ.setText("");

        if (saisie.equals(motSecret.getValue())) {
            partieFinie = true;
            terminer(true);
        } else if (essaisUtilises >= ESSAIS_MAX) {
            partieFinie = true;
            terminer(false);
        } else {
            setStatut("Essais restants : " + (ESSAIS_MAX - essaisUtilises));
        }
    }

    private void terminer(boolean gagne) {
        champ.setEnabled(false);
        valider.setEnabled(false);
        long secondes = Math.max(0, (System.currentTimeMillis() - debutPartie) / 1000);
        if (gagne) {
            setStatut("Bravo ! Trouvé en " + essaisUtilises + " essai(s) et " + secondes + " s.");
            JOptionPane.showMessageDialog(this,
                    "BRAVO !\n\nMot : " + motSecret.getValue()
                            + "\nEssais : " + essaisUtilises + " / " + ESSAIS_MAX
                            + "\nTemps : " + secondes + " secondes",
                    "Gagné", JOptionPane.INFORMATION_MESSAGE);
        } else {
            setStatut("Perdu. Le mot était : " + motSecret.getValue());
            JOptionPane.showMessageDialog(this,
                    "PERDU !\n\nLe mot secret était : " + motSecret.getValue()
                            + "\n\nClique sur « Nouvelle partie » pour réessayer.",
                    "Perdu", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Affiche un message qui revient a la ligne au lieu d'etre coupe. */
    private void setStatut(String texte) {
        String sur = texte.replace("&", "&amp;").replace("<", "&lt;");
        statut.setText("<html><div style='text-align:center; width:380px'>" + sur + "</div></html>");
    }

    private Color couleur(String etat) {
        if (etat == null) {
            return ABSENT;
        }
        return switch (etat) {
            case "OK" -> OK;
            case "PRESENT" -> PRESENT;
            default -> ABSENT;
        };
    }

    /** Retire les accents et ne garde que A-Z, en majuscules. */
    static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String sansAccent = Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        StringBuilder out = new StringBuilder();
        for (char c : sansAccent.toUpperCase(Locale.FRENCH).toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                out.append(c);
            }
        }
        return out.toString();
    }

    static boolean aLettresEnDouble(String mot) {
        for (int i = 0; i < mot.length(); i++) {
            for (int j = i + 1; j < mot.length(); j++) {
                if (mot.charAt(i) == mot.charAt(j)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** N'accepte que des lettres dans le champ de saisie. */
    private static final class FiltreLettres extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String texte, AttributeSet attrs)
                throws BadLocationException {
            remplacer(fb, offset, 0, texte);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int longueur, String texte, AttributeSet attrs)
                throws BadLocationException {
            remplacer(fb, offset, longueur, texte);
        }

        private void remplacer(FilterBypass fb, int offset, int longueur, String texte)
                throws BadLocationException {
            String propre = normaliser(texte);
            // Une suppression (texte vide) doit toujours passer,
            // sinon le champ ne peut plus etre efface apres un essai.
            if (texte != null && !texte.isEmpty() && propre.isEmpty()) {
                return;
            }
            int apres = fb.getDocument().getLength() - longueur + propre.length();
            if (apres > 5) {
                return;
            }
            fb.replace(offset, longueur, propre, null);
        }
    }

    /** Petit lanceur autonome : {@code java -cp ... ui.FindMyWordFrame}. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FindMyWordFrame().setVisible(true));
    }

    /** Utilisé par {@link jeu.Main} pour savoir si un affichage est disponible. */
    public static boolean affichageDisponible() {
        return !java.awt.GraphicsEnvironment.isHeadless();
    }
}

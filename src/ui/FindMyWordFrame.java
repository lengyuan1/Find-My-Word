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
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Version fenêtrée du jeu : 6 essais, 5 lettres, cases colorées comme dans Wordle.
 *
 * <p>Règles conservées de la version console : un mot de 5 lettres, et
 * interdiction de proposer deux fois la même lettre dans un même essai.</p>
 *
 * <p>Les états sont distingués par la couleur <em>et</em> par un symbole
 * (crochet / triangle) pour rester lisibles même quand les couleurs se
 * ressemblent.</p>
 */
public class FindMyWordFrame extends JFrame {

    private static final int ESSAIS_MAX = 6;
    private static final String FICHIER_MOTS = "mots_fr_5_lettres_equilibres_1000.json";
    private static final int TAILLE_CASE = 64;

    private final Tuile[][] tuiles = new Tuile[ESSAIS_MAX][5];
    private final JLabel statut = new JLabel(" ");
    private final JLabel essaisRestants = new JLabel(" ");
    private final JTextField champ = new JTextField();
    private final Bouton valider = new Bouton("Valider", Palette.OK, Color.WHITE);
    private final Bouton nouvelle = new Bouton("Nouvelle partie", Palette.BOUTON, Palette.TEXTE);

    private WordRepository depot;
    private Word motSecret;
    private int essaisUtilises;
    private int ligneCourante;
    private long debutPartie;
    private boolean partieFinie;
    private final List<String> historique = new ArrayList<>();
    private java.awt.KeyEventDispatcher clavierGlobal;

    public FindMyWordFrame() {
        super("Find My Word");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel racine = new JPanel(new BorderLayout(0, 14));
        racine.setBackground(Palette.FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        racine.add(entete(), BorderLayout.NORTH);
        racine.add(grille(), BorderLayout.CENTER);
        racine.add(bas(), BorderLayout.SOUTH);
        setContentPane(racine);
        setMinimumSize(new Dimension(420, 680));
        installerClavier();
        nouvellePartie();
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Permet de taper directement, même si le champ de saisie n'a pas le focus
     * (par exemple après avoir cliqué sur « Nouvelle partie »).
     */
    private void installerClavier() {
        clavierGlobal = e -> {
            if (partieFinie || !champ.isEnabled() || champ.isFocusOwner()) {
                return false;
            }
            if (e.getID() == java.awt.event.KeyEvent.KEY_PRESSED
                    && e.getKeyCode() == java.awt.event.KeyEvent.VK_BACK_SPACE) {
                String actuel = champ.getText();
                if (actuel.isEmpty()) {
                    return false;
                }
                champ.requestFocusInWindow();
                champ.setText(actuel.substring(0, actuel.length() - 1));
                return true;
            }
            if (e.getID() != java.awt.event.KeyEvent.KEY_TYPED) {
                return false;
            }
            String propre = normaliser(String.valueOf(e.getKeyChar()));
            if (propre.isEmpty()) {
                return false;
            }
            champ.requestFocusInWindow();
            champ.setText(champ.getText() + propre);
            return true;
        };
        java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(clavierGlobal);
        // Sans ce retrait, le dispatcher garde la fenêtre en vie et peut
        // intercepter les frappes d'une autre fenêtre.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
                        .removeKeyEventDispatcher(clavierGlobal);
                clavierGlobal = null;
            }
        });
        installerFocusAuClic(getContentPane());
    }

    /** Cliquer n'importe où (hors boutons/champ) rend la main au champ de saisie. */
    private void installerFocusAuClic(java.awt.Container conteneur) {
        for (java.awt.Component c : conteneur.getComponents()) {
            if (c instanceof Bouton || c instanceof JTextField) {
                continue;
            }
            c.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (!partieFinie && champ.isEnabled()) {
                        champ.requestFocusInWindow();
                    }
                }
            });
            if (c instanceof java.awt.Container) {
                installerFocusAuClic((java.awt.Container) c);
            }
        }
    }

    private JPanel entete() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel titre = new JLabel("FIND MY WORD", SwingConstants.CENTER);
        titre.setForeground(Palette.TEXTE);
        titre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 27));
        titre.setAlignmentX(0.5f);
        JLabel sous = new JLabel("Devine le mot de 5 lettres en 6 essais", SwingConstants.CENTER);
        sous.setForeground(Palette.TEXTE_DOUX);
        sous.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        sous.setAlignmentX(0.5f);
        p.add(titre);
        p.add(Box.createVerticalStrut(5));
        p.add(sous);
        p.add(Box.createVerticalStrut(14));
        p.add(legende());
        return p;
    }

    /** Légende des trois états : la couleur + le symbole, en petit. */
    private JPanel legende() {
        JPanel ligne = new JPanel(new GridLayout(1, 3, 6, 0));
        ligne.setOpaque(false);
        ligne.setAlignmentX(0.5f);
        ligne.add(entreeLegende("A", Tuile.Etat.OK, "bien placé"));
        ligne.add(entreeLegende("B", Tuile.Etat.PRESENT, "mal placé"));
        ligne.add(entreeLegende("C", Tuile.Etat.ABSENT, "absent"));
        JPanel conteneur = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        conteneur.setOpaque(false);
        conteneur.setAlignmentX(0.5f);
        conteneur.add(ligne);
        return conteneur;
    }

    private JPanel entreeLegende(String lettre, Tuile.Etat etat, String texte) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);
        Tuile t = new Tuile(26);
        t.afficher(lettre, etat);
        JLabel l = new JLabel(texte);
        l.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        l.setForeground(Palette.TEXTE_DOUX);
        p.add(t);
        p.add(l);
        return p;
    }

    private JPanel grille() {
        JPanel centre = new JPanel(new BorderLayout());
        centre.setOpaque(false);
        JPanel p = new JPanel(new GridLayout(ESSAIS_MAX, 5, 8, 8));
        p.setBackground(Palette.FOND);
        for (int l = 0; l < ESSAIS_MAX; l++) {
            for (int c = 0; c < 5; c++) {
                Tuile t = new Tuile(TAILLE_CASE);
                tuiles[l][c] = t;
                p.add(t);
            }
        }
        JPanel enveloppe = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        enveloppe.setBackground(Palette.FOND);
        enveloppe.add(p);
        centre.add(enveloppe, BorderLayout.CENTER);
        return centre;
    }

    private JPanel bas() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        essaisRestants.setForeground(Palette.TEXTE);
        essaisRestants.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        essaisRestants.setAlignmentX(0.5f);

        statut.setForeground(Palette.TEXTE_DOUX);
        statut.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        statut.setAlignmentX(0.5f);
        statut.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel infos = new JPanel();
        infos.setOpaque(false);
        infos.setLayout(new BoxLayout(infos, BoxLayout.Y_AXIS));
        essaisRestants.setAlignmentX(0.5f);
        statut.setAlignmentX(0.5f);
        infos.add(essaisRestants);
        infos.add(Box.createVerticalStrut(4));
        infos.add(statut);
        p.add(infos);
        p.add(Box.createVerticalStrut(12));

        ((AbstractDocument) champ.getDocument()).setDocumentFilter(new FiltreLettres());
        champ.setHorizontalAlignment(SwingConstants.CENTER);
        champ.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        champ.setBackground(Palette.CARTE);
        champ.setForeground(Palette.TEXTE);
        champ.setCaretColor(Palette.TEXTE);
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Palette.BORD_VIDE, 2),
                BorderFactory.createEmptyBorder(9, 8, 9, 8)));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        champ.addActionListener(e -> validerEssai());
        p.add(champ);
        p.add(Box.createVerticalStrut(10));

        JPanel boutons = new JPanel(new GridLayout(1, 2, 10, 0));
        boutons.setOpaque(false);
        valider.setFocusable(false);
        nouvelle.setFocusable(false);
        valider.addActionListener(e -> validerEssai());
        nouvelle.addActionListener(e -> {
            nouvellePartie();
            champ.requestFocusInWindow();
        });
        boutons.add(valider);
        boutons.add(nouvelle);
        boutons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        p.add(boutons);
        return p;
    }

    private void nouvellePartie() {
        try {
            if (depot == null) {
                depot = new JsonWordRepository(FICHIER_MOTS);
            }
            motSecret = depot.getWord();
        } catch (RuntimeException e) {
            // Sans dictionnaire il n'y a pas de partie possible : on bloque la
            // saisie au lieu de laisser un motSecret null provoquer un plantage.
            partieFinie = true;
            motSecret = null;
            champ.setEnabled(false);
            valider.setEnabled(false);
            essaisRestants.setText("Dictionnaire indisponible");
            setStatut("Impossible de charger le dictionnaire.");
            JOptionPane.showMessageDialog(this,
                    "Impossible de charger le dictionnaire :\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        essaisUtilises = 0;
        ligneCourante = 0;
        partieFinie = false;
        historique.clear();
        debutPartie = System.currentTimeMillis();
        champ.setText("");
        champ.setEnabled(true);
        valider.setEnabled(true);
        for (Tuile[] ligne : tuiles) {
            for (Tuile t : ligne) {
                t.vider();
            }
        }
        essaisRestants.setText("Essais restants : " + ESSAIS_MAX);
        setStatut("Chaque lettre ne peut apparaître qu'une seule fois par essai.");
        SwingUtilities.invokeLater(champ::requestFocusInWindow);
    }

    private void validerEssai() {
        if (partieFinie || motSecret == null) {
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
        StringBuilder resumeLigne = new StringBuilder();
        for (int c = 0; c < 5; c++) {
            Tuile t = tuiles[ligneCourante][c];
            String etat = resultat[c] == null ? "ABSENT" : resultat[c];
            t.afficher(String.valueOf(saisie.charAt(c)), versEtat(etat));
            resumeLigne.append(switch (etat) {
                case "OK" -> "\uD83D\uDFE6";      // bleu
                case "PRESENT" -> "\uD83D\uDFE7"; // orange
                default -> "\u2B1C";              // blanc
            });
        }
        historique.add(resumeLigne.toString());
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
            essaisRestants.setText("Essais restants : " + (ESSAIS_MAX - essaisUtilises));
            setStatut("À toi de jouer.");
        }
    }

    private Tuile.Etat versEtat(String etat) {
        return switch (etat) {
            case "OK" -> Tuile.Etat.OK;
            case "PRESENT" -> Tuile.Etat.PRESENT;
            default -> Tuile.Etat.ABSENT;
        };
    }

    private void terminer(boolean gagne) {
        champ.setEnabled(false);
        valider.setEnabled(false);
        long secondes = Math.max(0, (System.currentTimeMillis() - debutPartie) / 1000);
        if (gagne) {
            essaisRestants.setText("Gagné en " + essaisUtilises + " essai(s)");
            setStatut("Le mot était bien " + motSecret.getValue() + ".");
        } else {
            essaisRestants.setText("Perdu");
            setStatut("Le mot secret était " + motSecret.getValue() + ".");
        }
        String resume = resumeEmoji(gagne);
        // On laisse d'abord la dernière ligne se colorer, puis on ouvre le bilan.
        Timer t = new Timer(420, e -> {
            boolean rejouer = DialogFin.afficher(this, gagne, motSecret.getValue(),
                    essaisUtilises, ESSAIS_MAX, secondes, resume);
            if (rejouer) {
                nouvellePartie();
                champ.requestFocusInWindow();
            }
        });
        t.setRepeats(false);
        t.start();
    }

    private String resumeEmoji(boolean gagne) {
        StringBuilder sb = new StringBuilder("Find My Word ");
        sb.append(gagne ? essaisUtilises : "X").append("/").append(ESSAIS_MAX).append('\n');
        for (String ligne : historique) {
            sb.append(ligne).append('\n');
        }
        return sb.toString();
    }

    /** Affiche un message qui revient a la ligne au lieu d'etre coupe. */
    private void setStatut(String texte) {
        String sur = texte.replace("&", "&amp;").replace("<", "&lt;");
        statut.setText("<html><div style='text-align:center; width:360px'>" + sur + "</div></html>");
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

package ui;

import modele.JsonWordRepository;
import modele.Word;
import modele.WordRepository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fenêtre principale du jeu.
 *
 * <p>Le joueur n'a pas de champ de saisie : les lettres apparaissent
 * directement dans la ligne en cours, comme dans les jeux du genre. On peut
 * taper au clavier physique ou cliquer sur le clavier virtuel AZERTY, qui
 * reprend les couleurs des lettres déjà essayées.</p>
 *
 * <p>Règles conservées de la version console : mot de 5 lettres, six essais,
 * et pas deux fois la même lettre dans un même essai.</p>
 */
public class FindMyWordFrame extends JFrame {

    private static final int ESSAIS_MAX = 6;
    private static final int LONGUEUR = 5;
    private static final String FICHIER_MOTS = "mots_fr_5_lettres_equilibres_1000.json";
    private static final int TAILLE_CASE = 60;
    private static final int DUREE_ENTRE_CASES = 45;
    private static final String INDICE = "Une seule fois chaque lettre par essai.";

    private final Tuile[][] tuiles = new Tuile[ESSAIS_MAX][LONGUEUR];
    private final Clavier clavier = new Clavier();
    private final Statut statut = new Statut();
    private String messageNormal = INDICE;
    private Timer statutTimer;
    private int generationStatut;
    private final JLabel chrono = new JLabel("0:00");
    private final JLabel compteur = new JLabel("0 / " + ESSAIS_MAX);
    private final Bouton nouvelle = new Bouton("Nouvelle partie", Bouton.Variante.SECONDAIRE);

    private final StringBuilder saisie = new StringBuilder();
    private final Map<Character, Tuile.Etat> etatsLettres = new HashMap<>();
    private final List<String> historique = new ArrayList<>();

    private WordRepository depot;
    private Word motSecret;
    private Historique stats = new Historique();
    private int essaisUtilises;
    private int ligneCourante;
    private long debutPartie;
    private boolean partieFinie;
    private boolean animation;
    private Timer minuteur;
    private Timer validationTimer;
    private Timer finTimer;
    private int generation;
    private java.awt.KeyEventDispatcher clavierGlobal;

    public FindMyWordFrame() {
        super("Find My Word");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setIconImages(Icone.images());
        stats = Historique.charger();

        JPanel racine = new JPanel(new BorderLayout(0, 12));
        racine.setBackground(Palette.FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        racine.add(entete(), BorderLayout.NORTH);
        racine.add(grille(), BorderLayout.CENTER);
        racine.add(bas(), BorderLayout.SOUTH);
        setContentPane(racine);

        clavier.setEcoute(new Clavier.Ecoute() {
            @Override
            public void surLettre(char c) {
                ajouterLettre(c);
            }

            @Override
            public void surEffacer() {
                effacerLettre();
            }

            @Override
            public void surEntree() {
                validerEssai();
            }
        });
        installerClavier();

        setPreferredSize(new Dimension(520, 858));
        setMinimumSize(new Dimension(430, 720));
        pack();
        setLocationRelativeTo(null);
        demarrerMinuteur();
        nouvellePartie();
    }

    // ------------------------------------------------------------------ entête

    private JPanel entete() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JPanel barre = new JPanel(new BorderLayout());
        barre.setOpaque(false);
        barre.setAlignmentX(Component.CENTER_ALIGNMENT);
        barre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JPanel titres = new JPanel();
        titres.setOpaque(false);
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        JLabel titre = new JLabel("FIND MY WORD");
        titre.setForeground(Palette.TEXTE);
        titre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        JLabel sous = new JLabel("5 lettres \u00B7 6 essais");
        sous.setForeground(Palette.TEXTE_FAIBLE);
        sous.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        titres.add(titre);
        titres.add(Box.createVerticalStrut(2));
        titres.add(sous);

        JPanel pastilles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pastilles.setOpaque(false);
        pastilles.add(pastille(chrono, "Temps"));
        pastilles.add(pastille(compteur, "Essais"));

        barre.add(titres, BorderLayout.WEST);
        barre.add(pastilles, BorderLayout.EAST);

        p.add(barre);
        p.add(Box.createVerticalStrut(12));
        p.add(legende());
        return p;
    }

    /** Petite étiquette arrondie « libellé + valeur ». */
    private JPanel pastille(JLabel valeur, String libelle) {
        valeur.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        valeur.setForeground(Palette.TEXTE);
        valeur.setHorizontalAlignment(SwingConstants.RIGHT);
        JLabel l = new JLabel(libelle);
        l.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        l.setForeground(Palette.TEXTE_FAIBLE);

        JPanel p = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Palette.SURFACE_1);
                g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12));
                g2.setColor(Palette.BORDURE);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        JPanel empile = new JPanel();
        empile.setOpaque(false);
        empile.setLayout(new BoxLayout(empile, BoxLayout.Y_AXIS));
        l.setAlignmentX(Component.RIGHT_ALIGNMENT);
        valeur.setAlignmentX(Component.RIGHT_ALIGNMENT);
        empile.add(valeur);
        empile.add(l);
        p.add(empile, BorderLayout.CENTER);
        return p;
    }

    private JPanel legende() {
        JPanel ligne = new JPanel(new GridLayout(1, 3, 8, 0));
        ligne.setOpaque(false);
        ligne.add(entreeLegende("A", Tuile.Etat.OK, "bien plac\u00E9"));
        ligne.add(entreeLegende("B", Tuile.Etat.PRESENT, "mal plac\u00E9"));
        ligne.add(entreeLegende("C", Tuile.Etat.ABSENT, "absent"));
        JPanel conteneur = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        conteneur.setOpaque(false);
        conteneur.add(ligne);
        return conteneur;
    }

    private JPanel entreeLegende(String lettre, Tuile.Etat etat, String texte) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);
        Tuile t = new Tuile(24);
        t.afficher(lettre, etat);
        JLabel l = new JLabel(texte);
        l.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        l.setForeground(Palette.TEXTE_DOUX);
        p.add(t);
        p.add(l);
        return p;
    }

    // ------------------------------------------------------------------ grille

    private JPanel grille() {
        JPanel p = new JPanel(new GridLayout(ESSAIS_MAX, LONGUEUR, 8, 8));
        p.setOpaque(false);
        for (int l = 0; l < ESSAIS_MAX; l++) {
            for (int c = 0; c < LONGUEUR; c++) {
                Tuile t = new Tuile(TAILLE_CASE);
                tuiles[l][c] = t;
                p.add(t);
            }
        }
        int largeur = LONGUEUR * TAILLE_CASE + (LONGUEUR - 1) * 8;
        int hauteur = ESSAIS_MAX * TAILLE_CASE + (ESSAIS_MAX - 1) * 8;
        p.setPreferredSize(new Dimension(largeur, hauteur));
        p.setMaximumSize(new Dimension(largeur, hauteur));

        JPanel centre = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        centre.setOpaque(false);
        centre.add(p);
        return centre;
    }

    // ------------------------------------------------------------------- bas

    private JPanel bas() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        statut.setAlignmentX(Component.CENTER_ALIGNMENT);

        clavier.setAlignmentX(Component.CENTER_ALIGNMENT);
        clavier.setPreferredSize(new Dimension(470, 168));
        clavier.setMaximumSize(new Dimension(Integer.MAX_VALUE, 176));

        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        pied.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        nouvelle.addActionListener(e -> nouvellePartie());
        JLabel aide = new JLabel("Entr\u00E9e : valider \u00B7 Retour arri\u00E8re : effacer");
        aide.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        aide.setForeground(Palette.TEXTE_FAIBLE);
        pied.add(nouvelle, BorderLayout.WEST);
        pied.add(aide, BorderLayout.EAST);

        p.add(statut);
        p.add(Box.createVerticalStrut(6));
        p.add(clavier);
        p.add(pied);
        return p;
    }

    // ---------------------------------------------------------------- clavier

    /**
     * Interception des frappes au niveau de la fenêtre : on peut jouer sans
     * jamais cliquer. Le gestionnaire est retiré à la fermeture, sinon il
     * retiendrait la fenêtre en mémoire et capterait les frappes des autres
     * applications.
     */
    private void installerClavier() {
        clavierGlobal = e -> {
            if (partieFinie || animation || motSecret == null) {
                return false;
            }
            Window fenetre = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow();
            if (fenetre != this) {
                return false;
            }
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    validerEssai();
                    return true;
                }
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    effacerLettre();
                    return true;
                }
                return false;
            }
            if (e.getID() != KeyEvent.KEY_TYPED) {
                return false;
            }
            String propre = normaliser(String.valueOf(e.getKeyChar()));
            if (propre.isEmpty()) {
                return false;
            }
            ajouterLettre(propre.charAt(0));
            return true;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(clavierGlobal);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                KeyboardFocusManager.getCurrentKeyboardFocusManager()
                        .removeKeyEventDispatcher(clavierGlobal);
                clavierGlobal = null;
                if (minuteur != null) {
                    minuteur.stop();
                    minuteur = null;
                }
                if (validationTimer != null) {
                    validationTimer.stop();
                    validationTimer = null;
                }
                if (finTimer != null) {
                    finTimer.stop();
                    finTimer = null;
                }
                if (statutTimer != null) { statutTimer.stop(); statutTimer = null; }
            }
        });
    }

    // ------------------------------------------------------------- déroulement

    private void demarrerMinuteur() {
        minuteur = new Timer(500, e -> {
            if (partieFinie || debutPartie == 0) {
                return;
            }
            long s = Math.max(0, (System.currentTimeMillis() - debutPartie) / 1000);
            chrono.setText(String.format("%d:%02d", s / 60, s % 60));
        });
        minuteur.start();
    }

    private void nouvellePartie() {
        try {
            if (depot == null) {
                depot = new JsonWordRepository(FICHIER_MOTS);
            }
            motSecret = depot.getWord();
        } catch (RuntimeException e) {
            // Sans dictionnaire, aucune partie n'est possible : on bloque le
            // jeu proprement au lieu de laisser un mot secret nul planter la saisie.
            partieFinie = true;
            motSecret = null;
            nouvelle.setEnabled(false);
            statutNormal("Dictionnaire indisponible");
            JOptionPane.showMessageDialog(this,
                    "Impossible de charger le dictionnaire :\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        saisie.setLength(0);
        essaisUtilises = 0;
        ligneCourante = 0;
        partieFinie = false;
        animation = false;
        // Toute animation en cours appartient à la partie précédente.
        generation++;
        if (validationTimer != null) {
            validationTimer.stop();
            validationTimer = null;
        }
        if (finTimer != null) {
            finTimer.stop();
            finTimer = null;
        }
        historique.clear();
        etatsLettres.clear();
        clavier.reinitialiser();
        debutPartie = System.currentTimeMillis();
        chrono.setText("0:00");
        compteur.setText("0 / " + ESSAIS_MAX);
        for (Tuile[] ligne : tuiles) {
            for (Tuile t : ligne) {
                t.vider();
            }
        }
        statutNormal(INDICE);
        majLigneActive();
        nouvelle.setEnabled(true);
        if (!isVisible()) {
            setVisible(true);
        }
        toFront();
        requestFocus();
    }

    private void ajouterLettre(char c) {
        if (partieFinie || animation || motSecret == null) {
            return;
        }
        char lettre = Character.toUpperCase(c);
        if (lettre < 'A' || lettre > 'Z') {
            return;
        }
        if (saisie.length() >= LONGUEUR) {
            return;
        }
        if (saisie.indexOf(String.valueOf(lettre)) >= 0) {
            statutAlerte("Lettre d\u00E9j\u00E0 utilis\u00E9e dans cet essai");
            return;
        }
        saisie.append(lettre);
        tuiles[ligneCourante][saisie.length() - 1].afficher(String.valueOf(lettre), Tuile.Etat.SAISIE);
        clavier.simulerAppui(lettre);
    }

    private void effacerLettre() {
        if (partieFinie || animation || saisie.length() == 0) {
            return;
        }
        saisie.setLength(saisie.length() - 1);
        tuiles[ligneCourante][saisie.length()].vider();
    }

    private void validerEssai() {
        if (partieFinie || animation || motSecret == null) {
            return;
        }
        if (saisie.length() < LONGUEUR) {
            statutAlerte("Il faut " + LONGUEUR + " lettres");
            secouerLigneCourante();
            return;
        }
        String proposition = saisie.toString();
        Word mot = new Word(proposition);
        String[] resultat = mot.compareWith(motSecret);

        animation = true;
        StringBuilder resumeLigne = new StringBuilder();
        for (int c = 0; c < LONGUEUR; c++) {
            String etat = resultat[c] == null ? "ABSENT" : resultat[c];
            tuiles[ligneCourante][c].reveler(String.valueOf(proposition.charAt(c)),
                    versEtat(etat), c * DUREE_ENTRE_CASES);
            resumeLigne.append(switch (etat) {
                case "OK" -> "\uD83D\uDFE6";
                case "PRESENT" -> "\uD83D\uDFE7";
                default -> "\u2B1C";
            });
        }
        historique.add(resumeLigne.toString());
        essaisUtilises++;
        final String motJoue = proposition;
        final int ligneJouee = ligneCourante;
        saisie.setLength(0);

        final int generationCourante = generation;
        Timer apres = new Timer(DUREE_ENTRE_CASES * LONGUEUR + 300, e -> {
            // Une nouvelle partie a pu démarrer pendant l'animation : l'ancien
            // minuteur ne doit surtout pas toucher à l'état du nouveau jeu.
            if (generationCourante != generation) {
                return;
            }
            animation = false;
            ligneCourante++;
            compteur.setText(essaisUtilises + " / " + ESSAIS_MAX);
            majLigneActive();
            mettreAJourLettres(ligneJouee);
            if (motJoue.equals(motSecret.getValue())) {
                terminer(true);
            } else if (essaisUtilises >= ESSAIS_MAX) {
                terminer(false);
            } else {
                statutNormal(ESSAIS_MAX - essaisUtilises > 1
                        ? "Encore " + (ESSAIS_MAX - essaisUtilises) + " essais"
                        : "Dernier essai !");
            }
        });
        apres.setRepeats(false);
        validationTimer = apres;
        apres.start();
    }

    /** Met en avant la ligne où le joueur écrit, pour guider le regard. */
    private void majLigneActive() {
        for (int l = 0; l < ESSAIS_MAX; l++) {
            boolean active = l == ligneCourante && !partieFinie;
            for (int c = 0; c < LONGUEUR; c++) {
                tuiles[l][c].setActif(active);
            }
        }
    }

    private void mettreAJourLettres(int ligne) {
        for (int c = 0; c < LONGUEUR; c++) {
            Tuile t = tuiles[ligne][c];
            char l = t.lettre().isEmpty() ? ' ' : t.lettre().charAt(0);
            if (l == ' ') {
                continue;
            }
            Tuile.Etat ancien = etatsLettres.get(l);
            Tuile.Etat nouveau = t.etat();
            if (ancien == null || priorite(nouveau) > priorite(ancien)) {
                etatsLettres.put(l, nouveau);
            }
        }
        clavier.appliquerEtats(etatsLettres);
    }

    private static int priorite(Tuile.Etat etat) {
        return switch (etat) {
            case OK -> 3;
            case PRESENT -> 2;
            case ABSENT -> 1;
            default -> 0;
        };
    }

    private void secouerLigneCourante() {
        for (int c = 0; c < LONGUEUR; c++) {
            tuiles[ligneCourante][c].secouer();
        }
    }

    private void terminer(boolean gagne) {
        partieFinie = true;
        if (gagne) {
            // La ligne gagnante fait un petit saut, case par case : la récompense
            // se voit dans la grille avant que la carte de fin n'apparaisse.
            int ligneGagnante = Math.max(0, Math.min(ESSAIS_MAX - 1, ligneCourante));
            for (int c = 0; c < LONGUEUR; c++) {
                tuiles[ligneGagnante][c].sauter(c * 55);
            }
        }
        long secondes = Math.max(0, (System.currentTimeMillis() - debutPartie) / 1000);
        chrono.setText(String.format("%d:%02d", secondes / 60, secondes % 60));
        if (gagne) {
            statutNormal("Trouv\u00E9 en " + essaisUtilises + " essai" + (essaisUtilises > 1 ? "s" : ""));
        } else {
            statutNormal("Le mot secret \u00E9tait " + motSecret.getValue());
        }
        stats.enregistrerPartie(gagne, essaisUtilises);
        majLigneActive();
        String resume = resumeEmoji(gagne);

        final int generationCourante = generation;
        Timer t = new Timer(700, e -> {
            if (generationCourante != generation || !isDisplayable()) {
                return;
            }
            boolean rejouer = DialogFin.afficher(FindMyWordFrame.this, gagne, motSecret.getValue(),
                    essaisUtilises, ESSAIS_MAX, secondes, resume, stats);
            if (rejouer) {
                nouvellePartie();
            }
        });
        t.setRepeats(false);
        finTimer = t;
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

    /**
     * Message d'information durable : il remplace l'indice et reste affiché
     * jusqu'au prochain événement (essais restants, mot trouvé, etc.).
     */
    private void statutNormal(String texte) {
        arreterStatut();
        messageNormal = texte;
        statut.setTexte(texte);
        statut.setAlerte(false);
    }

    /**
     * Message d'alerte : la pastille passe à l'ambre, puis revient d'elle-même
     * au dernier message d'information (essais restants, indice…). Le compteur
     * de génération évite qu'un ancien minuteur efface un message plus récent.
     */
    private void statutAlerte(String texte) {
        arreterStatut();
        statut.setTexte(texte);
        statut.setAlerte(true);

        final int generationCourante = ++generationStatut;
        Timer t = new Timer(1800, e -> {
            if (generationCourante != generationStatut) {
                return;
            }
            arreterStatut();
            statutNormal(messageNormal);
        });
        t.setRepeats(false);
        statutTimer = t;
        t.start();
    }

    private void arreterStatut() {
        generationStatut++;
        if (statutTimer != null) {
            statutTimer.stop();
            statutTimer = null;
        }
    }

    private Tuile.Etat versEtat(String etat) {
        return switch (etat) {
            case "OK" -> Tuile.Etat.OK;
            case "PRESENT" -> Tuile.Etat.PRESENT;
            default -> Tuile.Etat.ABSENT;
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

    /** Petit lanceur autonome : {@code java -cp ... ui.FindMyWordFrame}. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FindMyWordFrame().setVisible(true));
    }

    /** Utilisé par {@link jeu.Main} pour savoir si un affichage est disponible. */
    public static boolean affichageDisponible() {
        return !java.awt.GraphicsEnvironment.isHeadless();
    }
}

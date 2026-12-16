package fr.lengyuan.findmyword;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Tout l'ecran du jeu, dessine au Canvas.
 *
 * <p>Interet du dessin manuel : la grille, le clavier et la carte de fin
 * partagent exactement la meme geometrie que les zones tactiles, et l'ensemble
 * s'adapte a toutes les tailles d'ecran (la case est calculee a partir de la
 * place restante).</p>
 */
public class VueJeu extends View {

    // ------------------------------------------------------------- jetons

    private static final int FOND = 0xFF0E1116;
    private static final int S1 = 0xFF151A21;
    private static final int S2 = 0xFF1C222B;
    private static final int S3 = 0xFF252C37;
    private static final int BORD = 0x14FFFFFF;
    private static final int BORD_FORT = 0x33FFFFFF;
    private static final int TXT = 0xFFE7EAF0;
    private static final int TXT_DOUX = 0xFF97A0AE;
    private static final int TXT_FAIBLE = 0xFF6B7484;
    private static final int ACCENT = 0xFF4B84F7;
    private static final int ACCENT_BORD = 0xFF86AEFC;
    private static final int OK = 0xFF2F5FD0;
    private static final int OK_BORD = 0xFF7FA3F5;
    private static final int PRESENT = 0xFFE8A33D;
    private static final int PRESENT_TXT = 0xFF241A00;
    private static final int ABSENT = 0xFF333A45;
    private static final int ABSENT_BORD = 0xFF464E5B;
    private static final int ABSENT_TXT = 0xFFAAB3C0;
    private static final int ALERTE_FOND = 0xFF2E2516;
    private static final int ALERTE_BORD = 0xFF6B4F24;
    private static final int SUCCES = 0xFF4CC38A;
    private static final int VOILE = 0xB3000000;

    private static final int DUREE_RETOURNEMENT = 220;
    private static final int ECART_RETOURNEMENT = 45;
    private static final int ATTENTE_APRES = 260;

    /**
     * Trace des zones tactiles, desactivee en production : elle ne s'active que
     * si quelqu'un pose {@code adb shell setprop log.tag.FMW INFO} avant le
     * lancement (utile pour les essais automatises).
     */
    private static final boolean TRACE =
            android.util.Log.isLoggable("FMW", android.util.Log.INFO);

    // -------------------------------------------------------------- etat

    private final float dp;
    private final Paint f = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tx = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Typeface police;
    private Typeface policeGrasse;
    private final RectF rr = new RectF();
    private final Path chemin = new Path();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private Langue langue = Langue.EN;
    private Banque banque;
    private Partie partie = new Partie();
    private Stats stats;

    private final Map<Character, Partie.Etat> etatsLettres = new HashMap<>();

    private String messageNormal = "";
    private String messageAlerte = "";
    private boolean alerte;
    private long alerteJusqua;

    private int revealLigne = -1;
    private long revealDebut;
    private long secousseJusqua;
    private long sautDebut;
    private boolean sautFait;
    private long presseJusqua;
    private int presseCible = CIBLE_AUCUNE;
    private char presseLettre;
    private boolean dialogue;
    private long dialogueDebut;
    private long dialoguePrevu = -1;
    private boolean comptabilisee;
    private boolean minuteurActif;

    // ------------------------------------------------------- geometrie

    private float pad;
    private float enteteTop, enteteBas;
    private float pucesTop, pucesH, puceW;
    private float railGauche, railLargeur;
    private float largeurFermee;
    private boolean selecteurOuvert;
    private long selecteurDebut;
    private float formeSelecteur;
    private float formeDepart;
    private int galetOrigine;
    private int galetCible;
    private long galetDebut;
    private float galetPosition;
    private long repliPrevu = -1;
    private long pulsationDebut;
    private float legendeTop, legendeH;
    private float tile, ecart;
    private float grilleGauche, grilleTop;
    private float statutTop, statutH, statutGauche, statutLargeur;
    private float keyGauche, keyLargeur, keyW, keyH, keyGap, rangeeGap;
    private float clavierTop;
    private float piedBoutonTop, piedBoutonH, piedBoutonGauche, piedBoutonLargeur;

    // Encoches / barres systeme : depuis Android 15 l'application est dessinee
    // bord a bord, donc c'est a nous de laisser la place a la barre d'etat et a
    // la barre de navigation. Valeurs en pixels, fournies par MainActivity.
    private int margeHaut;
    private int margeBas;

    private final RectF[] puces = new RectF[Langue.values().length];
    private final RectF zoneSelecteur = new RectF();
    private final RectF halo = new RectF();
    private final Path path = new Path();
    private LinearGradient degradeGalet;
    private LinearGradient degradeReflet;
    private final RectF[][] lgl = new RectF[Langue.values().length][3];
    private final RectF[][] touches = new RectF[3][10];
    private final char[][] lettresTouches = new char[3][10];
    private final int[] tailleRangee = new int[3];
    private final RectF toucheEffacer = new RectF();
    private final RectF toucheValider = new RectF();
    private final RectF boutonPied = new RectF();
    private final RectF carte = new RectF();
    private final RectF boutonRejouer = new RectF();

    private static final int CIBLE_AUCUNE = 0;
    private static final int CIBLE_PUCE = 1;
    private static final int CIBLE_LETTRE = 2;
    private static final int CIBLE_EFFACER = 3;
    private static final int CIBLE_VALIDER = 4;
    private static final int CIBLE_PIED = 5;
    private static final int CIBLE_REJOUER = 6;
    private static final int CIBLE_CARTE = 8;
    private static final int CIBLE_FERMER = 9;
    private static final int CIBLE_SELECTEUR = 10;

    /** Duree de la metamorphose ferme <-> ouvert du selecteur de langue. */
    private static final long DUREE_FORME = 230;
    /** Duree du ressort qui porte le galet d'un segment a l'autre. */
    private static final long DUREE_GLISSEMENT = 270;
    /** Petit temps d'arret avant que le selecteur se replie apres le choix. */
    private static final long TEMPS_AVANT_REPLI = 190;

    // ------------------------------------------------------- cycle de vie

    public VueJeu(Context contexte) {
        super(contexte);
        dp = getResources().getDisplayMetrics().density;
        setBackgroundColor(FOND);
        setFocusable(true);
        setFocusableInTouchMode(true);
        // Police embarquee : le rendu ne depend plus de la police systeme du
        // telephone (certaines polices de marque abiment les capitales).
        try {
            police = Typeface.createFromAsset(contexte.getAssets(), "fonts/Roboto-Regular.ttf");
            policeGrasse = Typeface.createFromAsset(contexte.getAssets(), "fonts/Roboto-Bold.ttf");
        } catch (RuntimeException e) {
            police = Typeface.create("sans-serif", Typeface.NORMAL);
            policeGrasse = Typeface.create("sans-serif", Typeface.BOLD);
        }
        for (int i = 0; i < puces.length; i++) {
            puces[i] = new RectF();
            for (int j = 0; j < 3; j++) {
                lgl[i][j] = new RectF();
            }
        }
        // Une seule respiration de la pastille au demarrage : elle signale qu'on
        // peut la toucher, puis plus rien ne bouge sans action du joueur.
        pulsationDebut = System.currentTimeMillis();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 10; c++) {
                touches[r][c] = new RectF();
            }
        }
        demarrerLangue(Langue.EN, false);
    }

    public void reveiller() {
        minuteurActif = true;
        handler.removeCallbacks(battement);
        handler.postDelayed(battement, 400);
    }

    public void endormir() {
        minuteurActif = false;
        handler.removeCallbacks(battement);
    }

    private final Runnable battement = new Runnable() {
        @Override
        public void run() {
            if (!minuteurActif) {
                return;
            }
            invalidate();
            handler.postDelayed(this, 500);
        }
    };

    // ------------------------------------------------------------ actions

    public void ajouterLettre(char c) {
        // Le joueur se remet a taper : le selecteur de langue se range tout seul.
        if (selecteurOuvert && formeSelecteur > 0.2f) {
            replierSelecteur();
        }
        if (dialogue || partie.finie || revealLigne >= 0) {
            return;
        }
        Partie.Refus refus = partie.ajouter(c);
        if (refus == Partie.Refus.DOUBLON) {
            avertir(langue.alerteDoublon);
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        } else {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
        invalidate();
    }

    public void effacerLettre() {
        if (dialogue || partie.finie || revealLigne >= 0) {
            return;
        }
        partie.effacer();
        invalidate();
    }

    public void validerEssai() {
        if (dialogue) {
            return;
        }
        if (partie.finie || revealLigne >= 0) {
            return;
        }
        int ligneAvant = partie.ligne;
        Partie.Refus refus = partie.valider();
        if (refus == Partie.Refus.TROP_COURT) {
            avertir(langue.alerteCourt);
            secousseJusqua = System.currentTimeMillis() + 340;
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            invalidate();
            return;
        }
        revealLigne = ligneAvant;
        revealDebut = System.currentTimeMillis();
        int attente = Partie.LONGUEUR * ECART_RETOURNEMENT + DUREE_RETOURNEMENT + ATTENTE_APRES;
        handler.removeCallbacks(finRevele);
        handler.postDelayed(finRevele, attente);
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        invalidate();
    }

    private final Runnable finRevele = new Runnable() {
        @Override
        public void run() {
            int ligne = revealLigne;
            revealLigne = -1;
            if (ligne >= 0) {
                memoriserLettres(ligne);
            }
            if (partie.finie) {
                if (partie.gagne) {
                    sautDebut = System.currentTimeMillis();
                    sautFait = true;
                }
                if (!comptabilisee) {
                    comptabilisee = true;
                    stats.enregistrer(partie.gagne, partie.essaisUtilises);
                }
                statut(partie.gagne
                        ? String.format(langue.trouveEn, partie.essaisUtilises)
                        : String.format(langue.motEtaitPhrase, partie.secret.toUpperCase(Locale.ROOT)));
                dialoguePrevu = System.currentTimeMillis() + 780;
            } else {
                int reste = Partie.ESSAIS - partie.essaisUtilises;
                statut(reste > 1 ? langue.reste(reste) : langue.dernierEssai);
            }
            invalidate();
        }
    };

    public void nouvellePartie() {
        fermerDialogue();
        partie.demarrer(banque);
        etatsLettres.clear();
        messageNormal = langue.indice;
        alerte = false;
        comptabilisee = false;
        sautFait = false;
        revealLigne = -1;
        if (!banque.prete()) {
            messageNormal = "Dictionnaire indisponible";
        }
        invalidate();
    }

    public void changerLangue(Langue nouvelle) {
        if (nouvelle == langue) {
            replierSelecteur();
            return;
        }
        galetOrigine = Math.round(galetPosition);
        galetCible = nouvelle.ordinal();
        galetDebut = System.currentTimeMillis();
        demarrerLangue(nouvelle, true);
        // On laisse le temps de voir le galet se poser, puis le selecteur se replie.
        repliPrevu = System.currentTimeMillis() + TEMPS_AVANT_REPLI;
    }

    private void demarrerLangue(Langue nouvelle, boolean animer) {
        langue = nouvelle;
        if (galetDebut == 0) {
            galetCible = nouvelle.ordinal();
            galetPosition = galetCible;
        }
        banque = Banque.charger(getContext(), nouvelle);
        stats = new Stats(getContext(), nouvelle);
        partie = new Partie();
        partie.demarrer(banque);
        etatsLettres.clear();
        alerte = false;
        dialogue = false;
        comptabilisee = false;
        sautFait = false;
        revealLigne = -1;
        // Les callbacks d'animation visaient la manche precedente : on les coupe
        // pour qu'ils ne valident pas la nouvelle.
        handler.removeCallbacks(finRevele);
        handler.removeCallbacks(battement);
        if (minuteurActif) {
            handler.postDelayed(battement, 400);
        }
        if (animer) {
            statut(nouvelle.nom);
        } else {
            messageNormal = langue.indice;
        }
        invalidate();
    }

    public void rejouer() {
        nouvellePartie();
    }

    /** Reserve aux essais automatiques : impose le mot secret d'une manche. */
    public void motImpose(String mot) {
        if (mot == null) {
            return;
        }
        String propre = Partie.normaliser(mot).toLowerCase(Locale.ROOT);
        if (propre.length() != Partie.LONGUEUR) {
            return;
        }
        partie.secret = propre;
        partie.finie = false;
        invalidate();
    }

    /** Sauvegarde la manche en cours pour survivre a une recreation d'activite. */
    public void sauver(Bundle sortie) {
        sortie.putString("langue", langue.code);
        sortie.putString("secret", partie.secret);
        StringBuilder essais = new StringBuilder();
        for (int i = 0; i < partie.essaisUtilises && i < Partie.ESSAIS; i++) {
            if (partie.joues[i] != null) {
                if (essais.length() > 0) {
                    essais.append(',');
                }
                essais.append(partie.joues[i]);
            }
        }
        sortie.putString("essais", essais.toString());
        sortie.putString("saisie", partie.saisie.toString());
        sortie.putLong("ecoule", partie.finie ? partie.dureeMs
                : System.currentTimeMillis() - partie.debut);
    }

    /** Restaure la manche sauvegardee, si elle correspond a la langue demandee. */
    public void restaurer(Bundle etat) {
        if (etat == null) {
            return;
        }
        String code = etat.getString("langue");
        String secret = etat.getString("secret");
        if (code == null || secret == null || secret.length() != Partie.LONGUEUR) {
            return;
        }
        for (Langue candidate : Langue.values()) {
            if (candidate.code.equals(code) && candidate != langue) {
                demarrerLangue(candidate, false);
            }
        }
        if (!secret.equals(partie.secret)) {
            String brut = etat.getString("essais", "");
            String[] essais = brut.isEmpty() ? new String[0] : brut.split(",");
            partie.reprendre(secret, essais, etat.getLong("ecoule", 0));
            String saisie = etat.getString("saisie", "");
            for (int i = 0; i < saisie.length(); i++) {
                partie.ajouter(saisie.charAt(i));
            }
            for (int l = 0; l < partie.essaisUtilises; l++) {
                memoriserLettres(l);
            }
            if (partie.finie) {
                comptabilisee = true;
                statut(partie.gagne
                        ? String.format(langue.trouveEn, partie.essaisUtilises)
                        : String.format(langue.motEtaitPhrase,
                                partie.secret.toUpperCase(Locale.ROOT)));
                dialoguePrevu = System.currentTimeMillis() + 400;
            } else if (partie.essaisUtilises > 0) {
                int reste = Partie.ESSAIS - partie.essaisUtilises;
                statut(reste > 1 ? langue.reste(reste) : langue.dernierEssai);
            }
        }
        invalidate();
    }

    public boolean dialogueOuvert() {
        return dialogue;
    }

    public void fermerDialogue() {
        dialogue = false;
        dialoguePrevu = -1;
        invalidate();
    }

    private void avertir(String texte) {
        messageAlerte = texte;
        alerte = true;
        alerteJusqua = System.currentTimeMillis() + 1800;
        invalidate();
    }

    private void statut(String texte) {
        messageNormal = texte;
        alerte = false;
        alerteJusqua = 0;
    }

    private void memoriserLettres(int ligne) {
        for (int c = 0; c < Partie.LONGUEUR; c++) {
            String lettre = partie.lettres[ligne][c];
            if (lettre == null || lettre.isEmpty()) {
                continue;
            }
            char cle = lettre.charAt(0);
            Partie.Etat nouveau = partie.etats[ligne][c];
            Partie.Etat ancien = etatsLettres.get(cle);
            if (ancien == null || priorite(nouveau) > priorite(ancien)) {
                etatsLettres.put(cle, nouveau);
            }
        }
    }

    private static int priorite(Partie.Etat etat) {
        switch (etat) {
            case OK:
                return 3;
            case PRESENT:
                return 2;
            case ABSENT:
                return 1;
            default:
                return 0;
        }
    }

    // ------------------------------------------------------------ dessin

    @Override
    protected void onSizeChanged(int l, int h, int ancienL, int ancienH) {
        super.onSizeChanged(l, h, ancienL, ancienH);
        mesurer();
        journaliser();
    }

    /**
     * Reserve la place des barres systeme. Le dessin reste en coordonnees de la
     * vue : on decale simplement le haut du contenu et on raccourcit l'aire utile
     * en bas, ce qui reproduit exactement la mise en page des anciennes versions.
     */
    public void definirMarges(int haut, int bas) {
        if (haut == margeHaut && bas == margeBas) {
            return;
        }
        margeHaut = Math.max(0, haut);
        margeBas = Math.max(0, bas);
        mesurer();
        invalidate();
    }

    /** Trace les zones tactiles : utile pour les essais automatises via adb. */
    private void journaliser() {
        if (!TRACE) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("taille=").append(getWidth()).append('x').append(getHeight());
        for (int i = 0; i < puces.length; i++) {
            sb.append(" puce").append(Langue.values()[i].sigle).append('=')
                    .append(Math.round(puces[i].centerX())).append(',')
                    .append(Math.round(puces[i].centerY()));
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < tailleRangee[r]; c++) {
                sb.append(' ').append(lettresTouches[r][c]).append('=')
                        .append(Math.round(touches[r][c].centerX())).append(',')
                        .append(Math.round(touches[r][c].centerY()));
            }
        }
        sb.append(" DEL=").append(Math.round(toucheEffacer.centerX())).append(',')
                .append(Math.round(toucheEffacer.centerY()));
        sb.append(" ENT=").append(Math.round(toucheValider.centerX())).append(',')
                .append(Math.round(toucheValider.centerY()));
        android.util.Log.i("FMW", sb.toString());
    }

    private void mesurer() {
        float W = getWidth();
        float H = getHeight() - margeBas;
        if (W <= 0 || H <= 0) {
            return;
        }
        pad = 18 * dp;
        enteteTop = margeHaut + 14 * dp;
        enteteBas = enteteTop + 52 * dp;

        // Selecteur de langue : une pastille fermee qui montre la langue active,
        // puis un rail de cinq segments quand on la deplie. La hauteur ne bouge
        // jamais : seule la largeur s'etire, donc rien d'autre ne se decale.
        pucesTop = enteteBas + 5 * dp;
        pucesH = 32 * dp;
        railLargeur = Math.min(W - 2 * pad, 5 * 62 * dp);
        railGauche = (W - railLargeur) / 2f;
        puceW = railLargeur / 5f;
        largeurFermee = Math.min(railLargeur, 104 * dp);
        for (int i = 0; i < puces.length; i++) {
            puces[i].set(railGauche + i * puceW, pucesTop,
                    railGauche + (i + 1) * puceW, pucesTop + pucesH);
        }

        legendeTop = pucesTop + pucesH + 9 * dp;
        legendeH = 22 * dp;

        // Clavier : dix touches par rangee, marges plus serrees que le reste.
        keyGauche = 12 * dp;
        keyLargeur = W - 2 * keyGauche;
        keyGap = 4 * dp;
        keyW = Math.min(42 * dp, (keyLargeur - 9 * keyGap) / 10f);
        keyH = Math.max(33 * dp, Math.min(50 * dp, keyW * 1.24f));
        rangeeGap = 6 * dp;
        float actionH = keyH * 0.92f;
        float clavierH = 3 * keyH + actionH + 3 * rangeeGap;

        float piedH = 42 * dp;
        float piedTop = H - 26 * dp - piedH;
        float clavierBas = piedTop - 10 * dp;
        clavierTop = clavierBas - clavierH;

        // Ecran court : on retaille le clavier pour que la grille garde un minimum
        // de place au lieu de laisser le clavier chevaucher la legende.
        float plancherGrille = legendeTop + legendeH + 6 * 40 * dp;
        while (keyH > 26 * dp && clavierTop < plancherGrille) {
            keyH -= 1.5f * dp;
            actionH = keyH * 0.92f;
            clavierH = 3 * keyH + actionH + 3 * rangeeGap;
            clavierTop = clavierBas - clavierH;
        }

        statutH = 30 * dp;
        statutTop = clavierTop - 8 * dp - statutH;
        statutLargeur = Math.min(320 * dp, W - 2 * pad);
        statutGauche = (W - statutLargeur) / 2f;

        float zoneHaut = legendeTop + legendeH + 6 * dp;
        float zoneBas = statutTop - 8 * dp;
        ecart = 7 * dp;
        float tileW = (W - 2 * pad - 4 * ecart) / 5f;
        float tileH = (zoneBas - zoneHaut - 5 * ecart) / 6f;
        tile = Math.max(26 * dp, Math.min(tileW, tileH));
        ecart = Math.max(5 * dp, tile * 0.11f);
        float grilleLarg = 5 * tile + 4 * ecart;
        float grilleHaut = 6 * tile + 5 * ecart;
        grilleGauche = (W - grilleLarg) / 2f;
        grilleTop = zoneHaut + Math.max(0, (zoneBas - zoneHaut - grilleHaut) / 2f);

        // Touches : rangees de lettres centrees, puis la rangee d'action.
        float y = clavierTop;
        for (int r = 0; r < 3; r++) {
            String rangee = langue.rangees[r];
            int n = rangee.length();
            tailleRangee[r] = n;
            float larg = n * keyW + (n - 1) * keyGap;
            float depart = (W - larg) / 2f;
            for (int c = 0; c < 10; c++) {
                if (c < n) {
                    lettresTouches[r][c] = rangee.charAt(c);
                    touches[r][c].set(depart + c * (keyW + keyGap), y,
                            depart + c * (keyW + keyGap) + keyW, y + keyH);
                } else {
                    lettresTouches[r][c] = 0;
                    touches[r][c].setEmpty();
                }
            }
            y += keyH + rangeeGap;
        }
        float actionGap = 8 * dp;
        float effacerW = (keyLargeur - actionGap) * 0.38f;
        float validerW = keyLargeur - actionGap - effacerW;
        toucheEffacer.set(keyGauche, y, keyGauche + effacerW, y + actionH);
        toucheValider.set(W - keyGauche - validerW, y, W - keyGauche, y + actionH);

        piedBoutonH = piedH;
        piedBoutonGauche = (W - Math.min(220 * dp, W - 2 * pad)) / 2f;
        piedBoutonLargeur = Math.min(220 * dp, W - 2 * pad);
        piedBoutonTop = piedTop;
        boutonPied.set(piedBoutonGauche, piedBoutonTop,
                piedBoutonGauche + piedBoutonLargeur, piedBoutonTop + piedBoutonH);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        // Fond repeint a chaque image : sans ce nettoyage explicite, les formes
        // antialiasees s'accumulent d'une image a l'autre et l'ecran blanchit.
        c.drawColor(FOND);
        mesurer();
        long maintenant = System.currentTimeMillis();

        entete(c);
        puces(c);
        legende(c);
        grille(c, maintenant);
        pastille(c, maintenant);
        clavier(c, maintenant);
        pied(c);

        if (dialoguePrevu > 0 && maintenant >= dialoguePrevu && !dialogue) {
            dialogue = true;
            dialogueDebut = maintenant;
            dialoguePrevu = -1;
        }
        if (dialogue) {
            dialogue(c, maintenant);
        }

        if (anime(maintenant)) {
            postInvalidateOnAnimation();
        }
    }

    private boolean anime(long maintenant) {
        if (revealLigne >= 0) {
            return true;
        }
        if (maintenant < secousseJusqua) {
            return true;
        }
        if (sautFait && maintenant < sautDebut + 520) {
            return true;
        }
        if (maintenant < presseJusqua) {
            return true;
        }
        if (repliPrevu > 0) {
            postInvalidateDelayed(50);
            return true;
        }
        if (dialoguePrevu > 0) {
            postInvalidateDelayed(50);
            return true;
        }
        if (dialogue && maintenant < dialogueDebut + 560) {
            return true;
        }
        if (alerte) {
            if (maintenant < alerteJusqua) {
                postInvalidateDelayed(120);
                return true;
            }
            alerte = false;
            invalidate();
        }
        return false;
    }

    // -------------------------------------------------------- morceaux UI

    private void entete(Canvas c) {
        texteGauche(c, "FIND MY WORD", pad, enteteTop + 20 * dp, 20 * dp, TXT, true);
        texteGauche(c, langue.sousTitre, pad, enteteTop + 37 * dp, 11 * dp, TXT_FAIBLE, false);

        float pillH = 34 * dp;
        float pillW = 62 * dp;
        float y = enteteTop + 2 * dp;
        String temps = String.format(Locale.ROOT, "%d:%02d",
                partie.secondes() / 60, partie.secondes() % 60);
        pastilleInfo(c, getWidth() - pad - pillW, y, pillW, pillH, temps, langue.libelleTemps);
        pastilleInfo(c, getWidth() - pad - 2 * pillW - 8 * dp, y, pillW, pillH,
                partie.essaisUtilises + "/" + Partie.ESSAIS, langue.libelleEssais);
    }

    private void pastilleInfo(Canvas c, float l, float t, float w, float h, String valeur, String libelle) {
        rr.set(l, t, l + w, t + h);
        f.setColor(S1);
        c.drawRoundRect(rr, 12 * dp, 12 * dp, f);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(BORD);
        c.drawRoundRect(rr, 12 * dp, 12 * dp, f);
        f.setStyle(Paint.Style.FILL);
        texteCentre(c, valeur, l + w / 2f, t + 15 * dp, 14 * dp, TXT, true);
        texteCentre(c, libelle, l + w / 2f, t + 27 * dp, 9 * dp, TXT_FAIBLE, false);
    }

    private void puces(Canvas c) {
        Langue[] toutes = Langue.values();
        long maintenant = System.currentTimeMillis();

        // Metamorphose ferme <-> ouvert : largeur interpolee, courbe qui demarre
        // vite puis se pose (easeOutCubic), interruption geree depuis la forme
        // courante pour ne jamais repartir de zero.
        float cible = selecteurOuvert ? 1f : 0f;
        if (formeSelecteur != cible) {
            float t = Math.min(1f, (maintenant - selecteurDebut) / (float) DUREE_FORME);
            float e = 1f - (float) Math.pow(1f - t, 3);
            formeSelecteur = formeDepart + (cible - formeDepart) * e;
            if (t >= 1f) {
                formeSelecteur = cible;
                formeDepart = cible;
            }
        }

        // Ressort du galet : il part de l'ancien segment et se pose sur le nouveau
        // avec un tres leger depassement (formule amortie, bornee).
        if (galetDebut > 0) {
            float t = Math.min(1f, (maintenant - galetDebut) / (float) DUREE_GLISSEMENT);
            double f = 1 - Math.exp(-7 * t) * Math.cos(10 * t);
            float borne = (float) Math.max(0, Math.min(1.02, f));
            galetPosition = galetOrigine + (galetCible - galetOrigine) * borne;
            if (t >= 1f) {
                galetPosition = galetCible;
                galetDebut = 0;
            }
        } else {
            galetPosition = galetCible;
        }

        float h = pucesH;
        float rayon = h / 2f;
        float largeur = largeurFermee + (railLargeur - largeurFermee) * formeSelecteur;
        float gauche = (getWidth() - largeur) / 2f;
        float haut = pucesTop;
        zoneSelecteur.set(gauche, haut - 6 * dp, gauche + largeur, haut + h + 6 * dp);

        // Corps de verre : surface sombre, filet clair, reflet sur la moitie haute.
        rr.set(gauche, haut, gauche + largeur, haut + h);
        f.setStyle(Paint.Style.FILL);
        f.setColor(S1);
        c.drawRoundRect(rr, rayon, rayon, f);

        // Galet : il occupe toute la pastille fermee, puis se rétracte sur le
        // segment actif. C'est la meme forme qui se deforme, pas deux objets.
        float marge = 3 * dp;
        float segmentGauche = railGauche + galetPosition * puceW + marge;
        float segmentDroite = railGauche + (galetPosition + 1) * puceW - marge;
        float galetGauche = (gauche + marge) + (segmentGauche - (gauche + marge)) * formeSelecteur;
        float galetDroite = (gauche + largeur - marge)
                + (segmentDroite - (gauche + largeur - marge)) * formeSelecteur;

        // Etirement liquide : la goutte s'allonge pendant le trajet et s'aplatit
        // legerement, puis reprend sa forme.
        float course = 0f;
        if (galetDebut > 0) {
            float t = Math.min(1f, (maintenant - galetDebut) / (float) DUREE_GLISSEMENT);
            course = (float) Math.sin(Math.PI * Math.min(1f, t * 1.1));
        }
        float demi = (galetDroite - galetGauche) / 2f;
        float centre = (galetGauche + galetDroite) / 2f;
        float etire = demi * (1f + 0.16f * course);
        float hauteurGalet = (h - 2 * marge) * (1f - 0.10f * course);
        rr.set(centre - etire, haut + marge + (h - 2 * marge - hauteurGalet) / 2f,
                centre + etire, haut + marge + (h - 2 * marge + hauteurGalet) / 2f);

        // Halos : trois ovales translucides donnent le volume sans flou couteux.
        int[] halos = {0x164B84F7, 0x104B84F7, 0x084B84F7};
        for (int i = 0; i < halos.length; i++) {
            float debord = (i + 1) * 3 * dp;
            halo.set(rr.left - debord, rr.top - debord, rr.right + debord, rr.bottom + debord);
            f.setColor(halos[i]);
            c.drawRoundRect(halo, (hauteurGalet + 2 * debord) / 2f,
                    (hauteurGalet + 2 * debord) / 2f, f);
        }

        // Invitation discrete au lancement : la pastille respire une fois.
        if (pulsationDebut > 0 && !selecteurOuvert) {
            float t = (maintenant - pulsationDebut) / 2200f;
            if (t >= 0f && t <= 1f) {
                float souffle = 5 * dp * (float) Math.sin(Math.PI * t);
                int alpha = (int) (0x1E * (1f - t));
                halo.set(gauche - souffle, haut - souffle,
                        gauche + largeur + souffle, haut + h + souffle);
                f.setColor((alpha << 24) | 0x4B84F7);
                c.drawRoundRect(halo, rayon + souffle, rayon + souffle, f);
            }
        }

        // Les halos sont translucides : leur `setColor` laisse l'alpha du pinceau
        // a 8-22/255. Sans ce reset, le galet se dessinait presque invisible.
        f.setAlpha(255);
        f.setStyle(Paint.Style.FILL);
        if (degradeGalet == null) {
            degradeGalet = new LinearGradient(0, 0, 0, hauteurGalet,
                    0xFF5B90F8, 0xFF3F72E6, Shader.TileMode.CLAMP);
        }
        f.setShader(degradeGalet);
        c.drawRoundRect(rr, hauteurGalet / 2f, hauteurGalet / 2f, f);
        f.setShader(null);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(0x66FFFFFF);
        c.drawRoundRect(rr, hauteurGalet / 2f, hauteurGalet / 2f, f);
        f.setStyle(Paint.Style.FILL);

        // Reflet : un voile blanc qui s'eteint vers le bas, sur le galet seul.
        if (degradeReflet == null) {
            degradeReflet = new LinearGradient(0, 0, 0, hauteurGalet,
                    0x33FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
        }
        f.setAlpha(255);
        f.setShader(degradeReflet);
        c.drawRoundRect(rr, hauteurGalet / 2f, hauteurGalet / 2f, f);
        f.setShader(null);

        // Filet du rail (visible quand la pastille est depliee).
        rr.set(gauche, haut, gauche + largeur, haut + h);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(BORD);
        c.drawRoundRect(rr, rayon, rayon, f);
        f.setStyle(Paint.Style.FILL);

        // Textes : le sigle de la pastille s'efface pendant que les cinq codes
        // apparaissent, en fondu decale pour guider le regard.
        float alphaFerme = 1f - Math.min(1f, formeSelecteur / 0.42f);
        if (alphaFerme > 0.01f) {
            int a = (int) (255 * alphaFerme);
            f.setAlpha(a);
            texteCentre(c, langue.sigle, gauche + largeur / 2f - 8 * dp, haut + h / 2f + 1 * dp,
                    12.5f * dp, 0xFFFFFFFF, true);
            f.setAlpha(255);
            chevron(c, gauche + largeur - 17 * dp, haut + h / 2f, 1f - formeSelecteur, a);
        }

        float alphaOuvert = Math.max(0f, Math.min(1f, (formeSelecteur - 0.22f) / 0.5f));
        if (alphaOuvert > 0.01f) {
            for (int i = 0; i < toutes.length; i++) {
                boolean choisie = toutes[i] == langue;
                int couleur = choisie ? 0xFFFFFFFF : TXT_DOUX;
                // Apparition en vague : chaque code part un peu apres le precedent,
                // sinon les cinq sigles clignotent ensemble et l'oeil ne suit rien.
                float vague = Math.max(0f, Math.min(1f, (formeSelecteur - 0.22f - i * 0.035f) / 0.42f));
                if (vague <= 0.01f) {
                    continue;
                }
                f.setAlpha((int) (255 * vague));
                texteCentre(c, toutes[i].sigle, puces[i].centerX(),
                        puces[i].centerY() + 1 * dp + (1f - vague) * 2 * dp,
                        12.5f * dp, couleur, choisie);
                f.setAlpha(255);
            }
        }

        if (galetDebut > 0 || formeSelecteur != cible
                || (pulsationDebut > 0 && maintenant < pulsationDebut + 2200)) {
            postInvalidateOnAnimation();
        }
        if (repliPrevu > 0 && maintenant >= repliPrevu) {
            repliPrevu = -1;
            replierSelecteur();
        }
    }

    /** Petit chevron vers le bas ; tourne de 180 degres quand le selecteur s'ouvre. */
    private void chevron(Canvas c, float cx, float cy, float ouverture, int alpha) {
        float t = Math.max(0f, Math.min(1f, 1f - ouverture));
        c.save();
        c.translate(cx, cy);
        c.rotate(180f * t);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1.6f * dp);
        f.setStrokeCap(Paint.Cap.ROUND);
        f.setColor((Math.min(255, (int) (alpha * 0.85f)) << 24) | 0xFFFFFF);
        path.reset();
        float l = 3.4f * dp;
        path.moveTo(-l, -l * 0.45f);
        path.lineTo(0, l * 0.55f);
        path.lineTo(l, -l * 0.45f);
        c.drawPath(path, f);
        f.setStrokeCap(Paint.Cap.BUTT);
        f.setStyle(Paint.Style.FILL);
        c.restore();
    }

    private void deplierSelecteur() {
        if (selecteurOuvert) {
            return;
        }
        formeDepart = formeSelecteur;
        selecteurDebut = System.currentTimeMillis();
        selecteurOuvert = true;
        repliPrevu = -1;
        galetPosition = langue.ordinal();
        galetCible = langue.ordinal();
        galetDebut = 0;
        pulsationDebut = 0;
        invalidate();
    }

    private void replierSelecteur() {
        if (!selecteurOuvert) {
            return;
        }
        formeDepart = formeSelecteur;
        selecteurDebut = System.currentTimeMillis();
        selecteurOuvert = false;
        repliPrevu = -1;
        invalidate();
    }

    private void legende(Canvas c) {
        String[] textes = {langue.legendeOk, langue.legendePresent, langue.legendeAbsent};
        Partie.Etat[] etats = {Partie.Etat.OK, Partie.Etat.PRESENT, Partie.Etat.ABSENT};
        String[] exemples = {"A", "B", "C"};
        float taille = 20 * dp;
        float largeurTotale = 0;
        float[] largeurs = new float[3];
        for (int i = 0; i < 3; i++) {
            largeurs[i] = taille + 6 * dp + largeurTexte(textes[i], 10.5f * dp, false);
            largeurTotale += largeurs[i];
        }
        float espace = Math.max(10 * dp, (getWidth() - 2 * pad - largeurTotale) / 4f);
        float x = (getWidth() - (largeurTotale + 2 * espace)) / 2f;
        for (int i = 0; i < 3; i++) {
            tuile(c, x, legendeTop, taille, exemples[i], etats[i], false, 1f, 0, 0);
            texteGauche(c, textes[i], x + taille + 6 * dp, legendeTop + taille / 2f,
                    10.5f * dp, TXT_DOUX, false);
            x += largeurs[i] + espace;
        }
    }

    private void grille(Canvas c, long maintenant) {
        float secousse = 0;
        if (maintenant < secousseJusqua) {
            float p = 1f - (secousseJusqua - maintenant) / 340f;
            secousse = (float) (Math.sin(p * Math.PI * 6) * 7 * dp * (1 - p));
        }
        for (int l = 0; l < Partie.ESSAIS; l++) {
            float y = grilleTop + l * (tile + ecart);
            boolean active = l == partie.ligne && !partie.finie && revealLigne < 0;
            float saut = 0;
            for (int col = 0; col < Partie.LONGUEUR; col++) {
                float x = grilleGauche + col * (tile + ecart);
                String lettre = partie.lettres[l][col];
                Partie.Etat etat = partie.etats[l][col];
                float echelle = 1f;
                if (l == revealLigne) {
                    long ecoule = maintenant - revealDebut - col * ECART_RETOURNEMENT;
                    if (ecoule < 0) {
                        etat = lettre == null || lettre.isEmpty() ? Partie.Etat.VIDE : Partie.Etat.SAISIE;
                    } else {
                        float p = Math.min(1f, ecoule / (float) DUREE_RETOURNEMENT);
                        echelle = Math.max(0.06f, Math.abs(1f - 2f * p));
                        if (p < 0.5f) {
                            etat = lettre == null || lettre.isEmpty() ? Partie.Etat.VIDE : Partie.Etat.SAISIE;
                        }
                    }
                }
                if (sautFait && partie.gagne && l == partie.ligne) {
                    float ecoule = maintenant - sautDebut - col * 55;
                    if (ecoule > 0) {
                        float p = Math.min(1f, ecoule / 460f);
                        saut = (float) (-Math.abs(Math.sin(p * Math.PI * 2)) * 9 * dp * (1 - p * 0.65));
                    }
                }
                tuile(c, x + (l == partie.ligne ? secousse : 0), y + saut, tile,
                        lettre == null ? "" : lettre, etat, active, echelle, 0, 0);
            }
        }
    }

    /**
     * Une case du jeu. {@code echelleX} sert au retournement, {@code offsetY} au
     * petit saut de la ligne gagnante.
     */
    private void tuile(Canvas c, float x, float y, float taille, String lettre,
                       Partie.Etat etat, boolean actif, float echelleX, float offsetX, float offsetY) {
        if (etat == null) {
            etat = Partie.Etat.VIDE;
        }
        c.save();
        if (echelleX < 0.999f || offsetX != 0 || offsetY != 0) {
            c.translate(offsetX + x + taille / 2f, offsetY);
            c.scale(Math.max(0.02f, echelleX), 1f);
            c.translate(-(x + taille / 2f), 0);
        }
        int fond;
        int bord;
        int couleurTexte;
        float epaisseur;
        switch (etat) {
            case OK:
                fond = OK;
                bord = OK_BORD;
                couleurTexte = 0xFFFFFFFF;
                epaisseur = 1.5f * dp;
                break;
            case PRESENT:
                fond = PRESENT;
                bord = PRESENT;
                couleurTexte = PRESENT_TXT;
                epaisseur = 1.5f * dp;
                break;
            case ABSENT:
                fond = ABSENT;
                bord = ABSENT_BORD;
                couleurTexte = ABSENT_TXT;
                epaisseur = 1.5f * dp;
                break;
            case SAISIE:
                fond = S3;
                bord = ACCENT_BORD;
                couleurTexte = TXT;
                epaisseur = 2f * dp;
                break;
            default:
                fond = actif ? 0xFF202A3A : S2;
                bord = actif ? ACCENT_BORD : BORD;
                couleurTexte = TXT;
                epaisseur = actif ? 2f * dp : 1.4f * dp;
                break;
        }
        float marge = 1.4f * dp;
        float arc = Math.max(8 * dp, taille * 0.15f);
        rr.set(x + marge, y + marge, x + taille - marge, y + taille - marge);
        f.setStyle(Paint.Style.FILL);
        f.setColor(fond);
        c.drawRoundRect(rr, arc, arc, f);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(epaisseur);
        f.setColor(bord);
        c.drawRoundRect(rr, arc, arc, f);
        f.setStyle(Paint.Style.FILL);

        if (lettre != null && !lettre.isEmpty()) {
            texteCentre(c, lettre, x + taille / 2f, y + taille / 2f + 0.5f * dp,
                    Math.max(11 * dp, taille * 0.46f), couleurTexte, true);
        }
        if ((etat == Partie.Etat.OK || etat == Partie.Etat.PRESENT) && taille >= 26 * dp) {
            float s = Math.max(6 * dp, taille * 0.12f);
            float m = Math.max(5 * dp, taille * 0.10f);
            float cx = x + taille - m - s * 0.35f;
            float cy = y + taille - m - s * 0.35f;
            if (etat == Partie.Etat.OK) {
                f.setStyle(Paint.Style.STROKE);
                f.setStrokeWidth(Math.max(1.6f * dp, taille / 34f));
                f.setStrokeCap(Paint.Cap.ROUND);
                f.setColor(0xEBFFFFFF);
                chemin.reset();
                chemin.moveTo(cx - s * 0.55f, cy - s * 0.05f);
                chemin.lineTo(cx - s * 0.12f, cy + s * 0.42f);
                chemin.lineTo(cx + s * 0.60f, cy - s * 0.50f);
                c.drawPath(chemin, f);
                f.setStrokeCap(Paint.Cap.BUTT);
                f.setStyle(Paint.Style.FILL);
            } else {
                f.setColor(0xDC241A00);
                chemin.reset();
                chemin.moveTo(cx, cy - s * 0.55f);
                chemin.lineTo(cx + s * 0.62f, cy + s * 0.42f);
                chemin.lineTo(cx - s * 0.62f, cy + s * 0.42f);
                chemin.close();
                c.drawPath(chemin, f);
            }
        }
        c.restore();
    }

    private void pastille(Canvas c, long maintenant) {
        boolean alerteVive = alerte && maintenant < alerteJusqua;
        rr.set(statutGauche, statutTop, statutGauche + statutLargeur, statutTop + statutH);
        f.setStyle(Paint.Style.FILL);
        f.setColor(alerteVive ? ALERTE_FOND : S1);
        c.drawRoundRect(rr, statutH / 2f, statutH / 2f, f);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(alerteVive ? ALERTE_BORD : BORD);
        c.drawRoundRect(rr, statutH / 2f, statutH / 2f, f);
        f.setStyle(Paint.Style.FILL);
        if (alerteVive) {
            f.setColor(PRESENT);
            c.drawCircle(statutGauche + 16 * dp, statutTop + statutH / 2f, 3 * dp, f);
        }
        String texte = alerteVive ? messageAlerte
                : (messageNormal == null || messageNormal.isEmpty() ? langue.indice : messageNormal);
        float taille = 12 * dp;
        while (largeurTexte(texte, taille, false) > statutLargeur - 28 * dp && taille > 8 * dp) {
            taille -= 0.5f * dp;
        }
        texteCentre(c, texte, statutGauche + statutLargeur / 2f, statutTop + statutH / 2f + 0.5f * dp,
                taille, alerteVive ? 0xFFF0D9AE : TXT_DOUX, false);
    }

    private void clavier(Canvas c, long maintenant) {
        for (int r = 0; r < 3; r++) {
            for (int col = 0; col < tailleRangee[r]; col++) {
                char lettre = lettresTouches[r][col];
                Partie.Etat etat = etatsLettres.get(lettre);
                boolean enfoncee = maintenant < presseJusqua && presseCible == CIBLE_LETTRE && presseLettre == lettre;
                touche(c, touches[r][col], String.valueOf(lettre), etat, enfoncee, 1f);
            }
        }
        boolean effacerEnfoncee = maintenant < presseJusqua && presseCible == CIBLE_EFFACER;
        toucheAction(c, toucheEffacer, langue.effacer, Partie.Etat.VIDE, effacerEnfoncee, false);
        boolean validerEnfoncee = maintenant < presseJusqua && presseCible == CIBLE_VALIDER;
        toucheAction(c, toucheValider, langue.valider, Partie.Etat.OK, validerEnfoncee, true);
    }

    private void touche(Canvas c, RectF zone, String libelle, Partie.Etat etat, boolean enfoncee, float echelle) {
        int fond = S2;
        int bord = BORD;
        int couleur = TXT;
        if (etat != null) {
            if (etat == Partie.Etat.OK) {
                fond = OK;
                bord = OK_BORD;
                couleur = 0xFFFFFFFF;
            } else if (etat == Partie.Etat.PRESENT) {
                fond = PRESENT;
                bord = 0;
                couleur = PRESENT_TXT;
            } else if (etat == Partie.Etat.ABSENT) {
                fond = 0xFF262C35;
                bord = BORD;
                couleur = TXT_FAIBLE;
            }
        }
        if (enfoncee) {
            fond = etat == Partie.Etat.PRESENT ? 0xFFD08E2C : S3;
        }
        rr.set(zone);
        f.setStyle(Paint.Style.FILL);
        f.setColor(fond);
        c.drawRoundRect(rr, 8 * dp, 8 * dp, f);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(bord == 0 ? fond : bord);
        c.drawRoundRect(rr, 8 * dp, 8 * dp, f);
        f.setStyle(Paint.Style.FILL);
        texteCentre(c, libelle, zone.centerX(), zone.centerY() + 0.5f * dp,
                Math.min(17 * dp, zone.height() * 0.44f), couleur, true);
    }

    private void toucheAction(Canvas c, RectF zone, String libelle, Partie.Etat style,
                              boolean enfoncee, boolean principale) {
        int fond;
        int bord;
        int couleur;
        if (principale) {
            fond = enfoncee ? 0xFF3F72D8 : ACCENT;
            bord = ACCENT_BORD;
            couleur = 0xFFFFFFFF;
        } else {
            fond = enfoncee ? S3 : S2;
            bord = BORD_FORT;
            couleur = TXT_DOUX;
        }
        rr.set(zone);
        f.setStyle(Paint.Style.FILL);
        f.setColor(fond);
        c.drawRoundRect(rr, 10 * dp, 10 * dp, f);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1.2f * dp);
        f.setColor(bord);
        c.drawRoundRect(rr, 10 * dp, 10 * dp, f);
        f.setStyle(Paint.Style.FILL);
        float taille = Math.min(14 * dp, zone.height() * 0.38f);
        float dispo = zone.width() - 14 * dp;
        // Un libelle long (italien, allemand) ne doit jamais deborder du bouton.
        while (taille > 8 * dp && largeurTexte(libelle, taille, true) > dispo) {
            taille -= 0.5f * dp;
        }
        texteCentre(c, libelle, zone.centerX(), zone.centerY() + 0.5f * dp,
                taille, couleur, true);
    }

    private void pied(Canvas c) {
        rr.set(boutonPied);
        f.setStyle(Paint.Style.FILL);
        f.setColor(S1);
        c.drawRoundRect(rr, 12 * dp, 12 * dp, f);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(BORD_FORT);
        c.drawRoundRect(rr, 12 * dp, 12 * dp, f);
        f.setStyle(Paint.Style.FILL);
        float taille = 13 * dp;
        float dispo = boutonPied.width() - 16 * dp;
        while (taille > 9 * dp && largeurTexte(langue.nouvellePartie, taille, true) > dispo) {
            taille -= 0.5f * dp;
        }
        texteCentre(c, langue.nouvellePartie, boutonPied.centerX(), boutonPied.centerY() + 0.5f * dp,
                taille, TXT_DOUX, true);
    }

    private void dialogue(Canvas c, long maintenant) {
        c.drawColor(VOILE);
        float W = getWidth();
        float largeur = Math.min(360 * dp, W - 36 * dp);
        // La carte ne doit jamais depasser l'ecran : sur un petit telephone elle
        // se contente de la place disponible.
        float hauteur = Math.min(336 * dp, getHeight() - 56 * dp);
        float gauche = (W - largeur) / 2f;
        float haut = (getHeight() - hauteur) / 2f;
        carte.set(gauche, haut, gauche + largeur, haut + hauteur);

        rr.set(carte);
        f.setColor(S1);
        c.drawRoundRect(rr, 22 * dp, 22 * dp, f);
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(BORD_FORT);
        c.drawRoundRect(rr, 22 * dp, 22 * dp, f);
        f.setStyle(Paint.Style.FILL);

        float y = haut + 30 * dp;
        texteCentre(c, partie.gagne ? langue.bravo : langue.dommage, carte.centerX(), y,
                23 * dp, partie.gagne ? SUCCES : TXT, true);
        y += 22 * dp;
        texteCentre(c, partie.gagne
                        ? String.format(langue.trouveEn, partie.essaisUtilises)
                        : langue.motEtait,
                carte.centerX(), y, 12.5f * dp, TXT_DOUX, false);

        // Le mot secret est revele : style "bien place" s'il est trouve, gris
        // neutre sinon, pour ne pas laisser croire a une victoire.
        Partie.Etat styleMot = partie.gagne ? Partie.Etat.OK : Partie.Etat.ABSENT;
        y += 16 * dp;
        float tailleMot = 40 * dp;
        float ecartMot = 8 * dp;
        float largeurMot = 5 * tailleMot + 4 * ecartMot;
        float x = carte.centerX() - largeurMot / 2f;
        for (int i = 0; i < Partie.LONGUEUR; i++) {
            String lettre = i < partie.secret.length()
                    ? partie.secret.substring(i, i + 1).toUpperCase(Locale.ROOT) : "";
            tuile(c, x, y, tailleMot, lettre, styleMot, false, 1f, 0, 0);
            x += tailleMot + ecartMot;
        }
        y += tailleMot + 26 * dp;

        // Trois chiffres : parties, victoires, serie.
        String[] valeurs = {String.valueOf(stats.parties()),
                String.valueOf(stats.victoires()), String.valueOf(stats.serie())};
        String[] libelles = {langue.statParties, langue.statVictoires, langue.statSerie};
        float colonne = largeur / 3f;
        for (int i = 0; i < 3; i++) {
            float cx = carte.left + colonne * i + colonne / 2f;
            texteCentre(c, valeurs[i], cx, y, 20 * dp, TXT, true);
            texteCentre(c, libelles[i], cx, y + 16 * dp, 10 * dp, TXT_FAIBLE, false);
        }
        y += 40 * dp;

        // Repartition des victoires : les barres poussent depuis la ligne de base.
        int[] rep = stats.repartition();
        int max = 1;
        for (int v : rep) {
            max = Math.max(max, v);
        }
        float hauteurBarre = 84 * dp;
        float largeurBarre = Math.min(30 * dp, (largeur - 48 * dp) / 8f);
        float espaceBarre = 6 * dp;
        float totalBarres = 6 * largeurBarre + 5 * espaceBarre;
        // Le bouton est place avant les barres : celles-ci s'arretent au-dessus,
        // sinon les chiffres de l'axe passaient sous le bouton.
        float basBoutons = carte.bottom - 22 * dp - 44 * dp;
        float baseBarre = Math.min(y + hauteurBarre, basBoutons - 20 * dp);
        hauteurBarre = Math.max(28 * dp, baseBarre - y);
        float px = carte.centerX() - totalBarres / 2f;
        // Ligne de base : elle ancre les barres et evite l'effet "flottant".
        f.setStyle(Paint.Style.STROKE);
        f.setStrokeWidth(1 * dp);
        f.setColor(BORD_FORT);
        c.drawLine(px, baseBarre, px + totalBarres, baseBarre, f);
        f.setStyle(Paint.Style.FILL);
        float pousse = Math.min(1f, (maintenant - dialogueDebut) / 520f);
        float avance = 1f - (1f - pousse) * (1f - pousse);
        for (int i = 0; i < 6; i++) {
            float hMax = Math.max(3 * dp, hauteurBarre * (rep[i] / (float) max) * avance + (rep[i] > 0 ? 2 * dp : 0));
            int v = i + 1;
            boolean ici = partie.gagne && v == partie.essaisUtilises;
            rr.set(px, baseBarre - hMax, px + largeurBarre, baseBarre);
            f.setColor(ici ? ACCENT : S3);
            c.drawRoundRect(rr, 4 * dp, 4 * dp, f);
            if (rep[i] > 0) {
                texteCentre(c, String.valueOf(rep[i]), px + largeurBarre / 2f,
                        baseBarre - hMax - 8 * dp, 9.5f * dp, TXT_DOUX, false);
            }
            texteCentre(c, String.valueOf(v), px + largeurBarre / 2f, baseBarre + 10 * dp,
                    10 * dp, TXT_FAIBLE, false);
            px += largeurBarre + espaceBarre;
        }

        float basBoutonsFinal = basBoutons;
        boutonRejouer.set(carte.left + 24 * dp, basBoutonsFinal,
                carte.right - 24 * dp, basBoutonsFinal + 44 * dp);
        toucheAction(c, boutonRejouer, langue.rejouer, Partie.Etat.OK, false, true);
    }

    // ------------------------------------------------------------- texte

    private void texteCentre(Canvas c, String s, float cx, float cy, float taille, int couleur, boolean gras) {
        preparer(taille, couleur, gras);
        tx.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = tx.getFontMetrics();
        c.drawText(s, cx, cy - (fm.ascent + fm.descent) / 2f, tx);
    }

    private void texteGauche(Canvas c, String s, float x, float cy, float taille, int couleur, boolean gras) {
        preparer(taille, couleur, gras);
        tx.setTextAlign(Paint.Align.LEFT);
        Paint.FontMetrics fm = tx.getFontMetrics();
        c.drawText(s, x, cy - (fm.ascent + fm.descent) / 2f, tx);
    }

    private float largeurTexte(String s, float taille, boolean gras) {
        preparer(taille, TXT, gras);
        return tx.measureText(s);
    }

    private void preparer(float taille, int couleur, boolean gras) {
        tx.setTextSize(taille);
        tx.setColor(couleur);
        tx.setTypeface(gras ? policeGrasse : police);
    }

    // ------------------------------------------------------------ toucher

    private int cibleEn(float x, float y, float[] info) {
        // La carte de fin est modale : rien d'autre ne repond tant qu'elle est la.
        if (dialogue) {
            if (boutonRejouer.contains(x, y)) {
                return CIBLE_REJOUER;
            }
            if (carte.contains(x, y)) {
                return CIBLE_CARTE;
            }
            return CIBLE_FERMER;
        }
        for (int i = 0; i < puces.length; i++) {
            if (formeSelecteur > 0.55f && puces[i].contains(x, y)) {
                info[0] = i;
                return CIBLE_PUCE;
            }
        }
        if (zoneSelecteur.contains(x, y)) {
            return CIBLE_SELECTEUR;
        }
        for (int r = 0; r < 3; r++) {
            for (int col = 0; col < tailleRangee[r]; col++) {
                if (touches[r][col].contains(x, y)) {
                    info[0] = lettresTouches[r][col];
                    return CIBLE_LETTRE;
                }
            }
        }
        if (toucheEffacer.contains(x, y)) {
            return CIBLE_EFFACER;
        }
        if (toucheValider.contains(x, y)) {
            return CIBLE_VALIDER;
        }
        if (boutonPied.contains(x, y)) {
            return CIBLE_PIED;
        }
        return CIBLE_AUCUNE;
    }

    private int ciblePressee = CIBLE_AUCUNE;
    private float infoPressee;
    private final float[] infoToucher = new float[1];

    @Override
    public boolean onTouchEvent(MotionEvent evenement) {
        float x = evenement.getX();
        float y = evenement.getY();
        float[] info = infoToucher;
        info[0] = 0;
        switch (evenement.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                ciblePressee = cibleEn(x, y, info);
                infoPressee = info[0];
                if (ciblePressee == CIBLE_LETTRE) {
                    presseCible = CIBLE_LETTRE;
                    presseLettre = (char) info[0];
                    presseJusqua = System.currentTimeMillis() + 130;
                    invalidate();
                } else if (ciblePressee == CIBLE_EFFACER || ciblePressee == CIBLE_VALIDER) {
                    presseCible = ciblePressee;
                    presseJusqua = System.currentTimeMillis() + 130;
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                int relache = cibleEn(x, y, info);
                if (relache == ciblePressee && info[0] == infoPressee) {
                    agir(relache, infoPressee);
                }
                ciblePressee = CIBLE_AUCUNE;
                return true;
            case MotionEvent.ACTION_CANCEL:
                ciblePressee = CIBLE_AUCUNE;
                return true;
            default:
                return true;
        }
    }

    private void agir(int cible, float info) {
        switch (cible) {
            case CIBLE_PUCE:
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                changerLangue(Langue.values()[(int) info]);
                break;
            case CIBLE_SELECTEUR:
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                if (selecteurOuvert) {
                    replierSelecteur();
                } else {
                    deplierSelecteur();
                }
                break;
            case CIBLE_LETTRE:
                ajouterLettre((char) info);
                break;
            case CIBLE_EFFACER:
                effacerLettre();
                break;
            case CIBLE_VALIDER:
                validerEssai();
                break;
            case CIBLE_PIED:
                nouvellePartie();
                break;
            case CIBLE_REJOUER:
                rejouer();
                break;
            case CIBLE_FERMER:
                fermerDialogue();
                break;
            case CIBLE_CARTE:
            default:
                break;
        }
    }
}

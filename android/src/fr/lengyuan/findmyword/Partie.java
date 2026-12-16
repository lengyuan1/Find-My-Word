package fr.lengyuan.findmyword;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Etat d'une manche, sans aucune dependance a Android : les regles du jeu
 * peuvent donc etre verifiees hors interface.
 *
 * <p>Regles reprises de la version Windows : mot de 5 lettres, six essais, et
 * une seule fois chaque lettre dans un meme essai.</p>
 */
public final class Partie {

    public static final int ESSAIS = 6;
    public static final int LONGUEUR = 5;

    public enum Etat { VIDE, SAISIE, OK, PRESENT, ABSENT }

    public enum Refus { AUCUN, TROP_COURT, DOUBLON }

    public final String[][] lettres = new String[ESSAIS][LONGUEUR];
    public final Etat[][] etats = new Etat[ESSAIS][LONGUEUR];
    public final StringBuilder saisie = new StringBuilder();
    public final String[] joues = new String[ESSAIS];

    public String secret = "";
    public int ligne;
    public int essaisUtilises;
    public boolean finie;
    public boolean gagne;
    public long debut;
    public long dureeMs;

    public Partie() {
        vider();
    }

    public void vider() {
        for (int l = 0; l < ESSAIS; l++) {
            joues[l] = null;
            for (int c = 0; c < LONGUEUR; c++) {
                lettres[l][c] = "";
                etats[l][c] = Etat.VIDE;
            }
        }
        saisie.setLength(0);
        ligne = 0;
        essaisUtilises = 0;
        finie = false;
        gagne = false;
        dureeMs = 0;
        debut = System.currentTimeMillis();
    }

    public void demarrer(Banque banque) {
        vider();
        String tire = banque.reponse();
        secret = tire == null ? "" : tire.toLowerCase(Locale.ROOT);
        // Un secret invalide ne doit pas laisser une manche impossible a gagner.
        finie = secret.length() != LONGUEUR;
    }

    /**
     * Reprend une manche interrompue (rotation, application tuee en arriere-plan)
     * en rejouant les essais deja valides.
     */
    public void reprendre(String motSecret, String[] essais, long ecoule) {
        vider();
        secret = motSecret == null ? "" : motSecret.toLowerCase(Locale.ROOT);
        if (secret.length() != LONGUEUR) {
            finie = true;
            return;
        }
        if (essais != null) {
            for (String essai : essais) {
                String mot = normaliser(essai).toLowerCase(Locale.ROOT);
                if (mot.length() != LONGUEUR) {
                    continue;
                }
                saisie.setLength(0);
                saisie.append(mot);
                valider();
                if (finie) {
                    break;
                }
            }
        }
        // Le chronometre repart de la duree deja jouee, pas de zero.
        long ecouleSain = Math.max(0, ecoule);
        debut = System.currentTimeMillis() - ecouleSain;
        if (finie) {
            dureeMs = ecouleSain;
        }
    }

    public Refus ajouter(char c) {
        if (finie) {
            return Refus.AUCUN;
        }
        String lettre = normaliser(String.valueOf(c));
        if (lettre.isEmpty()) {
            return Refus.AUCUN;
        }
        if (saisie.length() >= LONGUEUR) {
            return Refus.AUCUN;
        }
        if (saisie.indexOf(lettre) >= 0) {
            return Refus.DOUBLON;
        }
        saisie.append(lettre);
        lettres[ligne][saisie.length() - 1] = lettre;
        etats[ligne][saisie.length() - 1] = Etat.SAISIE;
        return Refus.AUCUN;
    }

    public void effacer() {
        if (finie || saisie.length() == 0) {
            return;
        }
        saisie.setLength(saisie.length() - 1);
        lettres[ligne][saisie.length()] = "";
        etats[ligne][saisie.length()] = Etat.VIDE;
    }

    /**
     * Valide la ligne en cours : remplit les etats, avance d'une ligne et met a
     * jour gagne/finie. L'affichage, lui, etale la revelation dans le temps.
     */
    public Refus valider() {
        if (finie) {
            return Refus.AUCUN;
        }
        if (saisie.length() < LONGUEUR) {
            return Refus.TROP_COURT;
        }
        String proposition = saisie.toString().toLowerCase(Locale.ROOT);
        Etat[] resultat = evaluer(proposition, secret);
        for (int c = 0; c < LONGUEUR; c++) {
            lettres[ligne][c] = proposition.substring(c, c + 1).toUpperCase(Locale.ROOT);
            etats[ligne][c] = resultat[c];
        }
        joues[ligne] = proposition;
        essaisUtilises++;
        saisie.setLength(0);
        if (proposition.equals(secret)) {
            gagne = true;
            finie = true;
            dureeMs = System.currentTimeMillis() - debut;
            return Refus.AUCUN;
        }
        if (essaisUtilises >= ESSAIS) {
            gagne = false;
            finie = true;
            dureeMs = System.currentTimeMillis() - debut;
            return Refus.AUCUN;
        }
        ligne++;
        return Refus.AUCUN;
    }

    /** Grille de resultat d'un essai (algorithme Wordle, doublons compris). */
    public static Etat[] evaluer(String proposition, String secret) {
        Etat[] sortie = new Etat[LONGUEUR];
        if (proposition == null || secret == null
                || proposition.length() < LONGUEUR || secret.length() < LONGUEUR) {
            java.util.Arrays.fill(sortie, Etat.ABSENT);
            return sortie;
        }
        boolean[] consomme = new boolean[LONGUEUR];
        for (int i = 0; i < LONGUEUR; i++) {
            char ci = proposition.charAt(i);
            if (ci == secret.charAt(i)) {
                sortie[i] = Etat.OK;
                consomme[i] = true;
            } else {
                sortie[i] = Etat.ABSENT;
            }
        }
        for (int i = 0; i < LONGUEUR; i++) {
            if (sortie[i] == Etat.OK) {
                continue;
            }
            char ci = proposition.charAt(i);
            for (int j = 0; j < LONGUEUR; j++) {
                if (!consomme[j] && secret.charAt(j) == ci) {
                    consomme[j] = true;
                    sortie[i] = Etat.PRESENT;
                    break;
                }
            }
        }
        return sortie;
    }

    /** Retire les accents et ne garde que A-Z, en majuscules. */
    public static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String sansAccent = Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        StringBuilder sortie = new StringBuilder();
        for (char c : sansAccent.toUpperCase(Locale.ROOT).toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                sortie.append(c);
            }
        }
        return sortie.toString();
    }

    public long secondes() {
        long duree = finie ? dureeMs : System.currentTimeMillis() - debut;
        return Math.max(0, duree / 1000);
    }
}

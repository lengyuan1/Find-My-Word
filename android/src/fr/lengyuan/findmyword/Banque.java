package fr.lengyuan.findmyword;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Reserve de mots secrets d'une langue, lue depuis les assets
 * ({@code answers_xx.txt}, un mot de 5 lettres par ligne).
 *
 * <p>Comme dans la version Windows, le jeu n'impose pas de dictionnaire a la
 * saisie : un essai est accepte des lors qu'il fait 5 lettres distinctes. Cela
 * evite de refuser un mot courant absent d'une liste forcement incomplete.</p>
 */
public final class Banque {

    private static final HashMap<String, Banque> CACHE = new HashMap<>();

    private final Langue langue;
    private final List<String> reponses = new ArrayList<>();
    private final Random hasard = new Random();
    private String derniere = "";

    private Banque(Langue langue) {
        this.langue = langue;
    }

    public static synchronized Banque charger(Context contexte, Langue langue) {
        Banque deja = CACHE.get(langue.code);
        if (deja != null) {
            return deja;
        }
        Banque b = new Banque(langue);
        try (BufferedReader lecteur = new BufferedReader(new InputStreamReader(
                contexte.getAssets().open("answers_" + langue.code + ".txt"), "UTF-8"))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                String mot = ligne.trim().toLowerCase(Locale.ROOT);
                if (mot.length() == Partie.LONGUEUR) {
                    b.reponses.add(mot);
                }
            }
        } catch (IOException e) {
            b.reponses.clear();
        }
        // On ne memorise qu'une banque utilisable : sinon une lecture ratee une
        // seule fois condamnerait la langue jusqu'au redemarrage du processus.
        if (b.prete()) {
            CACHE.put(langue.code, b);
        }
        return b;
    }

    public boolean prete() {
        return !reponses.isEmpty();
    }

    /** Tire un mot secret, en evitant de repeter celui de la manche precedente. */
    public String reponse() {
        if (reponses.isEmpty()) {
            return "";
        }
        String choix = reponses.get(hasard.nextInt(reponses.size()));
        if (reponses.size() > 1 && choix.equals(derniere)) {
            choix = reponses.get((reponses.indexOf(choix) + 1) % reponses.size());
        }
        derniere = choix;
        return choix;
    }

    public Langue langue() {
        return langue;
    }
}

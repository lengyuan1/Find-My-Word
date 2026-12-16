package fr.lengyuan.findmyword;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Statistiques locales, separees par langue (une serie en francais n'a rien a
 * voir avec une serie en anglais), stockees dans SharedPreferences.
 */
public final class Stats {

    private static final String FICHIER = "find-my-word";

    private final SharedPreferences prefs;
    private final String prefixe;

    public Stats(Context contexte, Langue langue) {
        this.prefs = contexte.getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
        this.prefixe = langue.code + ".";
    }

    public int parties() {
        return prefs.getInt(prefixe + "parties", 0);
    }

    public int victoires() {
        return prefs.getInt(prefixe + "victoires", 0);
    }

    public int serie() {
        return prefs.getInt(prefixe + "serie", 0);
    }

    /** Repartition des victoires selon le nombre d'essais (index 0 a 5). */
    public int[] repartition() {
        int[] sortie = new int[Partie.ESSAIS];
        for (int i = 0; i < Partie.ESSAIS; i++) {
            sortie[i] = prefs.getInt(prefixe + "repartition" + i, 0);
        }
        return sortie;
    }

    public void enregistrer(boolean gagne, int essais) {
        SharedPreferences.Editor editeur = prefs.edit();
        editeur.putInt(prefixe + "parties", parties() + 1);
        if (gagne) {
            editeur.putInt(prefixe + "victoires", victoires() + 1);
            editeur.putInt(prefixe + "serie", serie() + 1);
            int index = Math.max(0, Math.min(Partie.ESSAIS - 1, essais - 1));
            editeur.putInt(prefixe + "repartition" + index, repartition()[index] + 1);
        } else {
            editeur.putInt(prefixe + "serie", 0);
        }
        editeur.apply();
    }
}

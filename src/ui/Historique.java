package ui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Statistiques du joueur, conservées d'une partie à l'autre dans un petit
 * fichier de propriétés du dossier personnel. Aucune donnée ne quitte la
 * machine : rien n'est envoyé sur le réseau.
 */
final class Historique {

    private int parties;
    private int victoires;
    private int serie;
    private int meilleureSerie;
    /** Nombre de victoires par nombre d'essais (index 1 à 6). */
    private final int[] repartition = new int[7];

    private static Path fichier() {
        String home = System.getProperty("user.home", ".");
        return Paths.get(home, ".find-my-word", "stats.properties");
    }

    static Historique charger() {
        Historique h = new Historique();
        Path f = fichier();
        if (!Files.isRegularFile(f)) {
            return h;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
            h.parties = lire(p, "parties");
            h.victoires = lire(p, "victoires");
            h.serie = lire(p, "serie");
            h.meilleureSerie = lire(p, "meilleureSerie");
            for (int i = 1; i <= 6; i++) {
                h.repartition[i] = lire(p, "essai" + i);
            }
        } catch (IOException | RuntimeException e) {
            // Fichier illisible : on repart de zéro plutôt que d'empêcher de jouer.
            return new Historique();
        }
        return h;
    }

    private static int lire(Properties p, String cle) {
        try {
            return Math.max(0, Integer.parseInt(p.getProperty(cle, "0").trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    void enregistrerPartie(boolean gagnee, int essais) {
        parties++;
        if (gagnee) {
            victoires++;
            serie++;
            meilleureSerie = Math.max(meilleureSerie, serie);
            int i = Math.max(1, Math.min(6, essais));
            repartition[i]++;
        } else {
            serie = 0;
        }
        sauvegarder();
    }

    private void sauvegarder() {
        Properties p = new Properties();
        p.setProperty("parties", String.valueOf(parties));
        p.setProperty("victoires", String.valueOf(victoires));
        p.setProperty("serie", String.valueOf(serie));
        p.setProperty("meilleureSerie", String.valueOf(meilleureSerie));
        for (int i = 1; i <= 6; i++) {
            p.setProperty("essai" + i, String.valueOf(repartition[i]));
        }
        Path f = fichier();
        try {
            Files.createDirectories(f.getParent());
            try (OutputStream out = Files.newOutputStream(f)) {
                p.store(out, "Find My Word - statistiques locales");
            }
        } catch (IOException | RuntimeException e) {
            // Disque protégé : les stats de la session restent affichées, sans être enregistrées.
        }
    }

    int parties() {
        return parties;
    }

    int victoires() {
        return victoires;
    }

    int serie() {
        return serie;
    }

    int meilleureSerie() {
        return meilleureSerie;
    }

    int repartition(int essai) {
        return repartition[Math.max(1, Math.min(6, essai))];
    }

    int maximumRepartition() {
        int max = 1;
        for (int i = 1; i <= 6; i++) {
            max = Math.max(max, repartition[i]);
        }
        return max;
    }

    int pourcentageVictoires() {
        return parties == 0 ? 0 : (int) Math.round(100.0 * victoires / parties);
    }
}

package words;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Lit un fichier JSON contenant un tableau de mots, sans aucune bibliothèque externe.
 *
 * <p>Le fichier est d'abord cherché dans le classpath (donc embarqué dans le JAR),
 * puis sur le disque : le jeu fonctionne aussi bien en double-cliquant le JAR
 * qu'en lançant {@code java} depuis la racine du projet.</p>
 */
public class JsonWordSet implements WordSet {

    private final List<String> mots = new ArrayList<>();
    private final Random hasard = new Random();

    public JsonWordSet(String chemin) throws IOException {
        String contenu = lire(chemin);
        for (String mot : extraireChaines(contenu)) {
            String propre = mot.trim().toLowerCase(Locale.ROOT);
            if (propre.length() == 5 && propre.chars().allMatch(Character::isLetter)) {
                mots.add(propre);
            }
        }
        if (mots.isEmpty()) {
            throw new IOException("Aucun mot de 5 lettres trouvé dans " + chemin);
        }
    }

    private String lire(String chemin) throws IOException {
        String nom = new File(chemin).getName();
        for (String ressource : new String[]{"/" + nom, "/mots.json"}) {
            try (InputStream in = JsonWordSet.class.getResourceAsStream(ressource)) {
                if (in != null) {
                    return new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }
        File fichier = new File(chemin);
        if (!fichier.isFile()) {
            throw new FileNotFoundException("Fichier de mots introuvable : " + chemin);
        }
        return Files.readString(fichier.toPath(), StandardCharsets.UTF_8);
    }

    /**
     * Récupère toutes les chaînes entre guillemets d'un JSON simple.
     * Suffisant pour {@code ["mot1", "mot2", ...]} et tolérant aux espaces,
     * retours à la ligne, virgules et au BOM.
     */
    static List<String> extraireChaines(String json) {
        List<String> out = new ArrayList<>();
        StringBuilder courant = new StringBuilder();
        boolean dansChaine = false;
        boolean echappe = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (!dansChaine) {
                if (c == '"') {
                    dansChaine = true;
                    courant.setLength(0);
                }
                continue;
            }
            if (echappe) {
                switch (c) {
                    case 'n' -> courant.append('\n');
                    case 't' -> courant.append('\t');
                    case 'r' -> courant.append('\r');
                    case 'b' -> courant.append('\b');
                    case 'f' -> courant.append('\f');
                    case 'u' -> {
                        if (i + 4 < json.length()) {
                            courant.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                    }
                    default -> courant.append(c);
                }
                echappe = false;
            } else if (c == '\\') {
                echappe = true;
            } else if (c == '"') {
                dansChaine = false;
                out.add(courant.toString());
            } else {
                courant.append(c);
            }
        }
        return out;
    }

    @Override
    public int size() {
        return mots.size();
    }

    @Override
    public String random() {
        return mots.get(hasard.nextInt(mots.size()));
    }

    @Override
    public String word(int index) {
        if (index < 0 || index >= mots.size()) {
            throw new IndexOutOfBoundsException("Index " + index + " hors de la liste (0.." + (mots.size() - 1) + ")");
        }
        return mots.get(index);
    }

    @Override
    public List<String> startingWith(char lettre) {
        char cible = Character.toLowerCase(lettre);
        List<String> out = new ArrayList<>();
        for (String mot : mots) {
            if (mot.charAt(0) == cible) {
                out.add(mot);
            }
        }
        return Collections.unmodifiableList(out);
    }
}

package words;

import java.util.List;

/**
 * Un ensemble de mots de 5 lettres utilisable par le jeu.
 *
 * <p>Cette interface était manquante dans le dépôt (seul le test existait),
 * ce qui empêchait la compilation du projet.</p>
 */
public interface WordSet {

    /**
     * @return le nombre de mots disponibles
     */
    int size();

    /**
     * @return un mot tiré au hasard
     */
    String random();

    /**
     * @param index position du mot, à partir de 0
     * @return le mot à cette position
     */
    String word(int index);

    /**
     * @param lettre première lettre recherchée
     * @return la liste des mots commençant par cette lettre
     */
    List<String> startingWith(char lettre);
}

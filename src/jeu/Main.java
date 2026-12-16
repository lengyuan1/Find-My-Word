package jeu;

import ui.FindMyWordFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Point d'entrée.
 *
 * <p>Sans argument : ouvre la fenêtre de jeu (le mode « logiciel » à double-clic).
 * Avec {@code --console} : lance la version texte d'origine dans le terminal.</p>
 */
public class Main {

    public static void main(String[] args) {
        boolean console = false;
        for (String arg : args) {
            if ("--console".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                console = true;
            }
        }

        if (console || !FindMyWordFrame.affichageDisponible()) {
            if (!console) {
                System.out.println("Pas d'affichage détecté : lancement en mode texte.");
            }
            new Game().start();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) {
            // on garde le look par défaut
        }
        SwingUtilities.invokeLater(() -> new FindMyWordFrame().setVisible(true));
    }
}

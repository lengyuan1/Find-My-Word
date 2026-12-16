package fr.lengyuan.findmyword;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;

/**
 * Unique ecran de l'application : tout le jeu est dessine par {@link VueJeu}.
 *
 * <p>Aucune bibliotheque externe : l'APK se construit avec les seuls outils du
 * SDK (aapt2, javac, d8, apksigner).</p>
 */
public class MainActivity extends Activity {

    private VueJeu vue;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        Window fenetre = getWindow();
        fenetre.setStatusBarColor(0xFF0E1116);
        fenetre.setNavigationBarColor(0xFF0E1116);
        fenetre.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        // Le jeu n'a pas de champ de saisie : on empeche le clavier systeme de
        // s'inviter. Sans cela son voile translucide recouvre tout l'ecran.
        fenetre.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        vue = new VueJeu(this);
        vue.setFocusable(true);
        vue.setFocusableInTouchMode(true);
        setContentView(vue);
        cacherClavier();
        String impose = getIntent() != null ? getIntent().getStringExtra("mot") : null;
        if (impose != null) {
            vue.motImpose(impose);
        }
    }

    private void cacherClavier() {
        if (vue == null) {
            return;
        }
        InputMethodManager imm =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(vue.getWindowToken(), 0);
        }
    }

    @Override
    public boolean onKeyDown(int touche, KeyEvent evenement) {
        if (vue == null) {
            return super.onKeyDown(touche, evenement);
        }
        if (vue.dialogueOuvert()) {
            if (touche == KeyEvent.KEYCODE_BACK) {
                vue.fermerDialogue();
                return true;
            }
            if (touche == KeyEvent.KEYCODE_ENTER) {
                vue.rejouer();
                return true;
            }
        }
        if (touche == KeyEvent.KEYCODE_ENTER || touche == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            vue.validerEssai();
            return true;
        }
        if (touche == KeyEvent.KEYCODE_DEL) {
            vue.effacerLettre();
            return true;
        }
        int caractere = evenement.getUnicodeChar();
        if (caractere >= 'a' && caractere <= 'z') {
            vue.ajouterLettre((char) (caractere - 32));
            return true;
        }
        if (caractere >= 'A' && caractere <= 'Z') {
            vue.ajouterLettre((char) caractere);
            return true;
        }
        return super.onKeyDown(touche, evenement);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (vue != null) {
            vue.reveiller();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (vue != null) {
            vue.endormir();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) {
            cacherClavier();
            if (vue != null) {
                vue.reveiller();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (vue != null && vue.dialogueOuvert()) {
            vue.fermerDialogue();
            return;
        }
        super.onBackPressed();
    }
}

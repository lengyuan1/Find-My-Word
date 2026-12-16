package fr.lengyuan.findmyword;

/**
 * Une langue jouable : ses textes d'interface et son clavier.
 *
 * <p>Les dictionnaires ne sont pas ici : ils sont charges depuis les assets par
 * {@link Banque}, avec le code de la langue comme suffixe de fichier. Ainsi un
 * paquet de langue reste coherent (textes + clavier + mots changes ensemble).</p>
 */
public enum Langue {

    EN("en", "EN", new String[]{"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"},
            "5 letters \u00B7 6 tries",
            "One of each letter per guess.",
            "Time", "Tries",
            "right spot", "wrong spot", "absent",
            "Letter already used",
            "Needs 5 letters",
            "tries left", "Last try!",
            "Found in %d",
            "The word was %s",
            "New game", "Delete", "Enter",
            "Nice!", "So close",
            "The word was",
            "Played", "Won", "Streak",
            "Play again", "Copy", "Close", "Copied", "English"),

    FR("fr", "FR", new String[]{"AZERTYUIOP", "QSDFGHJKLM", "WXCVBN"},
            "5 lettres \u00B7 6 essais",
            "Une seule fois chaque lettre par essai.",
            "Temps", "Essais",
            "bien plac\u00E9", "mal plac\u00E9", "absent",
            "Lettre d\u00E9j\u00E0 utilis\u00E9e",
            "Il faut 5 lettres",
            "essais restants", "Dernier essai\u00A0!",
            "Trouv\u00E9 en %d",
            "Le mot \u00E9tait %s",
            "Nouvelle partie", "Effacer", "Valider",
            "Bravo\u00A0!", "Dommage",
            "Le mot \u00E9tait",
            "Parties", "Victoires", "S\u00E9rie",
            "Rejouer", "Copier", "Fermer", "Copi\u00E9", "Fran\u00E7ais"),

    ES("es", "ES", new String[]{"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"},
            "5 letras \u00B7 6 intentos",
            "Una sola vez cada letra por intento.",
            "Tiempo", "Intentos",
            "bien colocada", "mal colocada", "ausente",
            "Letra ya usada",
            "Faltan letras",
            "intentos", "\u00A1\u00DAltimo intento!",
            "Encontrada en %d",
            "La palabra era %s",
            "Nueva partida", "Borrar", "Enviar",
            "\u00A1Bien!", "Casi",
            "La palabra era",
            "Partidas", "Victorias", "Racha",
            "Jugar otra vez", "Copiar", "Cerrar", "Copiado", "Espa\u00F1ol"),

    DE("de", "DE", new String[]{"QWERTZUIOP", "ASDFGHJKL", "YXCVBNM"},
            "5 Buchstaben \u00B7 6 Versuche",
            "Jeder Buchstabe nur einmal pro Versuch.",
            "Zeit", "Versuche",
            "richtig", "falsch platziert", "nicht drin",
            "Buchstabe schon benutzt",
            "5 Buchstaben n\u00F6tig",
            "Versuche \u00FCbrig", "Letzter Versuch!",
            "In %d gefunden",
            "Das Wort war %s",
            "Neues Spiel", "L\u00F6schen", "Eingeben",
            "Super!", "Schade",
            "Das Wort war",
            "Spiele", "Siege", "Serie",
            "Nochmal", "Kopieren", "Schlie\u00DFen", "Kopiert", "Deutsch"),

    IT("it", "IT", new String[]{"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"},
            "5 lettere \u00B7 6 tentativi",
            "Una sola volta ogni lettera per tentativo.",
            "Tempo", "Tentativi",
            "ben posizionata", "mal posizionata", "assente",
            "Lettera gi\u00E0 usata",
            "Servono 5 lettere",
            "tentativi rimasti", "Ultimo tentativo!",
            "Trovata in %d",
            "La parola era %s",
            "Nuova partita", "Cancella", "Invia",
            "Bravo!", "Peccato",
            "La parola era",
            "Partite", "Vittorie", "Serie",
            "Rigioca", "Copia", "Chiudi", "Copiato", "Italiano");

    public final String code;
    /** Etiquette courte affichee dans le selecteur de langue. */
    public final String sigle;
    public final String[] rangees;
    public final String sousTitre;
    public final String indice;
    public final String libelleTemps;
    public final String libelleEssais;
    public final String legendeOk;
    public final String legendePresent;
    public final String legendeAbsent;
    public final String alerteDoublon;
    public final String alerteCourt;
    public final String motReste;
    public final String dernierEssai;
    public final String trouveEn;
    public final String motEtaitPhrase;
    public final String nouvellePartie;
    public final String effacer;
    public final String valider;
    public final String bravo;
    public final String dommage;
    public final String motEtait;
    public final String statParties;
    public final String statVictoires;
    public final String statSerie;
    public final String rejouer;
    public final String copier;
    public final String fermer;
    public final String copie;
    /** Nom de la langue dans cette langue : "Francais", "Deutsch"... */
    public final String nom;

    Langue(String code, String sigle, String[] rangees,
           String sousTitre, String indice,
           String libelleTemps, String libelleEssais,
           String legendeOk, String legendePresent, String legendeAbsent,
           String alerteDoublon, String alerteCourt,
           String motReste, String dernierEssai,
           String trouveEn, String motEtaitPhrase,
           String nouvellePartie, String effacer, String valider,
           String bravo, String dommage, String motEtait,
           String statParties, String statVictoires, String statSerie,
           String rejouer, String copier, String fermer, String copie, String nom) {
        this.code = code;
        this.sigle = sigle;
        this.rangees = rangees;
        this.sousTitre = sousTitre;
        this.indice = indice;
        this.libelleTemps = libelleTemps;
        this.libelleEssais = libelleEssais;
        this.legendeOk = legendeOk;
        this.legendePresent = legendePresent;
        this.legendeAbsent = legendeAbsent;
        this.alerteDoublon = alerteDoublon;
        this.alerteCourt = alerteCourt;
        this.motReste = motReste;
        this.dernierEssai = dernierEssai;
        this.trouveEn = trouveEn;
        this.motEtaitPhrase = motEtaitPhrase;
        this.nouvellePartie = nouvellePartie;
        this.effacer = effacer;
        this.valider = valider;
        this.bravo = bravo;
        this.dommage = dommage;
        this.motEtait = motEtait;
        this.statParties = statParties;
        this.statVictoires = statVictoires;
        this.statSerie = statSerie;
        this.rejouer = rejouer;
        this.copier = copier;
        this.fermer = fermer;
        this.copie = copie;
        this.nom = nom;
    }

    public String reste(int n) {
        return this == EN ? n + " " + motReste : n + " " + motReste;
    }
}

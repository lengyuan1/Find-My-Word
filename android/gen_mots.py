"""Genere les dictionnaires de mots de 5 lettres pour l'app Android.

Entree  : assets/_freq_<lang>.txt (listes de frequence OpenSubtitles, mot<TAB>occurrences)
Sortie  : assets/answers_<lang>.txt  (mots secrets, les plus courants)
          assets/dict_<lang>.txt     (mots acceptes a la saisie, plus large)
"""
import pathlib
import re

BASE = pathlib.Path(r"C:\Users\franc\FindMyWord\android\assets")
FR_CURATED = pathlib.Path(r"C:\Users\franc\FindMyWord\repo\mots_fr_5_lettres_equilibres_1000.json")

MOT = re.compile(r"^[a-z]{5}$")
CIBLES = {"en": 1200, "fr": 1200, "es": 1200, "de": 1200, "it": 1200}
DICO = 14000


def lire_freq(chemin):
    mots = []
    vus = set()
    for ligne in chemin.read_text(encoding="utf-8", errors="ignore").splitlines():
        morceau = ligne.split(" ")[0].strip().lower()
        if MOT.match(morceau) and morceau not in vus:
            vus.add(morceau)
            mots.append(morceau)
    return mots


for langue, cible in CIBLES.items():
    src = BASE / ("_freq_%s.txt" % langue)
    if not src.exists():
        print(langue, "manquant")
        continue
    mots = lire_freq(src)
    dico = mots[:DICO]
    if langue == "fr" and FR_CURATED.exists():
        import json
        cur = [m.lower() for m in json.loads(FR_CURATED.read_text(encoding="utf-8"))]
        cur = [m for m in cur if MOT.match(m)]
        # les mots verifies a la main passent devant, puis la frequence complete
        restants = [m for m in mots if m not in set(cur)]
        answers = cur + restants
        dico = list(dict.fromkeys(cur + dico))
    else:
        answers = mots
    answers = answers[:cible]
    (BASE / ("answers_%s.txt" % langue)).write_text("\n".join(answers), encoding="utf-8")
    (BASE / ("dict_%s.txt" % langue)).write_text("\n".join(dico), encoding="utf-8")
    print("%s: %d reponses, %d mots acceptes, ex. %s" % (langue, len(answers), len(dico), ", ".join(answers[:8])))

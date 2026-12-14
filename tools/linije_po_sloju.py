#!/usr/bin/env python3
"""
Broj linija koda po sloju za Deo A i Deo B (za poređenje u dokumentaciji).

Pokretanje iz korena repozitorijuma:
    python3 tools/linije_po_sloju.py          tabela za terminal
    python3 tools/linije_po_sloju.py --md     markdown tabela za dokumentaciju

"Kod" = linije bez praznih, komentara, package i import naredbi.
"Ukupno" = sve linije fajla.
"""
import re
import sys
from pathlib import Path

ARGS = [a for a in sys.argv[1:] if not a.startswith("--")]
KOREN = Path(ARGS[0]) if ARGS else Path(".")

A = KOREN / "deo-a/src/main/java/nemanjav/soa_a"
B = KOREN / "deo-b/src/main/java/nemanjav/soa_b"

# Sloj -> (paketi u A, paketi u B). Fajl ide u prvi sloj čiji paket se poklapa.
SLOJEVI = [
    ("REST / kontroleri",        ["rest"],     ["controller"]),
    ("Obrada grešaka",           ["rest/error"], ["exception"]),
    ("Servisi",                  ["service"],  ["service"]),
    ("Pristup bazi (DAO / repo)", ["dao"],      ["repository"]),
    ("Entiteti / modeli",        ["data"],     ["entity"]),
    ("DTO",                      ["dto"],      ["dto"]),
    ("Ostalo (pokretanje, konfiguracija)", [""], ["config", ""]),
]
# Klijent za opterećenje je zajednički alat, ne deo aplikacije.
IZUZETO_A = ["loadtest"]


def linije(fajl):
    ukupno, kod = 0, 0
    u_komentaru = False
    for red in fajl.read_text(encoding="utf-8").splitlines():
        ukupno += 1
        s = red.strip()
        if u_komentaru:
            if "*/" in s:
                u_komentaru = False
                s = s.split("*/", 1)[1].strip()
            else:
                continue
        if s.startswith("/*"):
            if "*/" not in s:
                u_komentaru = True
            continue
        if not s or s.startswith("//") or s.startswith("*"):
            continue
        if s.startswith("import ") or s.startswith("package "):
            continue
        kod += 1
    return ukupno, kod


def sloj_za(rel, idx):
    # Najduži paket koji se poklapa (rest/error pre rest).
    najbolji, duzina = None, -1
    for naziv, *paketi in SLOJEVI:
        for p in paketi[idx]:
            if p == "":
                ok = "/" not in rel
            else:
                ok = rel.startswith(p + "/")
            if ok and len(p) > duzina:
                najbolji, duzina = naziv, len(p)
    return najbolji


def prebroj(osnova, idx, izuzeto=()):
    rez = {naziv: [0, 0, 0] for naziv, *_ in SLOJEVI}   # fajlova, ukupno, kod
    for f in sorted(osnova.rglob("*.java")):
        rel = f.relative_to(osnova).as_posix()
        if any(rel.startswith(x + "/") for x in izuzeto):
            continue
        sloj = sloj_za(rel, idx)
        if sloj is None:
            print("Nije razvrstano:", rel, file=sys.stderr)
            continue
        u, k = linije(f)
        rez[sloj][0] += 1
        rez[sloj][1] += u
        rez[sloj][2] += k
    return rez


ra = prebroj(A, 0, IZUZETO_A)
rb = prebroj(B, 1)

ZAGLAVLJE = ["Sloj", "A fajlova", "A kod", "B fajlova", "B kod", "B / A"]
redovi = []
ta = [0, 0, 0]
tb = [0, 0, 0]
for naziv, *_ in SLOJEVI:
    a, b = ra[naziv], rb[naziv]
    odnos = f"{b[2] / a[2]:.0%}" if a[2] else "-"
    redovi.append([naziv, a[0], a[2], b[0], b[2], odnos])
    for i in range(3):
        ta[i] += a[i]
        tb[i] += b[i]
ukupno = ["Ukupno", ta[0], ta[2], tb[0], tb[2], f"{tb[2] / ta[2]:.0%}"]


def markdown():
    print("| " + " | ".join(ZAGLAVLJE) + " |")
    print("|---|" + "---:|" * (len(ZAGLAVLJE) - 1))
    for r in redovi:
        print("| " + " | ".join(str(x) for x in r) + " |")
    print("| " + " | ".join(f"**{x}**" for x in ukupno) + " |")


def terminal():
    sve = [ZAGLAVLJE] + [[str(x) for x in r] for r in redovi + [ukupno]]
    sirine = [max(len(r[i]) for r in sve) for i in range(len(ZAGLAVLJE))]

    def red(celije):
        delovi = [celije[0].ljust(sirine[0])]
        delovi += [c.rjust(w) for c, w in zip(celije[1:], sirine[1:])]
        return "│ " + " │ ".join(delovi) + " │"

    def linija(levo, sredina, desno):
        return levo + sredina.join("─" * (w + 2) for w in sirine) + desno

    print(linija("┌", "┬", "┐"))
    print(red(ZAGLAVLJE))
    print(linija("├", "┼", "┤"))
    for r in redovi:
        print(red([str(x) for x in r]))
    print(linija("├", "┼", "┤"))
    print(red([str(x) for x in ukupno]))
    print(linija("└", "┴", "┘"))


if "--md" in sys.argv:
    markdown()
else:
    print("Linije koda po sloju (bez praznih, komentara, package i import)\n")
    terminal()
print()
print(f"Sve linije (sa komentarima i praznim): A = {ta[1]}, B = {tb[1]}")

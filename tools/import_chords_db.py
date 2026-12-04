#!/usr/bin/env python3
"""Konversi tombatossals/chords-db (MIT) ke model Chord ChordIn, dengan validasi.

Pemakaian (jalankan dengan -I; data unduhan jangan dimasukkan ke repo):
    git clone --depth 1 https://github.com/tombatossals/chords-db.git /path/ke/chords-db
    python3 -I tools/import_chords_db.py /path/ke/chords-db/lib/guitar.json            # laporan
    python3 -I tools/import_chords_db.py /path/ke/chords-db/lib/guitar.json --emit     # + kode Kotlin

Aturan konversi mengikuti batasan model: posisi terendah (baseFret 1), fret 1..4,
maksimal satu barre oleh telunjuk. Posisi yang tidak memenuhi dilaporkan beserta alasannya.
"""
import json
import re
import sys
from collections import Counter

OPEN_PC = [4, 9, 2, 7, 11, 4]            # E A D G B e
OPEN_MIDI = [40, 45, 50, 55, 59, 64]
ROOT_PC = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}
FINGER = {1: "Index", 2: "Middle", 3: "Ring", 4: "Pinky"}

# suffix chords-db -> (akhiran nama di ChordIn, rumus nada dalam semiton dari akar)
SUFFIXES = {
    "major": ("", {0, 4, 7}),
    "minor": ("m", {0, 3, 7}),
    "7": ("7", {0, 4, 7, 10}),
    "maj7": ("maj7", {0, 4, 7, 11}),
    "m7": ("m7", {0, 3, 7, 10}),
    "sus2": ("sus2", {0, 2, 7}),
    "sus4": ("sus4", {0, 5, 7}),
    "add9": ("add9", {0, 4, 7, 2}),
    "6": ("6", {0, 4, 7, 9}),
    "m6": ("m6", {0, 3, 7, 9}),
    "dim": ("dim", {0, 3, 6}),
}
BY_ENDING = {ending: suffix for suffix, (ending, _) in SUFFIXES.items()}


def root_pc(key):
    return (ROOT_PC[key[0]] + (1 if key.endswith("#") else -1 if key.endswith("b") else 0)) % 12


def absolute_frets(pos):
    base = pos["baseFret"]
    return [f if f <= 0 else f + base - 1 for f in pos["frets"]]


def convert(key, suffix, pos):
    """Kembalikan (chord_dict, None) atau (None, alasan)."""
    if pos["baseFret"] != 1:
        return None, "baseFret > 1"
    frets, fingers = pos["frets"], pos["fingers"]
    barres = pos.get("barres", [])
    if len(barres) > 1:
        return None, "lebih dari satu barre"
    muted = [s for s, f in enumerate(frets) if f == -1]
    opened = [s for s, f in enumerate(frets) if f == 0]
    fretted = [s for s, f in enumerate(frets) if f > 0]
    if not fretted:
        return None, "tidak ada senar yang ditekan"
    if any(fingers[s] != 0 for s in muted + opened):
        return None, "jari tercatat di senar kosong/mati (data tidak bersih)"
    if any(frets[s] > 4 for s in fretted):
        return None, "fret > 4"
    if any(fingers[s] not in FINGER for s in fretted):
        return None, "jari tidak ditentukan"

    barre = None
    if barres:
        b = barres[0]
        on_bar = [s for s in fretted if frets[s] == b]
        if any(fingers[s] != 1 for s in on_bar):
            return None, "mini-barre bukan telunjuk"
        index_strings = [s for s in on_bar]
        if len(index_strings) < 2:
            return None, "barre tidak valid"
        lo, hi = min(index_strings), max(index_strings)
        if any(frets[s] <= 0 for s in range(lo, hi + 1)):
            return None, "senar kosong/mati di dalam barre"
        barre = {"fret": b, "from": lo, "to": hi}
        dots = [s for s in fretted if not (frets[s] == b and fingers[s] == 1)]
    else:
        dots = fretted
    if any(fingers[s] == 1 and barre for s in dots):
        return None, "telunjuk dipakai dua kali"
    used = [fingers[s] for s in dots]
    if len(used) != len(set(used)):
        return None, "mini-barre (satu jari di banyak senar)"

    chord = {
        "muted": muted, "open": opened, "barre": barre,
        "dots": [(s, frets[s], FINGER[fingers[s]]) for s in dots],
    }
    return chord, None


def pitches(pos):
    return [OPEN_MIDI[s] + f for s, f in enumerate(absolute_frets(pos)) if f >= 0]


def check_notes(key, suffix, pos):
    """Cocokkan nada dengan rumus akor dan dengan field midi milik dataset."""
    problems = []
    midi = pitches(pos)
    if midi != pos["midi"]:
        problems.append(f"midi tidak cocok {midi} vs {pos['midi']}")
    root, formula = root_pc(key), SUFFIXES[suffix][1]
    pcs = {(m - root) % 12 for m in midi}
    if not pcs <= formula:
        problems.append(f"nada di luar akor {sorted(pcs - formula)}")
    if formula - pcs - {7}:
        problems.append(f"nada akor hilang {sorted(formula - pcs - {7})}")
    if (midi[0] - root) % 12 != 0:
        problems.append("bass bukan nada dasar")
    return problems


def level(chord):
    simple = chord["barre"] is None and len(chord["dots"]) <= 3 and all(d[2] != "Pinky" for d in chord["dots"])
    return "Basic" if simple else "Intermediate"


def kotlin(name, chord):
    ints = lambda xs: ", ".join(map(str, xs))
    parts = [f'Chord("{name}", Level.{level(chord)}']
    if chord["muted"]:
        parts.append(f"muted = listOf({ints(chord['muted'])})")
    if chord["open"]:
        parts.append(f"open = listOf({ints(chord['open'])})")
    if chord["barre"]:
        b = chord["barre"]
        parts.append(f"barre = Barre({b['fret']}, {b['from']}, {b['to']})")
    dots = ", ".join(f"dot({s}, {f}, Finger.{fn})" for s, f, fn in chord["dots"])
    parts.append(f"dots = listOf({dots})")
    return "        " + ", ".join(parts) + "),"


def main():
    path = sys.argv[1]
    emit = "--emit" in sys.argv
    db = json.load(open(path))
    entries = {}
    for items in db["chords"].values():
        for item in items:
            if item["suffix"] in SUFFIXES:
                entries[(item["key"], item["suffix"])] = item

    # 1) Bandingkan 31 chord tulisan tangan di SampleData dengan dataset
    sample = open("app/src/main/java/com/example/chordin/data/SampleData.kt").read()
    names = re.findall(r'Chord\("([^"]+)"', sample)
    print("== Perbandingan chord tulisan tangan vs dataset ==")
    same = diff = missing = finger_only = 0
    for name in names:
        m = re.match(r"([A-G][#b]?)(.*)$", name)
        suffix = BY_ENDING.get(m.group(2))
        item = entries.get((m.group(1), suffix))
        if not item:
            missing += 1
            print(f"  ?  {name}: tidak ada di dataset")
            continue
        pos = item["positions"][0]
        chord, why = convert(m.group(1), suffix, pos)
        hand = re.search(r'Chord\("%s",.*?(?=\n\s*(?:Chord\(|//|\)))' % re.escape(name), sample, re.S).group(0)
        hand_dots = sorted((int(a), int(b), c) for a, b, c in re.findall(r"dot\((\d+), (\d+), Finger\.(\w+)\)", hand))
        if chord is None:
            diff += 1
            print(f"  -  {name}: dataset tidak bisa dikonversi ({why})")
            continue
        theirs = sorted(chord["dots"])
        if hand_dots == theirs:
            same += 1
        elif [d[:2] for d in hand_dots] == [d[:2] for d in theirs]:
            finger_only += 1
            print(f"  ~  {name}: posisi sama, pilihan jari beda\n       tangan : {[d[2] for d in hand_dots]}\n       dataset: {[d[2] for d in theirs]}")
        else:
            diff += 1
            print(f"  !  {name}: bentuk beda\n       tangan : {hand_dots}\n       dataset: {theirs}")
    print(f"  identik: {same}, posisi sama/jari beda: {finger_only}, bentuk beda: {diff}, tidak ada: {missing}\n")

    # 2) Konversi seluruh subset
    ok, rejected, bad_notes, out = [], Counter(), [], []
    for (key, suffix), item in sorted(entries.items(), key=lambda kv: (root_pc(kv[0][0]), kv[0][1])):
        pos = item["positions"][0]
        chord, why = convert(key, suffix, pos)
        if chord is None:
            rejected[why] += 1
            continue
        problems = check_notes(key, suffix, pos)
        name = key + SUFFIXES[suffix][0]
        if problems:
            bad_notes.append((name, problems))
            continue
        ok.append(name)
        out.append((name, chord))
    print("== Konversi subset ==")
    print(f"  total kandidat : {len(entries)}")
    print(f"  lolos semua    : {len(ok)}")
    print(f"  ditolak model  : {sum(rejected.values())}  {dict(rejected)}")
    print(f"  gagal cek nada : {len(bad_notes)}")
    for name, problems in bad_notes:
        print(f"     {name}: {problems}")
    if emit:
        print("\n== Kode Kotlin (hanya chord yang belum ada di SampleData) ==")
        have = set(names)
        for name, chord in out:
            if name not in have:
                print(kotlin(name, chord))


if __name__ == "__main__":
    main()

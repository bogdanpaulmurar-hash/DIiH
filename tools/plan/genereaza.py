#!/usr/bin/env python3
"""Reface plan-citire.js din plan2027.json (programul tipărit) și duminici2028.json.

2027 = programul integral „Citim Biblia cu Pr. Costin Butnar – în ritmul Bisericii” (Suflet Transilvan).
2028 = aceleași lecturi, potrivite pe Paștile din 16 aprilie 2028:
  - de la Duminica Vameșului până la Rusalii: la aceeași distanță de Paști ca în 2027;
  - prorocii cu zi proprie: la data lor (Zaharia: 1–5 februarie, înainte de Triod); de la 15 noiembrie: la aceeași dată;
  - restul: aceeași ordine, împărțită după numărul de capitole pe zilele disponibile
    (Paralipomena se mută după Regi, pentru că înainte de Triod sunt doar 36 de zile).
Rulare: python3 tools/plan/genereaza.py
"""
import json, re, os, datetime as dt
from collections import Counter

AICI = os.path.dirname(os.path.abspath(__file__))
D = dt.date
P27, P28 = D(2027, 5, 2), D(2028, 4, 16)
zi = lambda d, n: d + dt.timedelta(n)
md = lambda d: d.strftime('%m-%d')

# nume din program -> (prescurtarea din aplicație, capitole în aplicație)
CARTI = {
 'Facerea': ('Fac.', 50), 'Ieșirea': ('Ieș.', 40), 'Leviticul': ('Lev.', 27), 'Numerii': ('Num.', 36), 'Deuteronomul': ('Deut.', 34),
 'Iosua Navi': ('Ios.', 24), 'Judecători': ('Jud.', 21), 'Rut': ('Rut', 4), 'I Regi': ('1 Regi', 31), 'II Regi': ('2 Regi', 24),
 'III Regi': ('3 Regi', 22), 'IV Regi': ('4 Regi', 25), 'I Paralipomena': ('1 Par.', 29), 'II Paralipomena': ('2 Par.', 36),
 'I Ezdra': ('1 Ezdr.', 10), 'Neemia': ('Neem.', 13), 'Estera': ('Est.', 10), 'Iov': ('Iov', 42), 'Pildele': ('Prov.', 31),
 'Ecclesiastul': ('Ecl.', 12), 'Cântarea Cântărilor': ('Cânt.', 8), 'Isaia': ('Isa.', 66), 'Ieremia': ('Ier.', 52),
 'Plângerile': ('Plâng.', 5), 'Iezechiel': ('Iez.', 48), 'Daniel': ('Dan.', 12), 'Osea': ('Os.', 14), 'Amos': ('Am.', 9),
 'Miheia': ('Miheia', 7), 'Ioil': ('Ioil', 3), 'Avdie': ('Avd.', 1), 'Iona': ('Iona', 4), 'Naum': ('Naum', 3), 'Avacum': ('Avac.', 3),
 'Sofonie': ('Sof.', 3), 'Agheu': ('Ag.', 2), 'Zaharia': ('Zah.', 14), 'Maleahi': ('Mal.', 4), 'Tobit': ('Tob.', 14),
 'Iudita': ('Iud.', 16), 'Baruh': ('Bar.', 5), 'Epistola lui Ieremia': ('Ep. Ier.', 1), 'Cântarea celor trei tineri': ('Cânt. 3 tin.', 1),
 'III Ezdra': ('3 Ezdr.', 9), 'Înțelepciunea lui Solomon': ('Înț.', 19), 'Isus Sirah': ('Sir.', 51), 'Istoria Susanei': ('Sus.', 1),
 'Bel și balaurul': ('Bel', 1), 'I Macabei': ('1 Mac.', 16), 'II Macabei': ('2 Mac.', 15), 'III Macabei': ('3 Mac.', 7),
 'Rugăciunea lui Manase': ('Man.', 1),
 'Matei': ('Mat.', 28), 'Marcu': ('Marc.', 16), 'Luca': ('Luc.', 24), 'Ioan': ('Ioan', 21), 'Fapte': ('Fapte', 28),
 'Romani': ('Rom.', 16), 'I Corinteni': ('1 Cor.', 16), 'II Corinteni': ('2 Cor.', 13), 'Galateni': ('Gal.', 6), 'Efeseni': ('Efes.', 6),
 'Filipeni': ('Filip.', 4), 'Coloseni': ('Col.', 4), 'I Tesaloniceni': ('1 Tes.', 5), 'II Tesaloniceni': ('2 Tes.', 3),
 'I Timotei': ('1 Tim.', 6), 'II Timotei': ('2 Tim.', 4), 'Tit': ('Tit', 3), 'Filimon': ('Filim.', 1), 'Evrei': ('Evr.', 13),
 'Iacov': ('Iac.', 5), 'I Petru': ('1 Pet.', 5), 'II Petru': ('2 Pet.', 3), 'I Ioan': ('1 Ioan', 5), 'II Ioan': ('2 Ioan', 1),
 'III Ioan': ('3 Ioan', 1), 'Iuda': ('Iuda', 1), 'Apocalipsa': ('Apoc.', 22),
}
CAP = {a: n for a, n in CARTI.values()}
NT = [a for a, _ in list(CARTI.values())[list(CARTI).index('Matei'):]]
PROROCI = {'Mal.', 'Zah.', 'Am.', 'Miheia', 'Os.', 'Ioil'}  # au zi proprie în afara Triodului/Penticostarului

def capitole(text):
    out = []
    for seg in filter(None, (s.strip() for s in text.split(';'))):
        m = re.match(r'^(.*?)(?: (\d+)(?:–(\d+))?)?$', seg)
        nume, a, b = m[1], m[2], m[3]
        ab, n = CARTI[nume]
        a, b = int(a or 1), int(b or a or 1)
        # numerotarea din aplicație: Ioil are 3 capitole (programul: 4), Maleahi 4 (programul: 3)
        if ab == 'Ioil': b = min(b, 3)
        if ab == 'Mal.' and b == 3: b = 4
        out += [(ab, c) for c in range(a, b + 1)]
    return out

def scrie(lista):
    parti = []
    for ab, c in lista:
        if parti and parti[-1][0] == ab and parti[-1][2] == c - 1: parti[-1][2] = c
        else: parti.append([ab, c, c])
    return '|'.join(f'{a} {x}' if x == y else f'{a} {x}-{y}' for a, x, y in parti)

raw = json.load(open(os.path.join(AICI, 'plan2027.json'), encoding='utf-8'))
z27 = {D(2027, m, d): {'c': capitole(r), 'e': f.replace('*', ''), 'rp': rp} for m, d, r, f, rp in raw}

# ---------- Roata Psaltirii: o catismă pe zi de post, în continuare ----------
def rp(an, paste):
    posturi = [(zi(paste, -48), zi(paste, -1)), (zi(paste, 57 if an != 2027 else 51), D(an, 6, 28)),
               (D(an, 8, 1), D(an, 8, 14)), (D(an, 11, 15), D(an, 12, 24))]
    out, k = {}, 0
    for a, b in posturi:
        d = a
        while d <= b: out[d] = k % 20 + 1; k += 1; d = zi(d, 1)
    return out
RP27 = rp(2027, P27)
for d, v in z27.items():
    assert v['rp'] == RP27.get(d), f'RP diferit la {d}: {v["rp"]} / {RP27.get(d)}'

# ---------- 2028 ----------
zile28 = [zi(D(2028, 1, 1), i) for i in range(366)]
c28 = {d: [] for d in zile28}
MOB = range(-70, 50)  # Vameșul … Rusaliile
# 1) blocul legat de Paști (fără Amos, care are zi proprie)
for off in MOB:
    c28[zi(P28, off)] += [x for x in z27[zi(P27, off)]['c'] if x[0] != 'Am.']
in_mob27 = {zi(P27, o) for o in MOB}
nov15 = (11, 15)
# 2) prorocii cu zi proprie și perioada 15 noiembrie – 31 decembrie: aceeași dată
for d, v in z27.items():
    if (d.month, d.day) >= nov15: c28[d.replace(year=2028)] += v['c']
    else:
        pr = [x for x in v['c'] if x[0] in PROROCI and x[0] != 'Zah.']
        if pr: c28[D(2028, d.month, d.day)] += pr
# Zaharia (8 februarie) cade în 2028 în Triod, unde lectura e deja lungă: se citește în zilele dinaintea lui
zah = [x for v in z27.values() for x in v['c'] if x[0] == 'Zah.']
for i, cap in enumerate(zah): c28[D(2028, 2, 1) + dt.timedelta(i * 5 // len(zah))].append(cap)

def flux(de_la, pana, filtru):
    out, d = [], de_la
    while d <= pana:
        out += [x for x in z27[d]['c'] if x[0] not in PROROCI and filtru(x)]
        d = zi(d, 1)
    return out

def imparte(lista, de_la, pana):
    zile = [d for d in zile28 if de_la <= d <= pana]
    w = [(0.35 if c28[d] else 0.7 if d.weekday() == 6 else 1.0) for d in zile]
    tot, ac, lim = sum(w), 0, []
    for x in w: ac += x; lim.append(ac / tot * len(lista))
    i = 0
    for k, cap in enumerate(lista):
        while k + 0.5 > lim[i]: i += 1
        c28[zile[i]].append(cap)

este_nt = lambda x: x[0] in NT
este_vt = lambda x: x[0] not in NT
par = lambda x: x[0] in ('1 Par.', '2 Par.')
# înainte de Triod: 1 ianuarie – sâmbăta dinaintea Duminicii Vameșului
A27 = (D(2027, 1, 1), zi(P27, -71)); A28 = (D(2028, 1, 1), zi(P28, -71))
imparte(flux(*A27, este_nt), D(2028, 1, 6), A28[1])
imparte(flux(*A27, lambda x: este_vt(x) and not par(x)), *A28)
# după Rusalii, până la Postul Nașterii
B27 = (zi(P27, 50), D(2027, 11, 14)); B28 = (zi(P28, 50), D(2028, 11, 14))
nt = flux(*B27, este_nt)
luca = next(i for i, x in enumerate(nt) if x[0] == 'Luc.')
inaltare = D(2028, 9, 14)
dum = zi(inaltare, (6 - inaltare.weekday()) % 7 or 7)  # Duminica după Înălțarea Sfintei Cruci
imparte(nt[:luca], B28[0], dum)
imparte(nt[luca:], zi(dum, 1), B28[1])
vt = flux(*B27, este_vt)
dupa_regi = max(i for i, x in enumerate(vt) if x[0] == '4 Regi') + 1
vt[dupa_regi:dupa_regi] = [x for x in flux(*A27, par)]
imparte(vt, *B28)

# ---------- verificări: aceleași capitole, fiecare o dată ----------
a = Counter(x for v in z27.values() for x in v['c'])
b = Counter(x for v in c28.values() for x in v)
assert a == b, ('diferențe', a - b, b - a)
assert max(a.values()) == 1, [k for k, n in a.items() if n > 1]
lipsa = [(ab, c) for ab, n in CAP.items() for c in range(1, n + 1) if (ab, c) not in a]
assert not lipsa, lipsa
assert all(c28.values()), [str(d) for d in zile28 if not c28[d]]

# ---------- ecouri / sărbători 2028 ----------
dum28 = json.load(open(os.path.join(AICI, 'duminici2028.json'), encoding='utf-8'))
# nume legate de Paști, care altfel cad în afara blocului mobil sau au dată fixă în interior
FIXE_IN_MOB = ['Întâmpinarea Domnului', 'Sf. Proroc Zaharia', 'Buna Vestire', 'Sf. Mare Mucenic Gheorghe', 'Sf. și Dreptul Iov',
               'Sf. Împărați Constantin', 'Sf. Proroc Elisei', 'Sf. Proroc Amos', 'Nașterea Sf. Ioan', 'Sf. Apostoli Petru']
def fara_ev(e): return re.split(r'\s*Ev\. ', e)[0].strip(' ;')
e28 = {d: [] for d in zile28}
for off in range(-70, 57):
    d27 = zi(P27, off); e = z27[d27]['e']
    if off == 51: e = ''  # începutul Postului Apostolilor din 2027 (mai devreme decât de obicei)
    fix = next((f for f in FIXE_IN_MOB if f in e), None)
    if fix: continue
    if e: e28[zi(P28, off)].append(fara_ev(e))
e28[zi(P28, 57)].append('Începutul Postului Sf. Apostoli')
e28[zi(P28, 63)].append('Duminica Sfinților Români')
for d27, v in z27.items():
    e = v['e']
    if not e: continue
    off = (d27 - P27).days
    fix = next((f for f in FIXE_IN_MOB if f in e), None)
    if -70 <= off <= 56 and not fix: continue
    if 'Duminica Sfinților Români' in e: continue
    e = fara_ev(e)
    e = re.sub(r'Duminica (dinaintea|după) [^;]*?(Cruci|Domnului)(?=;|$| )', '', e).strip(' ;')
    if e.startswith('Începutul Postului Sf'): continue
    if e: e28[D(2028, d27.month, d27.day)].append(e)
sus = zi(inaltare, -((inaltare.weekday() + 1) % 7 or 7))
e28[sus].append('Duminica dinaintea Înălțării Sf. Cruci')
e28[dum].append('Duminica după Înălțarea Sf. Cruci')
e28[D(2028, 12, 24)].append('Duminica dinaintea Nașterii Domnului')
for d in zile28:
    if d.weekday() == 6:
        e28[d].append(dum28[md(d)][1])

RP28 = rp(2028, P28)
def plan(an, randuri):
    return {'id': f'biserica-{an}', 'an': an, 'nume': f'În ritmul Bisericii {an} — Pr. Costin Butnar', 'zile': randuri}
planuri = [
    plan(2027, [[scrie(z27[d]['c']), z27[d]['e'], z27[d]['rp'] or 0] for d in sorted(z27)]),
    plan(2028, [[scrie(c28[d]), ' · '.join(e28[d]), RP28.get(d, 0)] for d in zile28]),
]
cap = ('// GENERAT de tools/plan/genereaza.py — nu se editează direct.\n'
       '// Plan de citire: Pr. Costin Butnar / Suflet Transilvan (programul 2027); 2028 = potrivire după Paștile din 16 aprilie.\n'
       '// zile[i] = [lecturi „Carte a-b|Carte c”, sărbătoare / ecou, ziua din Roata Psaltirii (0 = fără)], i = ziua din an.\n')
open(os.path.join(AICI, '..', '..', 'plan-citire.js'), 'w', encoding='utf-8').write(
    cap + 'window.PLANURI_CITIRE = [\n' + ',\n'.join(
        '{id:%s,an:%d,nume:%s,zile:[\n%s\n]}' % (json.dumps(p['id']), p['an'], json.dumps(p['nume'], ensure_ascii=False),
            ',\n'.join(json.dumps(r, ensure_ascii=False, separators=(',', ':')) for r in p['zile'])) for p in planuri) + '\n];\n')
for an, c in (('2027', {d: v['c'] for d, v in z27.items()}), ('2028', c28)):
    n = [len(v) for v in c.values()]
    print(an, 'zile', len(n), 'capitole', sum(n), 'min', min(n), 'max', max(n), 'medie', round(sum(n) / len(n), 2))

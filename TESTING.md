# TESTING — DIiH Hub

Pașii de test pe versiune (ce faci → ce trebuie să se întâmple). Rezultatele raportate se notează în CHANGELOG.md.

## v26.0 — Plan de citire și calendarul zilnic
1. Scriptură → Plan de Citire: alege „În ritmul Bisericii 2027”; apare ziua de azi; bifează și vezi procentul.
2. Astăzi → Sfinții zilei: Apostol, Evanghelie, glas, lectura din plan; „Am citit” o marchează.
3. APK 1.1.0: instalează peste cea veche, adaugă widgetul „Calendarul zilei”, atinge „✓ Am citit”.
4. Profil fără drept la Scriptură: nu apare lectura din plan.

## v25.5 — Ziua nouă
1. Lasă aplicația deschisă seara, fără să o închizi. Dimineața revino în ea: data, catisma, pomelnicul zilei și sfinții sunt ale zilei curente.

## v25.4 — Aspect
1. Treci prin toate modulele: antetul are data pe un rând; tabul deschis e evidențiat în bara de jos.
2. Mai multe → apasă pe Inventar, Setări, Info → pagina coboară la conținut și dala rămâne marcată.
3. Notificări (clopoțel) și Remindere → fundal opac.
4. ☀️ Ecran pornit → pornește-l → inel colorat pe buton; deschide o fereastră (ex. o persoană) → butonul nu mai e deasupra.
5. Școală → ◀ ▶ schimbă luna; butonul de sincronizare din antet aduce activitățile.
6. Pe calculator: meniul lateral și coloanele arată ca înainte.

## v25.3 — Viteză
1. Deschide aplicația de două ori → a doua oară apare imediat. Pornește modul avion și deschide-o → apare, cu ultimele date.
2. Pomelnic → derulează până jos → apar toate persoanele. Caută un nume → lista se filtrează; ✕ golește căutarea.
3. Alt telefon adaugă un produs → apare la tine în cel mult 20 de secunde (1 minut dacă nu ai atins ecranul).
4. Notițe → scrie ceva → Email → se deschide aplicația de e-mail cu textul.
5. După deploy `_API.gs` 25.3: Setări → versiuni arată backend v25.3; Nota Zilei și căutarea în Note Biblia merg ca înainte.
6. Profil fără admin: aceleași module vizibile ca înainte.

## v25.0 — Aplicația Android (APK)
Pe Samsung. Instalează APK-ul de la …/DIiH/apk/DIiH-1.0.0.apk.
1. Prima pornire: permite notificările; la baterie alege „Fără restricții”. Conectează-te cu Google (sau cu codul de asociere din Admin → Profile) → apar datele ca în PWA.
2. Setări → Info/versiuni: „Aplicația Android (APK): v1.0.0”. Setări → Notificări → „Pe acest telefon”: Test pe fiecare categorie → apare notificarea. Pune „Remindere programate” pe Persistentă + Aprinde ecranul.
3. Creează un reminder pentru peste 3 minute, închide aplicația (glisează din recente), blochează ecranul → notificarea apare la oră, ecranul se aprinde și se stinge singur; „Amână 10 min” o readuce.
4. Ecran principal → ține apăsat → Widgeturi → DIiH: pune Cumpărături, Scriptură, Gândul zilei. Redimensionează. ◀ ▶ la Gândul zilei schimbă imediat; „+ Adaugă” la Cumpărături → produsul apare în PWA după sincronizare; bifa pe un produs îl scoate.
5. Andreea adaugă un produs → în ~15 minute apare notificarea pe telefonul tău, cu aplicația închisă.
6. Pomelnic → tipărire → se deschide Tipărire Android (Salvează PDF). Școală → Raport → CSV → „Salvat în Descărcări”.
7. Profil fără admin: widgeturile modulelor fără acces spun „Profilul tău nu are acces”.

## v24.66 — Filtrele listei Psaltire
1. Psaltire → lista grupului → filtrul „Grupul celor 20 Catisme” → apar persoanele din subgrupuri.
2. Filtrul „Copii bolnavi / alte nevoi” → apar cei 88 de copii; „Părinți Duhovnici” → părinții.
3. ✏️ pe o persoană din grup → secțiunea e „Grup Psaltire”, nu goală; salvezi fără schimbări → persoana rămâne în același filtru.

## v24.64 — Confirmare săptămâni speciale

1. Școală → 🔎 Verificare → deschide lista → „✓ Are loc” pe un rând → rândul dispare, „de confirmat” scade cu 1, apare „✓ 1 activitate confirmată · reafișează”.
2. „✓ Toate au loc” → toate dispar. Sincronizează: rămân confirmate; pe alt telefon la fel.
3. „reafișează” → confirmă → rândurile revin.
4. Pe un profil fără drept la Setări, butoanele nu apar.

## v24.63 — Salvează Activitate trimite mereu în sheet

Doar frontend. „⚡ Curăță Cache & Reîncarcă” până apare v24.63 (backend rămâne 24.62).
1. Școală: selectează 7, 8, 9, 10, 14, 15 decembrie → 🔁 Din șablon „Catering” → Achitat → Salvează Activitate → apare „Activitate salvată!”, zilele arată Catering. După 1 minut și o sincronizare, activitățile sunt încă acolo, iar în `Scoala_Activitati` sunt 6 rânduri noi.
2. Dacă apare „⚠️ Activitatea nu s-a putut salva” sau „nu au ajuns încă în sheet”, notează textul din paranteză (e motivul) și caută în `LOG_Sistem` rândurile `SCHOOL_SAVE_*` / `LOCAL_STORAGE_FULL`.
3. Pașii din v24.62 de mai jos (intercalare, mod avion) rămân valabili.

## v24.62 — Activități din șablon + „se poate intercala”

Deploy `_API.gs` (New version), apoi „Curăță Cache & Reîncarcă” până apare v24.62.
1. Școală: selectează 5–10 zile → adaugă o activitate obișnuită (ex. Engleză 12:00–14:00) → Salvează. Imediat, pe aceleași zile, alege 🔁 Din șablon „Semi” → Salvează. Așteaptă 1 minut și apasă sincronizarea → toate activitățile rămân. În sheet, `Scoala_Activitati` are toate rândurile.
2. 🔁 Șabloane → ✏️ pe „Semi” → bifează „🔀 Se poate intercala” → Salvează → cardul arată „🔀 Se poate intercala”. La fel pentru „Catering”.
3. Adaugă „Semi” peste o activitate existentă la aceeași oră → rămâne la ora aleasă (fără mesajul „Ora era ocupată”); 🔎 Verificare nu o mai arată ca suprapusă.
4. Două activități fără bifă la aceeași oră → tot apar la 🔎 Verificare și se pot muta cu „⏰ Mută automat”.
5. Mod avion: adaugă o activitate → rămâne afișată; repornește semnalul → după ~1 minut ajunge în sheet.
6. Profil fără drepturi de admin, cu drept pe Școală: pașii 1 și 3.

## v24.61 — Bifele nu mai sar înapoi

Doar frontend; „Curăță Cache & Reîncarcă” până apare v24.61.
1. Scriptură → Canonic: deschide o carte → „✓ Bifează tot” (sau bifează poziția în model). Așteaptă 30 de secunde fără să atingi nimic → bifa rămâne. Repetă de 3–4 ori, la intervale diferite.
2. Bifează rapid 3 capitole unul după altul → după 30 s toate trei rămân bifate; pe alt telefon, după sincronizare, apar aceleași.
3. Astăzi → „✓ Am citit” → capitolul următor avansează și nu revine.
4. Școală → atinge „Achitat” pe o activitate → rămâne Achitat după 30 s; la fel la ștergerea unei activități (nu reapare).
5. Pomelnic → „Atenție” pe o persoană și Psaltire → editează o persoană din grup → nu revin după 30 s.
6. Psaltire → persoane pe zi = „Toți” → după 1 minut selecția e tot „Toți”.
7. Profil fără drepturi de admin: bifă la Scriptură → rămâne (fiecare profil are progresul lui).

## v24.60 — Autoscroll ține ecranul aprins

Doar frontend; „Curăță Cache & Reîncarcă” până apare v24.60. Pune înainte stingerea ecranului la 30 s (Android: Setări → Ecran → Timp expirare; iPhone: Ecran și luminozitate → Blocare automată).
1. Android, ☀️ „Ecran pornit” oprit: pornește Autoscroll pe un text lung → după 1–2 min ecranul e tot aprins.
2. ⏹ Oprește → după ~30 s ecranul se stinge normal.
3. Pornește Autoscroll, ieși în altă aplicație, revino → derularea continuă și ecranul nu se stinge.
4. ☀️ cu 5′ pornit, apoi Autoscroll pornit și oprit → numărătoarea ☀️ continuă neatinsă.
5. Același test pe iPhone 13 Pro Max (și XR) și pe un profil fără drepturi de admin.

## v24.59 — Șabloane plăți recurente

Deploy `_API.gs` (New version), apoi „Curăță Cache & Reîncarcă” până apare v24.59.

1. Școală → 🔁 Șabloane: la „Sugestii” apar combinațiile din calendar. „Creează profil” pe copil + școală → apare la Profile copil.
2. „Creează șablon” pe „Semi” → formularul e completat; Salvează → cardul arată prețul curent și „📜 Istoric” cu prețurile găsite.
3. „💲 Preț nou” cu o dată din viitor → cardul arată „⏭️ … de la …”; în Sheet apare rândul în `Scoala_Tarife`.
4. Activități → selectează o zi înainte și una după data nouă → „🔁 Din șablon” = Semi → Salvează. Ziua veche are prețul vechi, cea nouă prețul nou; Sumarul și Raportul pe lunile trecute nu se schimbă.
5. Editează o activitate veche: tariful rămâne cel salvat.
6. 🗄️ Arhivează un șablon → dispare din listă și din „Din șablon”; „Arhivate” → Reactivează.
7. Profil fără drept de editare la Școală: subtabul se vede, dar salvările sunt refuzate de server.

## v24.57 — Raport note legate

Doar frontend; „Curăță Cache & Reîncarcă” până apare v24.57.

1. Mai multe → Note Biblia: deasupra listei apare „Legate de capitole: X din N note”.
2. Dacă apar „Cărți din Sheet care nu se potrivesc”, notează numele și numărul și trimite-le; se adaugă potrivirea.

## v24.56 — Număr de note Anania

Doar frontend; „Curăță Cache & Reîncarcă” până apare v24.56. Necesită notele deja sincronizate (Note Biblia afișează lista).

1. Astăzi, widgetul „Continuitate Sf. Scriptură” cu capitolul următor din Facerea/Psalmi: sub titlu apare „📝 N note Anania”.
2. Același număr în Scriptură, sub „Următorul capitol de citit”, și la referințele din dreapta bifei.
3. Atinge numărul: se deschide Note Biblia, căutarea fiind „Facerea 1” (sau capitolul respectiv); lista arată exact atâtea note.
4. La o carte fără note în registru (ex. Matei) nu apare niciun număr.

## v24.55 — Iov, deuterocanonice, Noul Testament

Doar frontend; „Curăță Cache & Reîncarcă” până apare v24.55.

1. Modelul cu concordanțe: după Facerea 50 urmează Iov 1 (42 de capitole), apoi Ieșirea 1.
2. La 4 Regi 25 apar Baruh 1–5, Plângerile și Epistola lui Ieremia; la Daniel 3, Cântarea celor trei tineri.
3. La finalul modelului: Matei 1 cu Luca 1 și 3:23-38; Matei 14 cu Marc 6 și Ioan 6; Matei 28 cu Marc 16, Luca 24, Ioan 20–21.
4. Bifează Marc 6 din Matei 14: la Marc, capitolul apare citit și în lista generală.
5. Fapte 18 are 1 Tes. și 2 Tes.; Fapte 28 are Efes., Col., Filim. etc.; Apoc. 1 are 1–3 Ioan.

## v24.54 — Concordanțe de la Facere

Doar frontend; „Curăță Cache & Reîncarcă” până apare v24.54.

1. Scriptură → Model de citire → „Cronologic-paralel cu concordanțe (de la Facere la Macabei)”: lista începe cu Facerea 1, înaintea lui 3 Regi 1.
2. Facerea 1 are referințe (Ioan 1:1-18, Evr. 11:3), fiecare cu bifă, sursă și 📖 Anania.
3. Bifează Facerea 1 → capitolul apare citit în evidența generală; referințele ei rămân de bifat separat.
4. La Ieșirea 32: referința Ps. 105 bifată din card nu mută pagina.
5. 2 Regi 12: referința Ps. 50 duce la psalmul 50 în Anania.

## v24.53 — Concordanțe în widget, fără salt de pagină

Înainte: doar frontend; „Curăță Cache & Reîncarcă” până apare v24.53.

1. Planul Pr. Nicolae Dima, următorul capitol 2 Par. 20: în Scriptură, sub „Următorul capitol de citit”, apare „Concordanțe de văzut (2 Par. 20)” cu „Legat de 3 Regi 22” și link 📖 Anania. Titlul se vede întreg.
2. Același text apare în widgetul „Continuitate Sf. Scriptură” din Astăzi; atingerea linkului nu te duce în Scriptură.
3. La un capitol cu referințe (ex. 3 Regi 5 în planul cronologic): referințele au bife; bifează una din widget, fără să se miște pagina.
4. Din Astăzi: apasă „Am citit” de mai multe ori: pagina rămâne exact unde ești.
5. În Scriptură, în lista modelului derulată în jos: bifează o poziție; lista nu sare la început.
6. Butonul ↗ de lângă „Am citit” deschide capitolul în biblia.dervent.ro.

## v24.52 — Concordanțe în planul Dima, tranșa a doua

Înainte: doar frontend; pe telefon „Curăță Cache & Reîncarcă” până apare v24.52 (backend-ul 24.51 trebuie să fie deja deployat).

1. Canonic: bifează tot Isaia 36. Plan model „Cronologic-paralel”, poziția 4 Regi 18: referința „Isa. 36” e bifată, cu „citit deja”.
2. Canonic: bifează toată cartea a doua Paralipomena. La 4 Regi 11 referința „2 Par. 22:10-23:21” și celelalte din 2 Par. apar bifate.
3. Alege planul Pr. Nicolae Dima: la „Cartea a doua Paralipomena” vezi „N/36 cap.” cât e citit și „Concordanțe (N)”; deschide-l: legături ✓/○ cu 📖 Anania.
4. Debifează o referință deja citită: apare confirmare; la „Anulează” rămâne bifată.
5. Citește în planul cronologic 4 Regi 18 cu toate referințele, apoi mergi în planul Dima la Isaia: capitolele deja citite apar citite.
6. Pe un profil fără drepturi de admin: aceleași rezultate.

## v24.51 — Model cronologic-paralel cu concordanțe

Înainte: copiază `_API.gs_cod_din_skript.google.com.txt` în Apps Script (fișierul `_API.gs`), Deploy → Manage deployments → editează deployment-ul existent → New version. Apoi pe telefon: „Curăță Cache & Reîncarcă” până apare v24.51.

1. Scriptură → Plan de Citire (Model): în listă apare „Cronologic-paralel cu concordanțe (de la Solomon la Neemia)”; alege-l. Vezi „0 / 92”.
2. La „3 Regi 1” bifează capitolul principal: poziția rămâne neîncheiată, scrie „1 din 2 bifate”. Bifează referința „1 Par. 28-29”: poziția devine verde, contorul urcă la „1 / 92”.
3. În Canonic (Anania): 3 Regi 1 și 1 Paralipomena 28–29 apar citite.
4. Apasă „📖 Anania ↗” la o referință pe versete (de ex. 2 Par. 32:1-19 la 4 Regi 18): se deschide biblia.dervent.ro la versetul respectiv.
5. La 4 Regi 18 bifează „Isaia 36”: capitolul Isaia 36 apare citit în Canonic. Mai jos, la 4 Regi 19, „Isaia 37” apare cu sursa azbyka.ru.
6. Bifează referința „Isaia 36” și vezi la 4 Regi 18 „Apare și la: …” unde e cazul; o referință pe capitol deja citit arată „citit deja”.
7. Închide și redeschide aplicația, apoi intră de pe alt dispozitiv: bifele referințelor sunt aceleași (în Sheet, tabul ProgresScriptura, coloana „Concordante” conține ID-uri ca `3Rg1.a`).
8. Schimbă modelul pe „Ordinea canonică Anania”: lista veche și bifele ei merg ca înainte.
9. Versetul zilei / Biblia: butonul spre Anania deschide cartea și capitolul corect (de ex. Isaia, Psalmi).
10. Repetă pe un profil fără drepturi de admin: aceleași bife; „Lectură nouă” golește și referințele.

## v24.50 — Autoscroll fluid

Înainte: doar frontend. Pe telefon: „Curăță Cache & Reîncarcă” până apare v24.50.

1. Pornește Autoscroll pe un text lung (Rugăciuni): textul urcă lin, fără tremur sau sărituri, la treapta implicită și la cele mai mici.
2. „+” de câteva ori: viteza crește treptat, fără salt mare între trepte; la treapta 12 e rapid, dar tot fluid.
3. Derulează cu degetul în timp ce merge, apoi dă drumul: continuă de unde ai rămas, fără să sară înapoi.
4. Verifică pe iPhone și pe Samsung.

## v24.49 — Autoscroll plutitor

Înainte: doar frontend. Pe telefon: „Curăță Cache & Reîncarcă” până apare v24.49.

1. În stânga-jos apare un buton mic, semitransparent, cu săgeți în jos; rămâne pe loc când derulezi.
2. Apasă-l pe Acasă sau Notițe: pagina începe să deruleze foarte lent; butonul devine mai vizibil.
3. Apasă-l din nou: apare controlul − / treaptă / + / ⏹. „+” accelerează, „−” încetinește, ⏹ oprește.
4. Mai multe → Rugăciuni (text lung), Biblia și Psaltire: derulează textul din ecranul respectiv.
5. Atinge ecranul cât derulează: se oprește cât ții degetul, apoi continuă. La capăt se oprește cu mesaj.
6. 🔔 Notificări → debifează „Autoscroll”: butonul dispare peste tot (și rămâne ascuns după reîncărcare); bifează-l: reapare.
7. Repetă pe profilul Andreea/Luca: același comportament, iar butonul ☀️ Ecran pornit (dreapta-jos) merge ca înainte.

## v24.48 — Texte în tabul Rugăciuni

Înainte: doar frontend. Pe telefon: „Curăță Cache & Reîncarcă” până apare v24.48.

1. Mai multe → Rugăciuni: apar 6 subtaburi, cu scroll lateral.
2. Fiecare subtab arată textul: titluri îngroșate, indicații în cursive, culori distincte; textul se citește ușor, fără simboluri ciudate.
3. Spovedanie are două rugăciuni: „Înainte de spovedanie” și „După spovedanie”.
4. Împărtășanie e lungă: derulează până la final, verifică canonul și cele 12 rugăciuni.
5. Aplicația deschisă fără internet (după o primă încărcare) arată tot textele.

## v24.46–24.47 — Fără Calendar Bife; tab Rugăciuni

Înainte: doar frontend. Pe telefon: „Curăță Cache & Reîncarcă” până apare v24.47.

1. Psaltire → fereastra „Rânduială Zilnică”: doar subtaburile „Catisma & Pomelnic” și „Rugăciune Neam”.
2. Mai multe → Rugăciune: apare butonul „Rugăciuni”; se deschide tabul cu 5 subtaburi.
3. Bara de subtaburi se derulează lateral; apeși unul → se evidențiază, iar mesajul „se adaugă în curând” își schimbă titlul.
4. Închide și redeschide aplicația → tabul se deschide la ultimul subtab ales.

## v24.45 — Psaltire fără simboluri ciudate, note Biblia mai rapide

Înainte: doar frontend. Pe telefon: Setări → „Curăță Cache & Reîncarcă” până apare v24.45.

1. Pomelnic → Psaltire grup → ➕ persoană, alege o secțiune (ex. bolnavi) → apare în secțiunea aleasă, cu numele curat.
2. Deschide foaia Psaltire_Grup: numele nou nu conține „§iune=”, iar coloana Secțiune are valoarea aleasă.
3. Persoanele adăugate înainte cu „§iune=” se văd acum curate în aplicație.
4. Mai multe → Note Biblia: se încarcă repede, apar 40 de note, „Arată încă 40” adaugă altele; căutarea găsește și note de după primele 40.
5. Profil fără admin: aceleași verificări, dacă are drept pe Psaltire.

## v24.44 — Bolnavii în pomelnicul zilei

Înainte: doar frontend. Pe telefon: Setări → „Curăță Cache & Reîncarcă” până apare v24.44.

1. Pomelnic → Pomelnicul Zilei: între vii și adormiți apare „🏥 Pentru cei bolnavi” cu toți cei vii bifați „Bolnav”.
2. Debifează „Arată-i în pomelnicul zilei” → secțiunea dispare (și din widgetul din Astăzi). Bifează la loc → revine.
3. Pomelnic → Comasat: „Pomelnic personal · bolnavi” apare înaintea bolnavilor din psaltire; debifează „Arată-i în pomelnicul comasat” → dispare doar de acolo.
4. Redeschide pe alt dispozitiv cu același profil → bifele rămân cum le-ai lăsat.
5. Profil fără admin (Andreea): vede doar bolnavii din pomelnicul ei; bifele merg și se păstrează pe telefonul ei.

## v24.43 — Pomelnicul comasat

Înainte: doar frontend. Pe telefon: Setări → „Curăță Cache & Reîncarcă” până apare v24.43.

1. Admin: Pomelnic → „Comasat” (primul subtab) → apar întâi vii (cu eticheta categoriei), apoi părinți duhovnici, grup, bolnavi, apoi adormiți.
2. Compară vii și adormiții cu tabul „Pomelnicul Zilei” și grupul/bolnavii cu Citirea Psaltirii: aceleași nume.
3. Categoria „inclusă mereu” (ex. familia) apare prima, separată de rest printr-o linie punctată.
4. Nume lungi: se văd întregi, fără „...”, și nu apare vârsta.
5. Scrie un text lung în „După cei vii” → apare pe loc în listă; ieși din casetă → „Text salvat”. Golește-l → dispare, fără spațiu rămas.
6. Redeschide aplicația pe alt dispozitiv → textele apar (după sincronizare).
7. Setări → widgeturi: bifează „Pomelnicul comasat” → widgetul din Astăzi arată numărul de vii / psaltire / adormiți și deschide pagina.
8. Profil fără admin: vede doar vii și adormiți (fără psaltire), fără casetele de text.

## v24.42 — Adservio dintr-un buton

Înainte: copiază `_API.gs` și `Adservio.gs` în Apps Script, Deploy → Manage deployments → editează → New version. În aplicație: Setări → „Curăță Cache & Reîncarcă” până apare v24.42.

1. Admin, telefon: Școală → Adservio → „Actualizează din Adservio” → apar pașii, apoi caseta pentru cod (sau direct „Gata”, dacă Adservio nu cere cod).
2. Scrii un cod greșit → mesaj „Codul nu e bun…”, caseta rămâne.
3. „Nu a venit codul? Cere alt cod” → mesaj „Am cerut un cod nou”, vine un e-mail/SMS nou.
4. Scrii codul bun, „Ține minte” bifat → „Gata. De acum butonul merge fără cod.”, notele și absențele se actualizează, temele noi apar în Teme.
5. Apeși din nou butonul → merge fără cod.
6. A doua zi după 07:00: „Ultima sincronizare” arată ora de dimineață (actualizare automată).
7. Profil fără admin, cu editare pe Școală: butonul merge după pasul 4; înainte de pasul 4 afișează „Îl poate introduce doar administratorul”.
8. Profil doar cu vizualizare pe Școală: butonul e blocat (mesajul obișnuit de drepturi).
9. Marcajul vechi (rezervă, doar admin): încă trimite datele.
10. Dacă apare „nu sunt robot”: aplicația arată mesajul roșu și trimite la marcaj.

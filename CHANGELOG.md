# CHANGELOG — DIiH Hub

## v26.5 — 2027-01-02 — Comutator „calendare oprite”

Backend (`_Cod.gs…txt`, `_Psaltire.gs…txt`, `_Familie.gs…txt`; `_API.gs…txt` doar versiunea). **Necesită deploy în Apps Script** (cele 3 fișiere). Frontend: doar versiunea.
- Un singur comutator (proprietatea de script `CALENDARE_OPRITE`), pus din editor cu `calendareOpreste()` și scos cu `calendarePorneste()` (`calendareStare()` arată starea).
- Cât e oprit: nu mai rulează sincronizarea nocturnă Pomelnic → calendar (03:00), Psaltire → calendar (04:00), sărbătorile legale și evenimentele/reminderele/notițele către calendar. Notificările din aplicație și APK merg neschimbat.
- Nu se șterge nimic: evenimentele din calendare rămân, triggerele rămân, sheet-ul nu se atinge. La „Pornește”, sincronizările reiau de la următoarea rulare.
## v26.4 — 2027-01-02 — Sărbătorile legale nu mai trimit e-mailuri

Backend (`_Familie.gs…txt`, funcțiile `famCreateEvent` și `famSyncSarbatori`; `_API.gs…txt` doar versiunea). **Necesită deploy în Apps Script** (`_Familie.gs`; `_API.gs` opțional, schimbă doar numărul versiunii). Frontend: doar numărul versiunii.
- **Sărbătorile legale** se adaugă în calendarul familiei fără invitație prin e-mail (apar tot în calendarul fiecăruia). Înainte, fiecare sărbătoare trimitea un e-mail către Andreea și Luca (la instalare și la fiecare început de an).
- Evenimentele și reminderele trimise între membri își păstrează invitațiile.
- Evenimentele deja create nu se ating (nu se șterg, nu se recreează).

## v26.3 — 2027-01-01 — Corecturi: ≈ pentru date estimate, pagini care se deschid sus, sfinții zilei

Doar frontend (`index.html`, `familie.js`, `apk.js`, `stil.css`, `sw.js`). Fără deploy în Apps Script și fără APK nou.
- **Date estimate (≈):** simbolul „≈” mic, în loc de „est.”. În „Aniversări astăzi”, cele cu dată estimată stau într-un grup închis („≈ N cu dată estimată”), ca să nu aglomereze ziua (de ex. 1 ianuarie); în „Următoarele” nu mai apar (au notificare prin rotație).
- **Pagini:** când intri într-un modul, pagina se deschide sus, nu la poziția modulului anterior.
- **Sfinții zilei:** dacă încărcarea eșuează, se vede motivul și un buton „Reîncearcă”, iar aplicația mai încearcă singură de cel mult 3 ori.

## v26.2 — 2027-01-01 — Pomenire de rotație pentru date estimate, widgeturi mai mari și APK 1.2.0

Frontend (`index.html`, `apk.js`, `stil.css`, `sw.js`) și APK nou 1.2.0. **Fără deploy în Apps Script** (nu s-a schimbat niciun `.gs`, nimic în sheet).
- **Pomenire de rotație:** persoanele cu bifa „aproximativă” la o dată sau fără nicio dată intră într-o rotație de 10 pe zi: 5 vii și 5 adormiți, după „Starea sufletească”. Ordinea e fixă, ziua vine din calendar, deci e la fel pe toate telefoanele. Lista zilei apare în Pomelnic → Pomelnicul zilei.
- **Notificare:** o singură notificare pe prag, cu cele 10 nume. Ora se alege în Setări → Notificări („Pomenire de rotație”, implicit 08:30) și se poate opri din „Ce notificări primești”.
- **Data estimată nu mai dă notificare pe ziua ei** (nici „La mulți ani”, nici pomenire pe persoană); persoana e în rotație. Data sigură își păstrează notificarea.
- **„est.” mic** deasupra persoanei în „Aniversări astăzi”, „Următoarele” și lângă data din listele Pomelnic.
- **Widget „Calendarul zilei”:** scos butoanele „Am citit” și „Scriptura”; rândul lecturii deschide Scriptura.
- **APK 1.2.0:** text mai mare în toate widgeturile (implicit 130%, reglabil 100–200% în Setări → Notificări → „Pe acest telefon”); widgeturile noi se adaugă mai mari; previzualizare în selectorul de widgeturi (Android 12+); canal de notificare „Pomenire de rotație”.

## v26.1 — 2026-12-31 — Widgetul „Calendarul zilei”: glasul și zilele până la post

Doar frontend (`familie.js`, `apk.js`, `index.html`, `sw.js`). Fără deploy în Apps Script și fără APK nou.
- În widget, primele rânduri sunt acum glasul, postul de azi, următoarea zi de post și următorul post mare (ca în aplicație).

## v26.0 — 2026-12-31 — Plan de citire 2027–2028, calendarul zilnic și widget nou

Frontend (`index.html`, `familie.js`, `apk.js`, `plan-citire.js` nou, `sw.js`), backend (`_Familie.gs`, `_API.gs` doar versiunea) și APK 1.1.0. **Necesită deploy** în Apps Script pentru `_Familie.gs` și `_API.gs` (fără el merge tot; se schimbă doar cum citește serverul referința Apostolului și Evangheliei).
- **Citire Sf. Scriptură → Plan de Citire:** două planuri noi, „În ritmul Bisericii 2027” și „2028” (Pr. Costin Butnar / Suflet Transilvan), zi cu zi, cu sărbătoarea, Evanghelia duminicii și ziua din Roata Psaltirii. 2028 are aceleași capitole, potrivite după Paștile din 16 aprilie.
- **Calendarul zilnic (Sfinții zilei):** Apostolul și Evanghelia apar și în modul scurt, cu referința (nu începutul textului); glasul săptămânii; lectura zilei din plan, cu „Am citit”.
- **Aplicația Android 1.1.0:** widget nou „Calendarul zilei” (sfinți, post, glas, Apostol, Evanghelie, lectura din plan).

## v25.5 — 2026-12-26 — Ziua nouă apare singură

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- **Reparat:** dacă aplicația rămânea deschisă peste noapte, data din antet și catisma rămâneau pe ziua de ieri până la repornire, iar de la v25.3 și pomelnicul zilei sau versetul puteau rămâne în urmă. Acum, la revenirea în aplicație, trec toate la ziua curentă, împreună cu școala și sfinții zilei.
- Salutul din Astăzi se potrivește cu ora la fiecare revenire în aplicație.

## v25.4 — 2026-12-26 — Aspect unitar

Doar frontend (`index.html`, `familie.js`, `rugaciuni.js`, `stil.css`, `sw.js`). Nu necesită deploy în Apps Script.
- **Butoane pe trei roluri**, la fel în toată aplicația: verde = acțiunea principală (salvează, adaugă), neutru = acțiuni secundare, roșu = ștergere sau deconectare. Albastru deschis = ce e selectat acum.
- **Antet mai scund:** data pe un singur rând, clopoțel desenat, iar punctul „online” stă pe butonul de sincronizare.
- **Bara de jos:** modulul deschis are iconița evidențiată.
- **„Mai multe”:** dale mai mari, dala deschisă e marcată, iar apăsarea duce direct la conținut, fără derulare.
- **Școală:** lună cu săgeți ◀ ▶ și sumar aerisit. Scos butonul „Importă din Sheet”: făcea exact ce face butonul de sincronizare din antet.
- Titlurile nu mai sunt cu MAJUSCULE; selectoarele de dată și listele au varianta închisă; textele nu mai intră sub butoane.
- Butonul „Ecran pornit” e mai mic și nu mai acoperă ferestrele deschise; când e pornit păstrează inelul colorat.
- **Reparat:** Centrul de notificări și Reminderele aveau fundal transparent și se vedea ecranul din spate.
- **Curățenie:** șters `swinima.js` (service worker vechi, nefolosit) și două funcții nefolosite.

## v25.3 — 2026-12-26 — Aplicația pornește și răspunde mult mai repede

Frontend (`index.html`, `stil.css` nou, `fonts/` nou, `sw.js`) și backend (`_API.gs`). **Deploy recomandat, nu obligatoriu** (`_API.gs`, 25.3): fără el totul merge, dar notele Anania (~8 MB) se descarcă în continuare la sincronizarea completă.
- **Pornire:** aplicația se deschide din copia de pe telefon, și cu semnal slab sau fără internet. Verificarea versiunii se face în spate; dacă tocmai ai deschis-o și există una nouă, o aduce singură.
- **Stilurile** nu se mai calculează în telefon la fiecare pornire: vin gata făcute, din `stil.css`. Fontul e în aplicație, nu se mai cere de la Google.
- **Pomelnic:** lista mare se încarcă pe măsură ce derulezi, iar căutarea nu mai blochează tastatura.
- **Sincronizare:** ecranul nu se mai redesenează la fiecare 20 de secunde dacă nu s-a schimbat nimic. La revenirea în aplicație datele se împrospătează imediat. Telefonul lăsat pe masă întreabă serverul o dată pe minut.
- Notele Anania și Biblia 360 se descarcă o dată la 12 ore sau cu butonul de sincronizare (după deploy). Fără deploy, sincronizarea completă se face la ~9 minute în loc de 3.
- `LOG_Sistem`: sincronizările reușite se notează cel mult o dată la 30 de minute; erorile, mereu.
- **Reparate:** butonul ✕ din căutarea Pomelnicului și butonul „Email” de la Notițe nu făceau nimic.

## v25.2 — 2026-12-22 — APK 1.0.2: antetul nu mai intră sub bara telefonului

Doar aplicația Android (`android/`, APK nou `apk/DIiH-1.0.2.apk`) și versiunea paginii (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Pe Android 15 aplicația se desena sub bara de sus a telefonului (ora, iconițele) și antetul se suprapunea cu ea. Acum pagina începe sub bară, ca înainte.
- Se instalează peste 1.0.1 (aceeași cheie), datele rămân.

## v25.1 — 2026-12-21 — APK 1.0.1: mai puține permisiuni (Play Protect)

Doar aplicația Android (`android/`, APK nou `apk/DIiH-1.0.1.apk`) și versiunea paginii (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Scoase permisiunile pe care Play Protect le consideră riscante: **instalarea de aplicații** (actualizarea APK se descarcă acum din browser și se instalează din notificarea de descărcare), **alarmele rezervate ceasurilor/calendarelor** și **cererea directă de scoatere din optimizarea bateriei**.
- Alarmele la minut rămân: pe Android 12+ se permit o dată din Setări → Notificări → „Pe acest telefon” → „Alarme exacte” → Permite (fără ele, notificările pot întârzia câteva minute).
- Butonul „Baterie → Setează” deschide lista Android „Optimizare baterie”: alegi DIiH → „Fără restricții”.
- Se instalează peste 1.0.0 (aceeași cheie), datele și setările rămân.

## v25.0 — 2026-12-19 — Aplicația Android (APK)

Doar frontend (`index.html`, `familie.js`, `apk.js` nou, `sw.js`) și aplicația Android nouă (`android/`). Nu necesită deploy în Apps Script.
- **Aplicație Android** (APK v1.0.0: https://bogdanpaulmurar-hash.github.io/DIiH/apk/DIiH-1.0.0.apk): afișează aplicația live, deci orice versiune nouă a paginii ajunge și în APK fără reinstalare. Pe iPhone și în browser nu se schimbă nimic.
- **Notificări cu aplicația închisă:** pragurile din Setări → Notificări, aniversările, reminderele din notițe și reminderele programate sunt programate pe telefon, la oră exactă, pe 7 zile înainte (și refăcute în fundal). Ce trimit ceilalți (cumpărături, evenimente, notițe) se verifică în fundal la ~15 minute.
- **Setări doar în APK** (Setări → Notificări → „Pe acest telefon”): pe fiecare categorie, normală sau persistentă, ce se vede pe ecranul blocat și dacă aprinde ecranul câteva secunde (fără să-l țină pornit). Butoane „Gata” și „Amână 10 min” pe notificare.
- **11 widgeturi**, câte unul pentru fiecare chenar din „Astăzi”, redimensionabile, cu butoane: Am citit (Scriptură), ◀ ▶ (Biblia 360, Gândul zilei), Azi/Urmează (Aniversări), bifă și „+ Adaugă” (Cumpărături), „+ Notiță”.
- În APK: login Google cu contul de pe telefon (rezervă: codul de asociere), tipărire/PDF prin Android, rapoartele și copia de siguranță se salvează în Descărcări, „Ecran pornit” nativ.
- Setări → versiuni: rândul nou „Aplicația Android (APK)”, lângă GitHub și Apps Script (doar în APK).

## v24.70 — 2026-12-17 — Notele Anania în IndexedDB

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Notele de subsol Anania (~8,6 MB) nu mai încap în localStorage (limită ~5 MB); se păstrează acum în IndexedDB (`diih_big`) și se încarcă la pornire. Datele din cloud nu se schimbă.
- Corectat în v24.69: `sw.js` fusese golit din greșeală; restaurat.

## v24.69 — 2026-12-17 — Eliberare memorie locală

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- La pornire se șterge cheia veche `medsched-demo-v3` (alt proiect de pe același site, format depășit, nefolosit de codul actual), care ocupa ~2,5 MB din memoria locală comună.

## v24.68 — 2026-12-17 — Memorie locală plină: se eliberează cache-ul de poze, „Am citit” rezistent

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- La eroare de cotă la orice salvare locală se șterg pozele din cache (`diih_img_*`, se reiau din Drive) și salvarea se reia.
- „Am citit” nu se mai oprește dacă bifa din calendarul de rânduială nu se poate salva.
- Mesajul `LOCAL_STORAGE_FULL` din consolă arată acum și cele mai mari 4 chei.

## v24.67 — 2026-12-17 — Scriptură: „Am citit” funcționează și cu memoria locală plină

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Când memoria locală a browserului era plină (`LOCAL_STORAGE_FULL`), „Am citit” dădea eroare la salvarea locală și nu mai făcea nimic. Acum progresul rămâne în memorie și se trimite în cloud.
- De verificat: ce ocupă ~5 MB în memoria locală (curățare).

## v24.66 — 2026-12-16 — Psaltire: filtrele listei arată din nou persoanele

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- În lista grupului de Psaltire, filtrele **Grupul celor 20 Catisme** și **Copii bolnavi / alte nevoi** nu arătau pe nimeni, pentru că numele secțiunilor din filtru nu se potriveau cu cele din sheet. Acum filtrul recunoaște secțiunea după tip, oricum ar fi scrisă.
- La **Editează** o persoană din grup sau de la copii bolnavi, secțiunea apare corect selectată. Înainte rămânea goală și, la salvare, persoana putea dispărea din pomenirea zilnică până la sincronizare.

## v24.65 — 2026-12-15 — Legături directe pentru widgeturi

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Adresa `…/index.html#comasat` deschide direct Pomelnicul comasat, iar `…/index.html#scriptura` deschide tabul Scriptură. Folosite de widgeturile de pe ecranul telefonului.

## v24.64 — 2026-12-11 — Școală: confirmi activitățile din săptămânile speciale

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- La 🔎 Verificare, fiecare rând „… e în Săptămâna Verde/Altfel. Verifică dacă are loc.” are acum butonul **✓ Are loc**. Apăsat, rândul dispare din „de confirmat”. Când sunt mai multe, **✓ Toate au loc** le confirmă dintr-o dată.
- Confirmările se salvează în `Setari` (cheia nouă `Scoala_ConfirmariSaptSpeciale`, un rând adăugat) și se văd la toată familia. Sub listă apare „✓ N activități confirmate · reafișează”, ca să le poți readuce la verificare.
- Butoanele apar doar pentru cine are drept de editare la Școală și la Setări (ex. admin).

## v24.63 — 2026-12-11 — Școală: „Salvează Activitate” trimite mereu în sheet

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script (backend-ul 24.62 deja publicat e cel corect).
- **Publică și reparațiile din v24.62** (salvări pe rând, reîncercare automată, bifa „🔀 Se poate intercala”), care nu ajunseseră în aplicația live: telefonul rula încă v24.61 cu backend 24.62.
- **Butonul „Salvează Activitate” nu mai pare mort.** Cauza găsită: dacă memoria locală a browserului e plină (e comună tuturor paginilor de pe github.io), salvarea locală dădea eroare și oprea totul înainte să trimită activitățile spre sheet. Acum o salvare locală eșuată nu mai blochează trimiterea; activitățile ajung în `Scoala_Activitati` și apar după sincronizare.
- Orice altă eroare la salvare apare acum pe ecran („⚠️ Activitatea nu s-a putut salva: …”), nu mai trece neobservată, și se notează în `LOG_Sistem` (`SCHOOL_SAVE_ERROR`). Memoria locală plină se notează o dată pe sesiune (`LOCAL_STORAGE_FULL`), iar o salvare respinsă de server de 3 ori arată motivul primit (`SCHOOL_SAVE_RETRY`).

## v24.62 — 2026-12-03 — Școală: activitățile din șablon nu mai dispar + bifa „se poate intercala”

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`). **Necesită deploy** în Apps Script (fișierul `_API.gs`: `saveSchoolActivities`, `deleteSchoolActivity`, `batchUpdateSchoolStatus`, `saveSchoolSablon`, `getScoalaSabloaneData`; coloana nouă `Intercalare` din `Scoala_Sabloane` se adaugă singură la final la prima salvare a unui șablon sau cu `setupScoalaSabloane`).
- **Activitățile nu mai dispar.** Cauza: când adăugai pe aceleași zile o activitate din șablon după ce adăugaseși altele pe mai multe zile, cele două salvări rulau în paralel pe server și rândurile uneia se pierdeau, deși serverul confirma. Aplicația le arăta câteva secunde, apoi sincronizarea le scotea.
- Acum salvările din Școală pleacă pe rând, în bucăți mici, iar serverul scrie o singură modificare o dată (toate rândurile dintr-o dată). Aplicația verifică răspunsul și reîncearcă singură; ce nu a ajuns rămâne afișat și se trimite din nou (și după repornirea aplicației sau când revine semnalul).
- **Șabloane → bifă nouă „🔀 Se poate intercala cu alte activități”** (ex. Semi, Catering). Activitățile din astfel de șabloane pot avea aceeași oră cu altele: nu se mai mută automat, nu împing alte activități în alt interval și nu mai apar ca „suprapuse” la 🔎 Verificare. Cardul șablonului arată bifa.
- Activitățile vechi fără legătură cu șablonul sunt recunoscute după copil + instituție + titlu, ca la restul funcțiilor de șablon.

## v24.61 — 2026-12-02 — Bifele și butoanele nu mai „sar înapoi”

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- **Scriptură:** cartea sau capitolul marcat ca citit rămâne bifat din prima. Cauza: sincronizarea automată (la 20 de secunde) pornită chiar înainte de bifă aducea progresul vechi de pe server și ștergea bifa după câteva secunde. Acum un răspuns cerut înainte ca serverul să confirme bifa e ignorat, iar bifele trimise rapid una după alta pleacă pe rând, în ordine.
- Dacă trimiterea progresului eșuează din lipsă de semnal, aplicația mai încearcă singură de până la 3 ori (la 15 secunde), în loc să aștepte următoarea bifă.
- **Același tipar, reparat și în alte module:** Școală (Achitat / În așteptare, adăugare, editare, ștergere, mutări, preț nou din șablon, ștergerea temelor), Pomelnic (Atenție, Pomelnicul Andreei, editare, persoană nouă), Psaltire (grupul: adăugare, editare, ștergere), Note Biblia (editare, ștergere, anulare), Gândul zilei (activ/inactiv, editare, adăugare), Inventar și Setări (număr de persoane pe zi la Pomelnic și Psaltire, grade extra, notificări, setările salvate din aplicație, ex. modelul de citire activ).
- Cum funcționează: fiecare modificare rămâne afișată până când serverul o confirmă și o sincronizare ulterioară o aduce înapoi (cel mult 3 minute dacă scrierea nu ajunge deloc; atunci se vede din nou ce e pe server).
- Psaltire: alegerea „Toți” la numărul de persoane pe zi nu mai revine la 20 după sincronizare.
- Cumpărăturile, Notițele, Temele (bifa „gata”), Șabloanele și Notificările aveau deja această protecție și nu s-au schimbat.

## v24.60 — 2026-11-28 — Autoscroll: ecranul nu se stinge cât derulează

Doar frontend (`autoscroll.js`, `index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Cât rulează **Autoscroll**, ecranul rămâne aprins, fără buton în plus și fără nimic pe ecran. La oprire (⏹ sau la capătul paginii) telefonul revine la stingerea normală.
- Funcționează separat de butonul ☀️ „Ecran pornit”: nu îi schimbă setarea și nu îl pornește sau oprește.
- Android și iPhone cu iOS recent folosesc blocarea de ecran a browserului (Wake Lock). Doar pe telefoanele fără ea pornește, cât derulează, un clip video mut și invizibil.
- Dacă ieși din aplicație și revii, ecranul se ține din nou aprins cât autoscrollul încă rulează.

## v24.59 — 2026-11-25 — Școală: șabloane de plăți recurente cu istoric de prețuri

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`). **Necesită deploy** în Apps Script (fișierul `_API.gs`; foile noi `Scoala_Sabloane` și `Scoala_Tarife` se creează singure la prima salvare sau cu `setupScoalaSabloane`).
- Subtab nou **🔁 Șabloane** în Școală. Un șablon e o plată care se repetă cu același nume (ex. „Semi”), legată de un copil și o instituție, cu tip de plată, ore, culoare și status implicit.
- **Istoric de prețuri**: „💲 Preț nou” cere prețul și data „valabil de la”. Zilele de dinainte rămân cu prețul vechi în calendar, sumar și rapoarte (activitățile salvate își păstrează tariful). Istoricul se vede pe card; un tarif greșit se poate anula (rămâne în foaie, marcat).
- După un preț nou, dacă există activități deja create de la acea dată, neachitate și cu alt preț, aplicația întreabă dacă să le actualizeze. Cele achitate și cele de dinainte nu se ating.
- **Profile copil** (copil + instituție, tip plată, ore, culoare), oricâte. Un șablon poate folosi un profil, iar câmpurile lăsate goale vin din profil.
- **Sugestii din activitățile tale**: combinațiile găsite în calendar (ex. copil + școală, „Semi”) devin profil sau șablon dintr-o atingere; la șabloane, prețurile folosite până acum devin istoricul lui.
- În „Adaugă / Editează activitate” apare **🔁 Din șablon**: alegerea unui șablon sau profil completează câmpurile. La salvarea pe mai multe zile, fiecare zi primește tariful valabil la data ei. La editarea unei activități existente tariful salvat rămâne, până alegi din nou șablonul.
- Arhivarea e soft (🗄️), cu confirmare; se poate reactiva din „Arhivate”.
- Activitățile vechi nu se schimbă; cele noi țin minte șablonul în metadatele existente (coloana `RemindereJson`), fără coloane noi în `Scoala_Activitati`.

## v24.58 — 2026-11-24 — Buton „Citește” spre Biblia Anania

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- În widgetul „Continuitate Sf. Scriptură” (Astăzi) și în cardul „Următorul capitol de citit” (Scriptură) apare un buton albastru **📖 Citește**, deasupra lui „✓ Am citit”. Deschide într-un tab nou capitolul curent din programul de citire pe biblia.dervent.ro (Biblia Anania), ex. 2 Par. 23.
- Butonul mic ↗ din cardul Scripturii a fost înlocuit de noul buton (același link).
- Când tot canonul e parcurs, butonul se ascunde.

## v24.57 — 2026-11-23 — Raport „note legate” în Note Biblia

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- În Note Biblia apare o linie: „Legate de capitole: X din N note”, cu câte note au capitol lipsă sau în afara cărții și lista cărților din Sheet care nu se potrivesc cu numele din aplicație (cu numărul de note). Verde dacă toate sunt legate, galben dacă nu.

## v24.56 — 2026-11-23 — Număr de note Anania la capitolul de citit

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- În widgetul „Continuitate Sf. Scriptură” (Astăzi) și în cardul „Următorul capitol de citit” (Scriptură) apare „📝 N note Anania”: câte note are capitolul în registrul „Note Biblia” (foaia de calcul, deja încărcată în aplicație).
- Același număr apare la fiecare referință (concordanță) din card și din lista modelului cu concordanțe, și la capitolul principal din listă; la referințele pe versete se numără doar notele din versetele respective.
- Atingerea numărului deschide „Note Biblia” direct la capitolul respectiv.
- Dacă o carte nu are nicio notă în registru (ex. Evangheliile), nu se afișează nimic; nu se pretinde „0 note”.

## v24.55 — 2026-11-22 — Iov, deuterocanonice și Noul Testament în modelul cu concordanțe

Doar frontend (`concordante.js`, `index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- **Iov** (42 de capitole) după Facerea; textul din BVA nu dă dată, deci așezarea e după tradiție (nivel 3). Referințe: Iac. 5:11, Iez. 14, 1 Cor. 3:19 (citează Iov 5:13), Rom. 11:35 (citează Iov 41:3).
- **Deuterocanonice ca referințe**: Baruh 1–5 la 4 Regi 25 (Baruh 1:1-9, verificat în Anania), Plângerile și Epistola lui Ieremia (nivel 3), Cântarea celor trei tineri la Daniel 3, Iuditei lângă întoarcerea din robie (Iuditei 4:3, verificat în Anania; nivel 3).
- **Noul Testament**: Matei 1–28 ca fir principal, cu fiecare capitol din Marc, Luca și Ioan atașat o singură dată ca referință întreagă (aceleași întâmplări; Ioan 2–5 și 7–11 sunt așezări de nivel 3). Fapte 1–28 cu epistolele unde Scriptura numește cetatea sau întâmplarea (1 Tes. la Corint, 1 Cor. la Efes, Romani în Grecia, Efes/Col/Filim din Roma). Apocalipsa 1–22 cu epistolele lui Ioan.
- Modelul se numește acum „de la Facere la Apocalipsă”: 526 de poziții. ID-urile existente nu s-au schimbat.
- Fiecare capitol al Evangheliilor, Faptelor, Apocalipsei și Iovului apare o dată (verificat prin script).

## v24.54 — 2026-11-22 — Modelul cu concordanțe începe de la Facere (Facerea–Rut, 1–2 Regi)

Doar frontend (`concordante.js`, `index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- 291 de poziții noi **înaintea lui Solomon**: Facerea, Ieșirea, Leviticul, Numerii, Deuteronomul, Isus Navi, Judecătorii, Rut, 1 Regi și 2 Regi (câte un capitol pe poziție).
- Referințe doar unde le leagă chiar Scriptura: citate în Noul Testament (Evr. 11, Rom. 4, Fapte 7 etc.), reluări în Deuteronom și Paralipomena, psalmi cu titlu istoric (titlurile Ps. 33, 50, 58 verificate în BVA pe biblia.dervent.ro).
- Capitolele deja bifate în evidența ta (inclusiv din planul Pr. Nicolae Dima) apar citite; primul capitol necitit din modelul cu concordanțe poate deveni acum „următorul” (începe acum de la Facere).
- Numele modelului: „de la Facere la Macabei”. Id-urile poziției și ale referințelor existente nu s-au schimbat.

## v24.53 — 2026-11-22 — Concordanțele se văd înainte de „Am citit”; pagina nu mai sare

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- La cardul „Următorul capitol de citit” (Scriptură) și la widgetul „Continuitate Sf. Scriptură” (Astăzi) apar acum **concordanțele capitolului**, înainte să bifezi: fiecare referință cu bifa ei, sursa și link 📖 Anania; sau „Legat de …” când capitolul e referință la alt loc. Se văd în orice plan activ (și în Pr. Nicolae Dima).
- Titlul capitolului următor nu mai e tăiat: se scrie întreg, pe mai multe rânduri.
- Butonul ↗ de lângă „Am citit” deschide acum capitolul în Biblia Anania (înainte ducea la o pagină generală).
- La „Am citit”, la bifarea unui capitol, a unei poziții sau a unei referințe, **pagina și listele rămân unde erau** (înainte săreau în sus la redesenare).

## v24.52 — 2026-11-22 — Concordanțe și în planul Pr. Nicolae Dima; tranșa a doua (profeți, Macabei)

Doar frontend (`index.html`, `concordante.js`, `sw.js`). Nu necesită deploy în Apps Script.
- **Referințele se bifează singure** când capitolele lor sunt citite: dacă bifezi un capitol sau o carte întreagă în Canonic, în planul Pr. Nicolae Dima sau în alt model, referința respectivă (de ex. Isaia 36 de la 4 Regi 18) apare bifată, cu „citit deja la …”. Funcționează și pentru referințe pe versete, când tot capitolul e citit.
- Debifarea unei referințe deja citite cere confirmare, pentru că capitolele devin necitite peste tot.
- În **planul Pr. Nicolae Dima** (și în celelalte modele pe cărți): fiecare poziție arată câte capitole sunt citite (de ex. „1/36 cap.”) și are „Concordanțe (N)”, lista legăturilor în care apare cartea, cu ✓ sau ○ și link 📖 Anania. Bifele pozițiilor nu s-au schimbat.
- **Modelul cronologic-paralel** are acum 115 poziții și se numește „de la Solomon la Macabei”: Ieremia (toate cele 52 de capitole, în vremea regilor), Iezechiel, Isaia 9–35 și 40–66, Ioil, Naum, Avacum, Zaharia 9–14, apoi 3 și 1 Macabei cu 2 Macabei ca referințe. Numerotarea din Ieremia în Anania e cea ebraică (verificat pe biblia.dervent.ro).
- Legăturile care nu sunt date în text (așezate după cronologie sau tradiție) au semnul „?”.
- Rămân pentru v24.53+: Facerea–Rut, Iov, Iuditei, Noul Testament.

## v24.51 — 2026-11-22 — Model de citire „Cronologic-paralel (cu concordanțe)”, prima tranșă

Frontend (`index.html`, `concordante.js` nou, `sw.js`) și backend (`_API.gs`, 24.51). **Necesită deploy în Apps Script** (`_API.gs`). Fără taburi noi: la prima salvare apare o coloană nouă, „Concordante”, la finalul tabului ProgresScriptura.
- Plan de citire (Model): apare modelul **„Cronologic-paralel cu concordanțe (de la Solomon la Neemia)”**, lângă cele existente. Ai 92 de poziții: 3 și 4 Regi, apoi Daniel, 1 Ezdra, Estera și Neemia.
- La fiecare poziție ai **o bifă pentru capitolul principal** și **câte una pentru fiecare referință** (de ex. 4 Regi 18 → Isaia 36, 2 Paralipomena 29–32, Sirah 48, Miheia). Le bifezi când vrei, în orice ordine. Poziția se încheie (verde) doar când sunt bifate toate.
- Fiecare capitol are link **📖 Anania** direct în Biblia Anania (biblia.dervent.ro), la versetul exact acolo unde e cazul. Sub fiecare referință e scrisă sursa legăturii. Legăturile așezate după cronologie sau tradiție au semnul „?”.
- Capitolul principal se bifează în evidența ta obișnuită, deci apare citit și în Canonic și în celelalte modele. Referința pe capitole întregi bifează și capitolul în evidență; referința pe câteva versete, nu.
- Când un capitol apare și în altă poziție, vezi „Apare și la: …”, iar o referință deja citită arată „citit deja la …”.
- „Lectură nouă” golește și bifele referințelor (rămân în istoric); copia de siguranță și restaurarea admin le includ.
- **Linkurile spre Biblia Anania** din aplicație (versetul zilei etc.) foloseau coduri ghicite din primele litere și greșeau la multe cărți (de ex. Isaia). Acum folosesc codurile reale de pe site.
- Ce nu e încă în această tranșă (vine în v24.52+): profeții fără dată în text (Isaia 9–35 și 40–66, Ieremia 2–51, Iezechiel 2–48, Ioil, Naum, Avacum), Iov, Iuditei, Macabei, adaosurile la Estera, Facerea–Rut și Noul Testament. Numerotarea capitolelor din Ieremia în BVA se verifică înainte.
- Backend (`_API.gs`): `scripturaFindRow`, `scripturaSaveRow`, `scripturaArchive`, `scripturaPublic` și acțiunile `saveScripturaProgress` / `adminRestoreScriptura` citesc și scriu coloana „Concordante”. Acțiunile existente nu își schimbă semnătura; aplicația nouă merge și cu backend-ul vechi (doar că bifele referințelor rămân pe dispozitiv până la deploy).
- Sursele legăturilor: textul Scripturii (BVA), trimiterile „Параллели” din Biblia ortodoxă de pe azbyka.ru (verificate pentru Isaia 36 și Isaia 7), titlurile profeților și ale psalmilor. Neverificat încă pe fiecare capitol în Anania; se completează în tranșele următoare.

## v24.50 — 2026-11-22 — Autoscroll fluid

Doar frontend (`autoscroll.js`, `index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Derularea nu mai înaintează din pixel în pixel (care făcea textul să tremure): mișcarea e acum continuă, chiar și la viteza cea mai mică.
- Treptele de viteză sunt mai fine (12, de la foarte lent la rapid); treapta implicită e lentă. Treapta aleasă se resetează o dată la această versiune.

## v24.49 — 2026-11-21 — Autoscroll plutitor

Doar frontend (`autoscroll.js` nou, `familie.js`, `index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Buton nou, discret și semitransparent (săgeți în jos), fix în stânga-jos, vizibil în toată aplicația. Apăsat o dată, pornește derularea foarte lentă.
- Derulează containerul care se mișcă efectiv în ecranul curent: pagina, ferestrele deschise, Rugăciuni, Biblia, Psaltire.
- A doua apăsare deschide controlul mic: **−** mai încet, **+** mai repede (8 trepte, ține minte treapta), **⏹** oprește.
- Cât ții degetul pe ecran, derularea se oprește singură; la capătul paginii se oprește cu un mesaj.
- Se ascunde / reafișează din 🔔 Notificări, bifa „Autoscroll” (lângă „Butonul ☀️ Ecran pornit”).

## v24.48 — 2026-11-16 — Textele rugăciunilor în tabul Rugăciuni

Doar frontend (`index.html`, `rugaciuni.js`, `rugaciuni-texte.js` nou, `sw.js`). Nu necesită deploy în Apps Script.
- Subtaburile din Rugăciuni au acum textele: **Spovedanie** (înainte și după), **Împărtășanie** (canonul și rugăciunile dinainte de Sfânta Împărtășire), **Dimineață**, **Seară**, **Înainte de Psaltire** (rânduiala citirii Psaltirii) și un subtab nou, **Începerea lucrului**.
- Titlurile sunt îngroșate (roz pentru rugăciune, auriu pentru subtitluri), iar indicațiile („Slavă...”, „de trei ori”, „Apoi:”) sunt în cursive.
- La spovedanie, rugăciunile începătoare, Psalmul 50 și Crezul apar o singură dată în text complet, aceleași la „înainte” și „după”, cu varianta de la rugăciunile de dimineață.
- Textele stau în `rugaciuni-texte.js`; se adaugă rugăciuni noi acolo, fără să umbli în `index.html`.

## v24.47 — 2026-11-16 — Tab nou „Rugăciuni”

Doar frontend (`index.html`, `rugaciuni.js` nou, `sw.js`). Nu necesită deploy în Apps Script.
- În Mai multe → Rugăciune apare butonul **Rugăciuni**. Are subtaburile Spovedanie, Împărtășanie, Dimineață, Seară și Înainte de Psaltire, într-o bară care se derulează lateral. Aplicația ține minte ultimul subtab deschis.
- Subtaburile sunt deocamdată goale; textele rugăciunilor se adaugă în versiunea următoare.

## v24.46 — 2026-11-16 — Fără „Calendar Bife” în fereastra Psaltirii

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- În fereastra „Rânduială Zilnică” (Psaltire) au rămas două subtaburi: „Catisma & Pomelnic” și „Rugăciune Neam”. Subtabul „Calendar Bife” a fost scos.
- Bifele deja făcute rămân salvate; nu se șterge nimic.

## v24.45 — 2026-11-16 — Persoane noi în psaltire fără simboluri ciudate; note Biblia mai rapide

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- **Persoană nouă în grupul de psaltire:** numele ajungea în foaie cu un adaos ciudat („Nume§iune=…”) și secțiunea aleasă nu se salva. Cauza era o greșeală în adresa trimisă la salvare (la adăugare și la editare). S-a corectat: numele iese curat, iar secțiunea aleasă se salvează.
- Rândurile deja adăugate greșit se curăță la afișare (numele fără adaos, secțiunea recuperată din adaos). Foaia nu se modifică; la prima editare a unei persoane din ele, numele curat se salvează.
- **Note Biblia (registrul):** lista nu se mai desenează toată odată; apar câte 40, cu butonul „Arată încă 40”. Căutarea rămâne pe toate notele.

## v24.44 — 2026-11-10 — Bolnavii în pomelnicul zilei și în cel comasat

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- Cei vii care au bifa **„Bolnav”** în pomelnic (coloana N) apar în fiecare zi, toți, într-o secțiune nouă **„Pentru cei bolnavi”**, între vii și adormiți: în Pomelnic → Pomelnicul Zilei și în widgetul din Astăzi.
- În **Pomelnicul comasat** apar înaintea bolnavilor din psaltire, ca „Pomelnic personal · bolnavi”. Textul „După bolnavi” vine după ambele liste.
- În Pomelnicul Zilei, sub „Categorii incluse mereu”, două bife: „Arată-i în pomelnicul zilei” și „Arată-i în pomelnicul comasat”. Fiecare profil alege pentru el; implicit sunt afișați. Se salvează în Setări (chei noi `PomelnicBolnavi_*`), iar la cine nu are drept pe Setări rămân pe dispozitiv.
- Bolnavii rămân și în rotația celor vii, ca până acum; tiparul (Format Altar, PDF) nu s-a schimbat.

## v24.43 — 2026-11-09 — Pomelnicul comasat

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.
- În Pomelnic apare primul subtab, **„Comasat”**: o singură listă cu toți cei de pomenit azi, în ordinea: vii din pomelnicul personal (categoriile incluse mereu, ca familia, apar primele), apoi psaltirea (părinți duhovnici, grupul de rând, bolnavi / alte nevoi, cu aceeași rotație ca în Citirea Psaltirii), apoi adormiții din pomelnicul personal.
- Numele se văd întregi, pe mai multe rânduri dacă e nevoie. La persoanele din pomelnicul personal apare doar categoria, fără vârstă.
- Între grupuri poți scrie texte sau rugăciuni (după vii, după grupul de psaltire, după bolnavi, după adormiți), de până la 1.500 de caractere fiecare. Doar administratorul le scrie; se salvează în Setări (chei noi `PomelnicComasat_*`) și se văd pe toate dispozitivele. Un text gol nu lasă loc liber.
- Sus sunt trimiteri spre Pomelnicul personal și spre lista de la catisme.
- Widget nou în Astăzi, „Pomelnicul comasat” (se activează din Setări → widgeturi). Cine nu e administrator vede doar partea personală.

## v24.42 — 2026-11-06 — Adservio dintr-un buton, fără marcaj

Frontend (`index.html`, `sw.js`) și backend (`_API.gs` 24.42 + `Adservio.gs`). **Necesită deploy** în Apps Script (ambele fișiere).
- În Școală → Adservio, butonul **„Actualizează din Adservio”** aduce absențele, notele, mediile și temele direct, de pe telefon sau de pe laptop. Nu mai e nevoie să deschizi Adservio și să apeși marcajul.
- Dacă Adservio cere cod de verificare, aplicația afișează o casetă: scrii codul primit (e-mail, SMS sau aplicația de autentificare) o singură dată. Cu „Ține minte” bifat, data viitoare nu mai cere cod.
- După primul cod acceptat, actualizarea automată de la 07:00 și 16:00 pornește singură.
- Doar administratorul poate scrie codul. Ceilalți, cu drept de editare pe Școală, pot apăsa butonul după ce codul a fost acceptat o dată.
- Datele aduse de server trec prin aceeași interpretare ca marcajul, deci arată la fel. Marcajul rămâne ca rezervă, pentru cazul în care Adservio refuză serverul („nu sunt robot”).

## v24.41 — 2026-10-31 — Bolnavii rotesc în Psaltirea de grup

Doar frontend (index.html, sw.js). Nu necesită deploy în Apps Script.
- În Psaltire (Catisma zilei), „Copii bolnavi / alte nevoi” nu mai apar toți odată: se rotesc cu aceeași mărime ca grupul (ex. 15 + 15 pe zi), până se pomenesc toți, apoi se reiau de la capăt. Titlul arată „X pomeniți azi din Y, ciclul Z”.
- Eticheta „15 din 301 · ciclul 2” nu mai iese din cadru; se mută pe rând nou dacă nu încape.
- Setări: casetele pentru bara de jos sunt mai mari și mai ușor de apăsat; titlul și textul fără simboluri ciudate.

## v24.40 — 2026-10-31 — Salut în Astăzi și iconițe în ferestre

Doar frontend (index.html, sw.js). Nu necesită deploy în Apps Script.
- În „Astăzi” apare un salut cu prenumele tău („Bună dimineața, Bogdan”), după ora zilei.
- Emoji-urile din titlurile ferestrelor și ale secțiunilor din Setări (notificări, widgeturi, profile, raport, inventar, persoană nouă ș.a.) au fost înlocuite cu iconițe în același stil ca meniul.
- Widgeturile din Astăzi rămân separate, în ordinea setată pe fiecare profil.

## v24.39 — 2026-10-31 — Versiunea afișată corect în Setări

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.

- În **Setări**, rândul „Versiune Curentă: v24.25 (Build 2026-10-19)” rămăsese scris de mână și nu se mai actualiza. A devenit **„Versiune pe acest dispozitiv”** și arată versiunea reală a aplicației. Dacă e aceeași cu „Pe server (GitHub)”, ai ultima versiune.
- Titlurile „Instalare aplicație” și „Curățare date” din Setări sunt scrise cu litere normale, ca restul aplicației.

## v24.38 — 2026-10-31 — Același stil în toate taburile

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script. Butoanele și funcțiile sunt aceleași.

- Titlurile de card din **Pomelnic, Școală, Notițe, Cumpărături, Scriptură, Mai multe** și din ferestrele care se deschid sunt scrise cu litere normale, la fel ca în Astăzi, nu cu MAJUSCULE mici.
- Insignele cu numere (ex. „0 / 50 cap.”) folosesc peste tot fontul aplicației.
- Câmpurile de scris și listele de ales sunt puțin mai înalte, cu colțuri egale. Când apeși într-unul, primește un contur albastru, ca să vezi unde scrii.

## v24.37 — 2026-10-31 — Astăzi: carduri în stilul nou

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script. Butoanele, ordinea widgeturilor și funcțiile sunt aceleași.

- Titlurile widgeturilor din Astăzi au acum **iconițe simple, cu linie**, în loc de emoji și sunt scrise cu litere normale, nu cu MAJUSCULE: Citirea Psaltirii, Biblia, Scriptura, Aniversările zilei, Pomelnicul de astăzi, Școală și activități, Cumpărături, Notițe și remindere, Gândul zilei, Inventar personal. La fel și „Sfinții zilei”.
- Insignele (ex. „0 Vii • 0 Adormiți”, „Capitol 1/50”, „0 de luat”) folosesc același font ca restul textului și au un fond discret.
- Cardurile au puțin mai mult spațiu în interior.

## v24.36 — 2026-10-31 — Aspect nou: font, culori calme, iconițe simple

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script. Butoanele și funcțiile sunt aceleași.

- Font nou în toată aplicația (**Inter**), mai ușor de citit pe telefon. Fără internet se folosește fontul telefonului.
- **Iconițe simple, desenate cu linie**, în locul emoji-urilor: în bara de jos, în meniul lateral de pe calculator și în „Mai multe”. În „Mai multe”, iconițele au culoarea grupei lor.
- **Culori mai calme:** fundal și carduri ușor mai deschise, fără degradeuri. Marginile colorate ale cardurilor (galben, roșu, violet) sunt acum neutre, iar culoarea rămâne doar la titluri.
- Pe telefon, data din antet nu se mai suprapune peste butonul de profil.

## v24.35 — 2026-10-31 — Pomelnic și Scriptură: toate opțiunile la vedere

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script. Butoanele și funcțiile sunt aceleași.

- **Pomelnic:** subtaburile (Pomelnicul Zilei, I. Personal, II. Psaltire Grup, III. Bolnavi, IV. Adormiți, V. Categorii), filtrele (Toți, Atenție, Vii, Adormiți, Selectează) și butoanele pentru persoanele selectate trec pe două rânduri. Nu mai trebuie derulate în lateral, iar cele de la capăt nu mai sunt tăiate.
- **Scriptură:** filtrele Toate / Vechiul / Noul Testament și „Doar modelul activ” nu mai ies din ecran.
- Insignele rotunjite (ex. „0 / 1347 cap.”, „0 / 50 cap.”) nu se mai rup pe două rânduri, în toată aplicația.
- Am verificat și Școală, Notițe și Cumpărături: nu a fost nevoie de schimbări.

## v24.34 — 2026-10-31 — Astăzi: widgeturi aerisite

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script. Ordinea widgeturilor și ce e bifat în Widget rămân cum le-ai setat.

- Antetele widgeturilor nu se mai înghesuie. Când nu încap pe un rând, insignele (ex. „Rânduială & Pomelnic Grup”, „0 Vii • 0 Adormiți”) și butoanele trec pe rândul următor, în loc să se rupă pe două rânduri sau să iasă din card.
- La **Gândul Zilei**, butoanele ◀ ▶ 🎲 📅 ⚙️ nu mai ies în afara cardului și sunt mai mari, mai ușor de apăsat. Mai mari sunt și ◀ ▶ de la Biblia.
- Spațiu ceva mai mare între widgeturi.

## v24.33 — 2026-10-31 — „Mai multe” pe grupe, meniul lateral pe grupe

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script. Butoanele și funcțiile sunt aceleași; s-au schimbat doar aranjarea și aspectul.

- **Mai multe** e împărțit pe grupe: **Rugăciune** (Psaltire, Scriptură, Nota Zilei, Note Biblia), **Familie** (Notificări), **Casă** (Inventar) și **Aplicație** (Setări, Widget, Admin, Info). Pe telefon sunt 4 butoane pe rând. Modulele mutate din bara de jos apar în grupa lor, iar o grupă fără butoane nu se mai afișează.
- **Meniul lateral** de pe calculator e pe aceleași grupe. Bara de jos de pe telefon rămâne în aceeași ordine.
- Aspectul de calculator pornește de la 900px, ca să se vadă și cu **„Site desktop”** din browserul telefonului (aprox. 980px). Înainte pornea de la 1024px, așa că pe telefon nu apărea.
- **Astăzi** are 2 coloane doar de la 1200px. Sub această lățime, coloanele ar fi mai înguste decât un telefon și butoanele n-ar mai încăpea.

## v24.32 — 2026-10-31 — Aspect aerisit pe telefon, meniu lateral pe calculator

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script. Toate butoanele și funcțiile au rămas aceleași; s-a schimbat doar aspectul.

- **Pe telefon:** textele foarte mici sunt acum mai mari și se citesc mai ușor. Bara de jos are iconițe mai mari și butoane mai ușor de apăsat. În widgetul Biblia, butoanele Dimineața/Seara trec pe rândul al doilea și titlul nu mai e strâns.
- **Pe calculator** (fereastră de cel puțin 1024px): bara de jos devine **meniu lateral** în stânga, iar conținutul folosește toată lățimea, nu doar o bandă îngustă ca pe telefon.
- **Astăzi** pe calculator: widgeturile se aranjează pe 2 coloane (3 pe ecrane foarte late).
- **Mai multe** pe calculator: 6 butoane pe rând. Ferestrele care se deschid sunt ceva mai late.
- Verificat (fără date reale, doar aranjarea): niciun tab nu mai iese în lateral la 390px (telefon) sau la 1440px (calculator).

## v24.31 — 2026-10-31 — Clopoțelul respectă notificările oprite

Doar frontend (`familie.js`, `index.html`, `sw.js`). Nu necesită deploy în Apps Script.

- Dacă oprești o categorie din **Setări → Notificări → Ce notificări primești** (🛒 produs adăugat de altcineva, ⏰ remindere, 🔔 centrul de notificări), ce vine din ea rămâne în clopoțel, estompat și cu 🔕, dar **nu mai face clopoțelul roșu** și **nu mai deschide singur centrul de notificări** la pornire.
- Invitațiile la evenimente se pot accepta sau ignora în continuare din listă.
- Schimbarea se vede imediat ce bifezi sau debifezi o categorie.

## v24.30 — 2026-10-31 — Pomelnicul zilei: tranșa întreagă, categoriile în plus și primele

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.

- **Tranșa zilnică** (ex. 20/zi) se alege acum doar din ceilalți: cei din „Categorii incluse mereu” nu mai ocupă locuri în rotație, deci ai mereu tranșa întreagă (jumătate vii, jumătate adormiți) plus categoriile, în plus.
- În listă, cei din categorii apar **primii**, apoi cei care se schimbă zilnic. Nimeni nu apare de două ori.
- Între cele două grupuri e o linie subțire, abia vizibilă, doar în aplicație. PDF Print și Format Altar nu o au (dar păstrează aceeași ordine).
- Rotația zilnică se recalculează pe lista fără categorii, așa că de azi pot apărea alte persoane decât ar fi apărut înainte.

## v24.29 — 2026-10-29 — Pomelnicul zilei: 8 categorii incluse mereu

Doar frontend (`index.html`, `sw.js`). Backend neschimbat față de v24.28 (nu e nevoie de alt deploy).

- Câmpurile „Categorii incluse mereu” sunt acum **8** (în loc de 4). Cele lăsate pe „— fără —” nu influențează nimic.

## v24.28 — 2026-10-29 — Pomelnic: tipar curat pentru altar, categorii pe toate dispozitivele

Frontend (`index.html`, `sw.js`) și backend (`_API.gs` 24.28). **Necesită deploy** (doar `API.gs`; fără el aplicația merge, dar categoriile rămân doar pe dispozitivul respectiv).

- **PDF Print** și **Format Altar** tipăresc acum doar **prenumele**: cei vii pe o parte, cei adormiți pe cealaltă. Fără titlu, dată, nume de familie sau categorii.
- Categoriile incluse mereu în pomelnicul zilei (max 4) se salvează în Setari și apar la fel pe toate dispozitivele.

## v24.27 — 2026-10-29 — Pomelnicul zilei: categorii incluse mereu

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.

- În **Pomelnic → Pomelnicul Zilei**, sub „Tranșă zilnică”, apar 4 câmpuri „Categorii incluse mereu”. Alegi până la 4 categorii (ex. 2. Familie, 2.1. Familie, 2.3. Familie).
- Toți cei din categoriile alese se adaugă la lista zilei: cei vii la „Pentru cei vii”, cei adormiți la „Pentru cei adormiți”, pe lângă tranșa rotativă (10/20/…). Un câmp lăsat pe „— fără —” nu afectează nimic; o persoană nu apare de două ori.
- Formatul Altar și PDF Print includ și aceste categorii. Alegerea se păstrează pe dispozitivul respectiv.
- Butonul „PDF Familie” a fost redenumit **„PDF Print”** (tipărește tot ce e în lista zilei).

## v24.26 — 2026-10-20 — Aniversări: „Astăzi” și „Urmează”

Doar frontend (`index.html`, `sw.js`). Backend neschimbat, nu e nevoie de deploy în Apps Script.

- Widgetul **🎉 Aniversările Zilei** de pe Astăzi are două file:
  - **Astăzi (n)**: aniversările și pomenirile zilei, ca până acum;
  - **Urmează**: următoarele **5** aniversări (naștere și pomenire), de la cea mai apropiată, cu data, vârsta pe care o împlinește și **în câte zile** e („mâine”, „poimâine”, „în 12 zile”). Cele din următoarele 3 zile sunt evidențiate.
- Apeși pe o persoană și se deschide fișa ei, ca la lista de azi.
- Notificările de aniversare rămân neschimbate.

## v24.25 — 2026-10-19 — Ecran pornit: clipurile de 5′ și 10′ puse; 30′/1h/2h = 10′ repetat

Doar frontend (`familie.js`, `index.html`, `sw.js`).

- Clipurile YouTube pentru 5′ și 10′ sunt puse direct în aplicație (cele din Setari, dacă există, au prioritate).
- 30′ / 1h / 2h: până se pot încărca clipurile lungi (YouTube cere verificarea contului pentru clipuri peste 15 minute), butonul redă clipul de 10′ de 3 / 6 / 12 ori la rând, printr-un playlist generat de YouTube. Pe buton apare „10′×3” etc. Numărătoarea din clip pornește de la 10:00 la fiecare repetare.
- Linkurile ignoră parametrii de urmărire (ex. `?is=…`).

## v24.24 — 2026-10-19 — Ecran pornit: varianta 2 prin YouTube (5′ / 10′ / 30′ / 1h / 2h)

Doar frontend (`familie.js`, `index.html`, `sw.js`). Nu necesită deploy în Apps Script.

- Testat pe 18.10: doar fereastra plutitoare (PiP) a YouTube ține ecranul aprins peste Teams pe toate telefoanele. Varianta 2 din meniul ☀️ are acum 5 butoane, 5′ / 10′ / 30′ / 1h / 2h; fiecare deschide în YouTube clipul cu numărătoarea respectivă (clipuri proprii, nelistate).
- Linkurile se salvează în Setari (`YoutubeEcranPornit`), deci sunt aceleași pentru toată familia. Le pune adminul din „⚙ Linkuri YouTube” (acceptă orice format de link YouTube). Butoanele fără link apar gri.
- Instrucțiuni scurte în meniu („Cum se folosește”): ieși din YouTube cât rulează clipul → fereastră plutitoare; setările de activat o dată pe Samsung și iPhone.
- Eliminate `pip.html` și `pip/pip-120.mp4` (PiP cu video propriu nu ținea ecranul aprins). Varianta 1 (ecran aprins cât aplicația e deschisă) rămâne.

## v24.23 — 2026-10-19 — Căutare pe coloane, Adservio în calendar, ore ocupate mutate automat

Frontend (`index.html`, `sw.js`) și backend (`_API.gs` 24.23). **Necesită deploy** (doar `API.gs`).

### Căutare
- Rezultatele apar într-o **listă pe coloane**: Data, tip (📌 activitate, 📗 calificativ, ⚠️ absență), Titlu, Sumă, Status, Detalii. Apeși pe capul unei coloane ca să sortezi.
- Sus apar numărul de rezultate și **totalul sumelor** găsite.
- Apeși pe un rând și calendarul sare la zi. Lista se strânge, iar bara **◀ 3/27 ▶** te duce la rezultatul următor sau anterior. „☰ Listă” o redeschide.
- Se caută și în calificativele și absențele din Adservio.

### Adservio în calendar
- Zilele cu calificative au 📗. Zilele cu absențe au ⚠️ (nemotivată) sau 🩺 (motivată).
- La selectarea zilei, sub activități apare caseta **Adservio**, cu calificativul, materia, tipul, profesorul, explicația și absențele zilei.

### Ore ocupate
- Dacă salvezi o activitate peste o oră deja ocupată în aceeași zi, la același copil, aplicația o **mută singură în primul interval liber** de aceeași durată și îți spune noua oră. Funcționează la adăugare, la editare și la editarea la calup.
- Activitățile fără oră salvată (cele importate și cele mai vechi) nu mai sunt raportate ca suprapuse. La ele scrie „fără oră”.
- În „🔎 Verificare” apare butonul **„⏰ Mută automat suprapunerile”**. Rămân pe loc activitățile care nu se suprapun și se mută doar cele în plus. Cere confirmare.

## v24.22 — 2026-10-19 — Căutare în activitățile școlare

Doar frontend (`index.html`, `sw.js`). Backend neschimbat, nu e nevoie de deploy în Apps Script.

- Lângă butonul **📅 Astăzi** din calendarul Școală e un buton **🔍**. Deschide un câmp de căutare (ascuns în rest).
- Pe măsură ce scrii, apar sugestii din toate activitățile: după titlu, sumă (ex. „70” găsește activitățile de 70 lei), notă, comentariul plății, instituție, copil, status sau dată (ex. „23.09” sau „2023-09”). Nu contează diacriticele.
- Fiecare sugestie arată data, suma, statusul și nota. Apeși pe ea și calendarul sare direct la ziua respectivă, cu ziua selectată.

## v24.21 — 2026-10-19 — „În atenția dvs.” pe Astăzi; plusuri/minusuri de activitate

Frontend (`index.html`, `sw.js`) și `Adservio.gs` (doar fișierul Adservio, pentru plusuri/minusuri).

- Widgetul **Școală** de pe Astăzi are secțiunea **„În atenția dvs.”** (apare doar când e ceva de văzut, din anul școlar curent):
  - ⚠️ absențele **nemotivate** din Adservio (câte sunt, cu materia și data);
  - 📗 calificativele **noi din ultimele 7 zile** (după data intrării în catalog), 💬 dacă au explicație;
  - 💰 **de plată**: suma activităților neachitate până azi și câte au termenul depășit.
- **Plusuri / minusuri de activitate** la oră (Adservio le ține ca număr pe materie, fără dată): apar lângă mediile materiei, ca „Activitate: +3 / −1”. Se preiau la următoarea apăsare a marcajului.

## v24.20 — 2026-10-19 — Notificări pornite/oprite pe categorii; actualizare sigură după deploy

Doar frontend (`index.html`, `familie.js`, `sw.js`). Backend neschimbat, nu e nevoie de deploy în Apps Script.

### Ce notificări primești
- Setări → Notificări are sus cardul **„✅ Ce notificări primești”**: câte o bifă pentru fiecare categorie — Psaltire, zile de naștere, pomeniri, aniversare pe persoană, școală, gânduri/cumpărături (amintire), remindere din notițe, produs adăugat de altcineva, ⏰ remindere programate, 🔔 centrul de notificări.
- Fiecare profil își vede **doar categoriile la care are acces** (permisiunile date de admin în Admin → Profile).
- Bifa se salvează **imediat**, pe profil (aceeași configurație ca „Salvează Toate Notificările”), deci e la fel pe toate dispozitivele contului. Cardul cu orele unei categorii oprite apare estompat, dar rămâne editabil.
- O categorie oprită nu mai declanșează alerta pe telefon. La „Centrul de notificări”, mesajele rămân în 🔔, doar fără alertă.

### Curăță cache-ul și versiuni noi
- „⚡ Curăță Cache & Reîncarcă” cere acum fișierele aplicației **direct de la server** (ocolind cache-ul HTTP de 10 minute al GitHub Pages) și redeschide aplicația la o adresă nouă, ca să nu poată rămâne pe versiunea veche. Datele, contul și setările rămân.
- Service worker-ul verifică la server fișierele aplicației la fiecare încărcare (răspuns mic dacă nu s-au schimbat), deci un deploy nou ajunge singur.
- La pornire și la revenirea în aplicație (cel mult o dată la 10 minute), aplicația compară versiunea ei cu cea publicată; dacă e una mai nouă, apare o bandă **„Versiune nouă … Actualizează”**. În Setări apare și „Pe server (GitHub): vX”.

## v24.19 — 2026-10-19 — Adservio complet: marcaj nou, interpretare pe date reale

Frontend (`index.html`, `sw.js`, fișier nou `adservio-marcaj.js`) și backend (`_API.gs` 24.19 + `Adservio.gs`). **Necesită deploy** (ambele fișiere) și reinstalarea marcajului.

- **Marcaj nou** (`adservio-marcaj.js`): găsește copilul din profilul părintelui (`parinti/elev?epID=`), apoi, pentru fiecare clasă (toți anii), cere perioadele, calificativele cu mediile, absențele, scutirile, avertismentele, mediile generale, temele, vacanțele, zilele libere și orarul zilei. Trimite răspunsurile **neprelucrate**; interpretarea o face serverul, deci marcajul nu se mai reinstalează când se schimbă ce extragem. Dacă site-ul blochează trimiterea, folosește un formular într-un tab nou.
- **Generare din aplicație** (doar admin): Școală → Adservio → „🔖 Generează marcajul”. Aplicația cere cheia de trimitere de la server (`adservioMarcajKey`) și o pune în marcaj; nicio cheie în repo.
- **Interpretare pe structura reală** (verificată pe contul real, 2026-10-19):
  - absențe: motivată = `absStatus` 2; **motivul și documentul** vin din scutirea care acoperă ziua (medical / cererea părintelui, cu detalii și link spre document);
  - calificative: tip (test / oral / proiect), **data primirii** (`notaDataInsert`, când diferă de data notei), profesor, modul, **explicația** profesorului (`notaObs`);
  - medii pe materie și media generală; în anul curent, cele neîncheiate apar „(provizorie)”;
  - vacanțele și zilele libere oficiale (pot colora calendarele aplicației, punctul următor).
- Taburi noi în sheet: `Adservio_Medii`, `Adservio_Extra` (scutiri, avertismente, vacanțe, zile libere) și `Adservio_Raw` (mostre din fiecare răspuns, pentru diagnostic). `Adservio_Absente` și `Adservio_Note` primesc coloane noi la final.
- **Subtab Adservio**: alegerea anului școlar (implicit cel curent), absențe cu motiv și 📎 document, calificative pe materie cu medii și detalii la apăsare (data primirii, profesor, 💬 explicație), listă de scutiri, vacanțe și zile libere viitoare. Linkurile spre documente se acceptă doar de pe domeniile Adservio.
- Marcajul vechi (format v1) e acceptat în continuare.

## v24.18 — 2026-10-18 — Cumpărături: cantitatea mai mare de 1 sare în ochi

Doar frontend (`index.html`, `sw.js`).

- Când cantitatea nu e 1 (ex. „3”, „2 kg”, „500 g”), apare ca etichetă **roșie, îngroșată și mai mare** lângă produs („×3”, „2 kg”), atât în lista pe magazine, cât și în lista simplă. Cantitatea 1 rămâne discretă („1 buc”).
- În widgetul Cumpărături de pe Acasă, cantitatea apare cu roșu în fața produsului când e mai mare de 1.

## v24.17 — 2026-10-18 — Fără numele aplicației în ce primesc ceilalți; calendarul „Familia-ABL_Murar”

Frontend (`index.html`, `familie.js`, `pip.html`, `pip/pip-120.mp4`) și backend (`Familie.gs`). **Necesită deploy** pentru partea de server.

- Fiecare își poate denumi aplicația cum vrea, deci în ce ajunge la ceilalți nu mai apare „DIiH”, ci doar cine a trimis: evenimentele și reminderele din calendar au „Trimis de Bogdan” / „Reminder de la Andreea” (doar prenumele).
- Calendarul Google se numește **Familia-ABL_Murar** (un calendar creat deja cu numele vechi „DIiH Familie” e redenumit automat).
- Notificările programate folosesc titlul aplicației din profilul fiecăruia; textele generale nu mai conțin „DIiH”. Profilurile noi primesc implicit titlul „Familia”.
- Ecran pornit: textele și video-ul cu numărătoarea nu mai conțin numele aplicației.

## v24.16 — 2026-10-18 — Reminder: ora nu se mai decalează

Frontend (`index.html`) și backend (`_API.gs` + `Familie.gs`). **Necesită deploy** pentru partea de server.

- Cauza: reminderul („2026-10-18T20:00”) era scris în registru ca valoare obișnuită, iar Sheets îl transforma în dată în fusul orar al registrului; la citire era convertit în ora României, deci ora se putea decala. Acum se scrie ca text simplu, iar reminderele vechi salvate ca dată se citesc în fusul registrului.
- Aceeași protecție pentru tabelele noi `Remindere` (o oră singură „08:00” devenea o dată din 1899 cu minute ciudate) și `Notificari`.
- Notițe: sub câmpul de reminder apare clar ce s-a ales („⏰ mâine 21:15”, cu roșu dacă ora a trecut) și un buton ✕ pentru „fără reminder”. Pe iPhone, câmpul gol se completează singur cu ora curentă când îl atingi; acum se vede imediat.
- Calendar: ștergerea reminderului sau a notiței scoate și evenimentul din calendar; restaurarea notiței îl pune la loc.

## v24.15 — 2026-10-18 — Ecran pornit: video cu sunet (liniște), 1 oră și timp la alegere

- Fereastra plutitoare folosește acum un singur video de 2 ore (`pip/pip-120.mp4`) **cu pistă audio de liniște** și redat **fără mute**. Telefoanele nu tratau video-ul mut ca redare reală (pe 13 Pro Max și S24 ecranul se stingea); un video cu sunet e tratat ca YouTube.
- Butoane 5′ / 10′ / 30′ / **1h** / **⏱ la alegere**; video-ul pornește de la poziția care arată exact timpul ales, iar peste 2 ore se reia până la final. La fel în `pip.html` (Safari).
- Atenție: redarea cu sunet poate opri muzica pornită în altă aplicație.

## v24.14 — 2026-10-18 — Ecran pornit: pagină separată pentru iPhone (PiP din Safari)

- `pip.html` nou: numărătoarea 5/10/30 min ca video simplu, deschisă în Safari (din meniul ☀️ → „🍎 iPhone: deschide în Safari”). Pe iPhone, aplicația instalată pe ecranul principal nu permite fereastra plutitoare; în Safari merge prin ⧉ sau prin ecran complet + glisare în sus (cu „Pornește PiP automat” activ în Setări).
- În aplicație, pe iPhone se încearcă întâi API-ul WebKit pentru fereastra plutitoare.

## v24.13 — 2026-10-18 — Remindere programate pentru familie

Frontend (`familie.js`, `index.html`, `sw.js`) și backend (`Familie.gs` 24.13 + 4 reguli noi în `_API.gs`). **Necesită deploy** (împreună cu v24.9).

- Ecran nou **⏰ Remindere** (din 🔔 Notificări și sus în tabul Notițe), cu datele în tabul nou `Remindere` din registru.
- Reminder nou: ce, detalii, **pentru cine** (unul sau mai mulți membri), **1–6 ore pe zi**, repetare **o dată / zilnic / anumite zile (L–D) / lunar / anual**, dată de început și (opțional) de sfârșit; „📅 Trimite în calendarul lor” și „🔔 Notificare în aplicație”.
- În calendar: fiecare oră devine o serie de evenimente în „DIiH Familie”, cu destinatarii invitați. Editarea reface seria, Oprește o scoate din calendar, Activează o pune la loc.
- Lista arată pentru fiecare: a cui e, de la cine, programul, dacă e activ, dacă e în calendar. Filtre: toate / trimise de mine altora / pentru mine / pentru o anumită persoană; active / inactive. Doar cele inactive se pot șterge (și „Șterge inactivele”). Adminul gestionează tot, ceilalți doar ce au creat ei.
- Tot acolo apar și reminderele din notițe (o singură dată), ca să fie toate la un loc.
- Destinatarul primește notificare „⏰ X ți-a setat un reminder” în centru, iar la ora setată alertă pe telefon (dacă e bifat „în aplicație”).
- Reminderul din notițe: cheia alertei nu mai depinde de rowId (o notiță nouă putea suna de două ori după sincronizare).

## v24.12 — 2026-10-18 — Ecran pornit: varianta 2, fereastră plutitoare (experimental)

Doar frontend (`familie.js`, `pip/pip-5|10|30.mp4` noi, `index.html`, `sw.js`).

- În meniul butonului ☀️, sub varianta actuală (neschimbată), apare „⧉ Varianta 2 (experimental): fereastră plutitoare” cu 5′ / 10′ / 30′.
- Pornește un video mic cu numărătoarea roșie și îl mută în Picture-in-Picture, deci plutește peste Teams, browser sau orice altă aplicație. Cât rulează video-ul, telefonul de obicei nu stinge ecranul, iar Teams rămâne aplicația din față. Pornește în paralel și numărătoarea/blocarea obișnuită din aplicație.
- Dacă fereastra nu se deschide singură: „⧉ Mută peste aplicații” sau iconița PiP din colțul video-ului. Când se termină video-ul, se oprește tot; „⏹ Oprește” închide și fereastra.
- De testat pe Samsung (Chrome), iPhone XR și 13 Pro Max (Safari / aplicația instalată).

## v24.11 — 2026-10-18 — Sfinții zilei: variantă scurtă, post și dezlegări, widget per profil

Doar frontend (`familie.js`, `index.html`, `sw.js`).

- Cardul „Sfinții zilei” are variantă **Scurt** (implicit: sfântul principal + câți mai sunt, postul zilei, sărbătoarea) și **Detaliat** (toți sfinții, Apostol, Evanghelie, următoarea zi liberă). Butonul Scurt/Detaliat se ține minte per profil.
- **Post / dezlegări** calculate după rânduiala generală BOR: miercuri/vineri, cele 4 posturi mari (aspru, ulei și vin, pește, post negru în Vinerea Mare), zilele de post de peste an (5 ian, 29 aug, 14 sep), săptămânile fără post (Luminată, după Rusalii, Vameșului, perioada Crăciunului), Săptămâna brânzei, dezlegările de la marile sărbători.
- **Numărătoare**: până la următoarea zi de post și până la următorul post mare; în timpul unui post mare: ziua X din Y, câte zile mai sunt.
- Cardul e acum un widget ca celelalte („✝ Sfinții zilei & post”): se ascunde/mută din setările widgeturilor pe fiecare profil. La admin pornește activ și primul; la ceilalți pornește ascuns.
- Cumpărături: RIVO corectat în RIVUS (și produsele salvate cu „RIVO” apar la RIVUS).

## v24.10 — 2026-10-18 — Cumpărături: magazine predefinite și culori

Doar frontend (`index.html`, `sw.js`). Nu necesită deploy în Apps Script.

- Câmpul Magazin e acum dropdown, cu magazinele predefinite: Lidl, Auchan, Kaufland, MegaImage, Darina, Piață, VIVO, Iulius, RIVUS, Ikea, eMAG, Online, Oriunde, Brutărie, Hornbach, Dedeman, Brico. Apar și magazinele folosite deja în listă; „➕ Alt magazin…” adaugă unul nou. Același dropdown e și în widgetul de adăugare rapidă.
- Fiecare magazin are culoarea lui: chenar și bandă colorată pe secțiune, plus eticheta colorată în lista simplă. Secțiunile apar în ordinea listei de mai sus.
- Numele scrise diferit se recunosc („lidl”, „Piata” → Lidl, Piață).

## v24.9 — 2026-10-18 — Calendarul familiei, centru de notificări, ecran pornit, sfinții zilei, sincronizare fără pâlpâiri

Frontend (`index.html`, **`familie.js` nou**, `awake.mp4` nou, `sw.js`) și backend (`_API.gs` 24.9 + **`Familie.gs` nou**). **Necesită deploy** + rularea o dată a `familieInstaleaza()`.

- **Sincronizare Cumpărături/Notițe**: un produs/notiță adăugat(ă) sau șters(ă) nu mai dispare și reapare. Fiecare modificare rămâne „în așteptare” peste datele de pe server până o confirmă serverul (max. 3 min); după confirmare se face o sincronizare rapidă. Ștergerea la Cumpărături se face după ID (înainte „Suc” putea șterge „Suc de mere”).
- **Calendarul familiei (Familie.gs)**: calendar Google „DIiH Familie” al adminului; membrii sunt invitați, deci evenimentul apare singur în Google Calendar al fiecăruia (Samsung, iPhone cu cont Google, Windows). Se creează automat: reminderele din Notițe (inclusiv cele trimise de admin altcuiva), evenimentele trimise din 🔔 → „📅 Eveniment pentru familie”, sărbătorile legale (zile libere, cu roșu) pe anul curent și următor (trigger lunar).
- **Centru de notificări**: 🔔 în bara de sus, roșu cu număr când ai necitite; ecran dedicat cu „Citit tot”, filtru necitite, Accept/Ignoră la evenimente (Ignoră = scos din calendarul tău). Citit/necitit e pe server (tabul `Notificari`), deci la fel pe toate dispozitivele. Număr pe iconița aplicației unde sistemul permite (Badging API).
- **Pornire**: dacă ai notificări necitite, aplicația se deschide în centrul de notificări; altfel la Acasă. Dacă ieși sub 20 de minute, revii în același tab.
- **☀️ Ecran pornit**: buton rotund (dreapta jos): „Ține aplicația deschisă” fără limită sau 5/10/30/custom minute, cu countdown roșu sus pe centru. Wake Lock API, cu rezervă video mut pentru iPhone-uri mai vechi.
- **Sfinții zilei**: card pe Acasă, preluat de pe doxologia.ro/calendarul-zilei (cache 3 ore); fiecare sfânt se deschide cu conținutul extins, plus Apostolul și Evanghelia zilei. Marile sărbători (✝) cu roșu; zilele libere legale cu chenar roșu gros și banner „ZI LIBERĂ”; afișează și următoarea zi liberă.
- **Pomelnic**: cine nu e admin vede doar taburile cu conținut partajat; grupul Psaltirii (catisme) e doar la admin (și serverul nu-l mai trimite altora). Lista Bolnavi respectă partajarea.

## v24.8 — 2026-10-17 — Cumpărături: fără „(Bogdan Laptop Siemens)” la produsele altor utilizatori

Frontend (`index.html`, `sw.js`) și backend (`_API.gs` 24.8). Reparația principală e în frontend; backend-ul **necesită deploy** doar ca plasă de siguranță.

- Cauza: numele dispozitivului avea valoare implicită fixă („Bogdan S24 Ultra” pe Android, „Bogdan Laptop Siemens” în rest), indiferent cine e conectat. La adăugarea unui produs, aplicația trimitea acest nume ca `author`, iar serverul îl lipea de produs: „Suc (Bogdan Laptop Siemens)”. Așa apărea în listă și în notificări și la produsele Andreei.
- Numele dispozitivului se deduce acum din contul Google conectat (ex. „Andreea iPhone”, „Andreea Android”); dispozitivele lui Bogdan își păstrează numele vechi. Se aplică și la autorul activităților din Școală și la jurnalul de evenimente.
- `addCumparaturi` nu mai trimite `author`, iar serverul nu mai lipește autorul de numele produsului — cine a adăugat se vede din coloana Owner.
- Produsele deja salvate cu sufix (ex. „Suc (Bogdan Laptop Siemens)”) rămân așa în sheet; se corectează manual în `lista_cumparaturi` sau se bifează.

## v24.7 — 2026-10-16 — Adservio prin browser (sincronizare dintr-un marcaj)

Backend (`_API.gs` 24.7 + `Adservio.gs`) și frontend (`index.html`, `sw.js`). **Necesită deploy.**

- Adservio folosește verificare în doi pași (2FA) la login din afara unui dispozitiv de încredere, așa că login-ul automat din Apps Script nu e varianta potrivită. În schimb, datele se trimit din **sesiunea deja autentificată a părintelui**, printr-un marcaj (bookmarklet) rulat în browser.
- Marcajul citește, din sesiunea logată, absențele, calificativele și temele copilului și le trimite la `doPost` (`action=adservioPush`), autorizat cu `ADSERVIO_PUSH_KEY` din Proprietăți script. Nicio parolă pe server, 2FA neatins.
- `adservioHandlePush` scrie `Adservio_Absente` / `Adservio_Note` și îmbină temele în `Scoala_Teme` (ID `ADS-<id>`, sursa „adservio”). `aratamCheiaPush()` creează și afișează cheia o dată.
- Subtab **🏫 Adservio**: status, buton „Reîmprospătează”, absențe (motivate/nemotivate) și calificative pe materii; temele apar în 📚 Teme cu eticheta „Adservio”.
- Login-ul automat server-side (`adservioSync`, triggere) rămâne în `Adservio.gs` pentru referință, dar nu mai e calea recomandată.

## v24.6 — 2026-10-16 — Sincronizare automată Adservio

Frontend (`index.html`, `sw.js`) și backend (`_API.gs` 24.6 + fișier nou **`Adservio.gs`**). **Necesită deploy** și configurare unică.

- `Adservio.gs` se loghează în Adservio (`POST /api/v2/auth`) cu datele din **Proprietăți script** (`ADSERVIO_USER`, `ADSERVIO_PASS`) — niciodată în sheet sau în aplicație.
- Aduce, pentru fiecare copil al contului de părinte: **absențele** (`/api/v2/absente`), **calificativele/notele** (`/api/v2/elevi/repartizare?cuNote=1`; 10/8/6/4 → FB/B/S/I) și **temele** (`/api/v2/teme`, doar din anul școlar curent).
- Absențele și notele se rescriu la fiecare sincronizare în tab-urile `Adservio_Absente` și `Adservio_Note`. Temele intră în `Scoala_Teme` cu ID `ADS-<id>` și sursa `adservio`; o temă bifată „Gata” în aplicație rămâne bifată, iar una predată în Adservio devine „Gata”.
- Trigger zilnic la **07:00 și 16:00** (`instaleazaSyncAdservio()`, rulat o dată). `testeazaAdservio()` verifică configurarea fără programare.
- Școală → **🏫 Adservio**: ultima sincronizare (și ultima eroare), buton „Sincronizează acum”, absențe (motivate/nemotivate) și calificative pe materii. Temele Adservio apar în 📚 Teme cu eticheta „Adservio”.
- Acțiuni noi: `getAdservioData` (vizualizare Școală), `adservioSyncNow` (editare Școală). Rezultatul sincronizării se notează în `LOG_app` și în Setari (`adservio_ultim`, `adservio_eroare`).

## v24.5 — 2026-10-16 — Școală: subtab Teme + acces Adservio

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`, versiunea 24.5). **Necesită deploy** (copiere cod în Apps Script + implementare nouă).

- Tab-ul Școală are acum trei subtab-uri: **📅 Activități** (ecranul de până acum, neschimbat), **📚 Teme** și **🏫 Adservio**.
- **Teme**: copil, materie (cu listă de materii uzuale + cele folosite deja), ce temă este, data primirii și termenul. Butoane rapide de termen: mâine, poimâine, săptămâna viitoare.
- Lista e grupată după termen: întârziate, de predat azi, pentru mâine, următoarele 7 zile, mai târziu, fără termen; filtre pe copil, materie și status (de făcut / gata / toate). Bifare „gata” cu data, editare, ștergere cu confirmare.
- Insigna de pe subtab și widget-ul Școală din „Astăzi” arată temele pentru azi/mâine și pe cele întârziate.
- Datele se salvează în tab-ul nou **`Scoala_Teme`** din sheet (creat automat la prima temă). Acțiuni noi `saveSchoolTema` / `deleteSchoolTema`, cu drept „edit” pe modulul Școală; temele intră în sincronizare (`schoolTeme`) doar pentru profilurile care văd Școala.
- **Adservio**: deocamdată buton de deschidere a site-ului. Importul absențelor/notelor urmează după ce avem structura paginilor.

## v24.4 — 2026-10-16 — Copii de siguranță săptămânale ale registrului

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`, versiunea 24.4). **Necesită deploy** și o rulare unică a `instaleazaBackupSaptamanal()`.

- În fiecare **duminică la 03:00** (ora României), Apps Script face o copie a întregului sheet în Drive, în `DIiH_App_Fisiere/Backup`, cu numele `DIiH_Backup_<data>_<ora>`.
- Copia e un **fișier nou**. Sheet-ul original doar se citește, nu se modifică.
- Se păstrează **ultimele 8 copii**. Cele mai vechi ajung în Coșul Drive, de unde se pot recupera 30 de zile.
- **Admin → 💾 Copii de siguranță**: dacă programarea e pornită, lista copiilor cu link de deschidere și butonul „Fă o copie acum”. Acțiunile `adminBackupStatus` / `adminBackupNow` sunt doar pentru admin.
- Copiile nu pot fi citite prin `getDriveImage` (sunt într-un subfolder, nu direct în folderul aplicației).
- Fiecare copie (sau eroare) se notează în `LOG_app`; data ultimei copii se păstrează în Setari (`backup_ultim`).
- `instaleazaBackupSaptamanal()` atinge doar triggerul său; triggerele existente (Pomelnic, Psaltire) rămân neschimbate.

## v24.3 — 2026-10-16 — Raport Școală pe perioadă

Doar frontend (`index.html`, `sw.js`). Backend neschimbat (rămâne 24.1), nu e nevoie de deploy.

Butonul „📊 Raport Detaliat pe Perioadă” din Școală deschide acum raportul (înainte afișa „în lucru”).

- **Perioadă**: luna aceasta, luna trecută, ultimele 30 de zile, **anul școlar** (1 sept – 31 aug), anul calendaristic sau un interval ales (gol = toate datele).
- **Totaluri**: ore, sumă totală, achitat, restanță. Activitățile „Fără plată” și „Abonament” contează la achitat, ca în sumarul din calendar.
- **Pe copil** și **pe instituție**: activități, ore, total, restanță.
- **Grafic lunar**: bare cu suma pe fiecare lună, achitat (verde) și neachitat (portocaliu). Include și lunile fără activități.
- **Restanțe**: activitățile neachitate, ordonate după termenul de plată; cele cu termen depășit sunt marcate.
- **Export CSV** (se deschide direct în Excel: separator „;”, virgulă zecimală, diacritice) cu toate activitățile perioadei și rândul de total.
- **PDF / Tipărire**: raport pe fundal alb (totaluri, tabele, grafic, restanțe, lista activităților), salvabil ca PDF din dialogul de tipărire.
- Activitățile generate automat de versiunile vechi pentru Săptămâna Verde/Altfel nu intră în raport.

## v24.2 — 2026-10-16 — Calendar școlar: săptămâni speciale ca marcaje, alerte, verificare

Doar frontend (`index.html`, `sw.js`). Backend neschimbat (rămâne 24.1), nu e nevoie de deploy.

### Săptămâna Verde și Săptămâna Altfel
- Apar ca **fundal colorat** în calendar (lună și săptămână), cu iconiță 🌿 / 🎨. Nu mai sunt activități: nu blochează ziua și nu intră în sumarul de ore și sume.
- „Salvează” păstrează doar intervalele în Setari (`SaptamanaVerde_<an>`, `SaptamanaAltfel_<an>`). Se verifică ordinea datelor și apartenența la anul școlar. Câmpurile goale înseamnă „neanunțată”.
- **Curățare**: activitățile generate de versiunile vechi (ID `SAPTVERDE-`/`SAPTALTFEL-`, cu data decalată cu o zi și contorizate cu 1 oră/zi) sunt ascunse imediat. Adminul le poate șterge definitiv din 🗓️ Calendar → „🧹 Șterge activitățile generate automat”, cu confirmare.

### Alerte și verificare
- Casetă nouă deasupra calendarului: săptămână specială **în desfășurare** sau care **începe în următoarele 21 de zile** (apare și în widgetul Școală de pe ecranul Astăzi). Pentru anul școlar curent, săptămânile nesetate apar ca „neanunțată încă”.
- **🔎 Verificare**: suprapuneri orare pe același copil, activități dublate, ore inversate, dată invalidă. Activitățile programate în săptămânile speciale apar separat, „de confirmat”. Atingerea unui rând deschide ziua respectivă.

### Corecturi
- **Data locală peste tot**: 19 locuri foloseau data UTC (`toISOString`), deci între 00:00 și 03:00 „azi” era ziua de ieri (Rânduială, Școală, widgeturi, filtre).
- Opțiunile de admin din calendarul școlar (încărcare, date speciale, marcare luni) depind acum de **rolul din cont**, nu de numele utilizatorului.
- Scos textul rătăcit despre iconiță din fereastra calendarului.

## v24.1 — 2026-10-16 — Scriptura per profil, plan de citire sincronizat cu progresul

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`, versiunea 24.1).

### Progres per profil, în cloud
- Tab nou **`ProgresScriptura`** (creat automat), cu un rând per cont: capitolele citite (format compact), modelul de citire activ, numărul lecturii, data începerii și istoricul lecturilor.
- Progresul e același pe toate dispozitivele unui cont și separat între conturi. Înainte stătea doar în browser, iar bifele modelului și modelul activ erau comune tuturor.
- **Migrare automată**: la prima sincronizare, adminul își mută progresul existent (capitolele din browser plus pozițiile bifate în vechea coloană comună `Bifat`). Celelalte profiluri încep de la zero.

### Plan de citire ↔ progres
- O poziție din model se **bifează singură** când toate capitolele cărților ei sunt citite, **în toate modelele**, și se debifează dacă un capitol devine necitit. Nu mai bifezi în două locuri.
- Bifarea unei poziții marchează citite capitolele ei. **Debifarea cere confirmare**, pentru că marchează capitolele necitite.
- **„Următorul capitol”** urmează ordinea modelului activ. După ce modelul e gata, continuă cu restul canonului.

### Lecturi
- Sub progres apare „Lectura nr. N · începută pe …”. Când tot modelul activ e citit, apare **„🎉 Lectura nr. N încheiată”**, cu butonul **„Începe o nouă lectură”**: lectura curentă intră în istoric, iar capitolele se golesc.
- „Lecturi anterioare” arată istoricul (model, perioadă, motiv).
- **Admin → Profile**: „📖 Resetează Scriptura” pentru orice profil (progresul se păstrează ca o copie) și „↩ Restaurează Scriptura” (revine la ultima copie). Se păstrează ultimele 5 copii complete.

### Diverse
- Fereastra de confirmare are acum butonul potrivit acțiunii („Debifează”, „Începe lectura”, „Deconectează” etc.), nu mereu „Șterge”.

## v24.0.3 — 2026-10-16 — Cumpărături private pe server, adăugare rapidă din widgeturi

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`, versiunea 24.0.3).

### Cumpărături
- **„Nu partaja” e acum privat pe server**: un produs marcat așa ajunge doar la cel care l-a adăugat. Înainte, serverul îl trimitea tuturor și doar aplicația îl ascundea.
- Proprietarul unui produs nou e întotdeauna contul Google conectat (coloana `Owner` primește emailul). La produsele vechi, cu un nume în `Owner`, se potrivește numele profilului.
- Nimeni nu poate șterge produsele private ale altcuiva, nici prin „golește magazinul”.
- Notificarea „X a adăugat pe listă” folosește numele real al celui care a adăugat, în locul numelor Bogdan/Andreea scrise în cod, și nu mai apare pentru produsele adăugate de tine.

### Widgeturi pe Astăzi
- **Cumpărături**: rând de adăugare rapidă (Enter sau „+”), cu magazinul implicit **„Oriunde”** sau oricare dintre magazinele deja din listă. Widgetul arată ultimele 3 produse adăugate.
- **Notițe & remindere**: câmp de **oră** lângă notița rapidă. Reminderul se pune azi la ora aleasă sau mâine, dacă ora a trecut deja.

## v24.0.2 — 2026-10-16 — Notițe per profil, remindere, widget nou

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`, versiunea 24.0.2).

### Notițe per profil
- Fiecare profil vede **doar notițele lui**. Filtrarea se face pe server, deci nici datele nu pleacă spre alții.
- Coloane noi în `Notite` (create automat): `Proprietar` (emailul profilului), `CreatDe`, `Reminder`.
- Notițele vechi, fără proprietar, aparțin profilului cu numele din coloana „User” (ex. „Andreea Murar”). Cele fără user aparțin adminului.
- **Adminul poate scrie notițe pentru oricine**, din câmpul „Pentru” al formularului, opțional cu reminder. În lista lui apar cu eticheta „Pentru X”, iar la destinatar cu „De la X”. Ceilalți pot scrie doar pentru ei.
- Editarea și ștergerea sunt permise doar pe notițele proprii sau pe cele scrise de tine.

### Remindere
- Câmp nou „⏰ Reminder” (dată și oră) la fiecare notiță. Notificarea vine doar proprietarului, o singură dată, în primele 2 ore după ora setată, cât timp aplicația e deschisă.

### Widgetul „Notițe & remindere” (Astăzi)
- Arată reminderele apropiate (cele trecute în roșu), apoi ultimele notițe proprii, plus câmpul **„Notiță rapidă”** (Enter salvează). Insigna arată câte remindere sunt azi și câte notițe ai.
- Înainte afișa cea mai veche notiță din tot sheet-ul, nefiltrată pe profil.

### Corectat
- **Profilurile non-admin nu puteau salva sau edita notițe din v23.3**: aplicația trimitea `addGand`/`updateGand`, acțiuni care lipseau din regulile serverului. Notița apărea doar local și se pierdea la sincronizare.

## v24.0.1 — 2026-10-16 — Notificări per profil, Setări restrânse, registrul doar pentru admin

Frontend (`index.html`, `sw.js`) și backend (`_API.gs`, versiunea 24.0.1).

### Notificări
- **Configurația e per profil**: se salvează în cheia `notif_cfg_<email>` din Setari și fiecare cont primește doar configurația lui. Înainte, o singură configurație comună se aplica pe toate dispozitivele, iar Andreea primea alertele adminului. Adminul preia o singură dată vechea configurație comună.
- Oricine își poate salva propriile notificări, chiar fără „Setări: edit”.
- **Notificări doar din modulele permise**: Psaltire (psaltire), aniversări, pomeniri și notificarea individuală (pomelnic), Școală (scoala). Secțiunile fără acces nu mai apar în pagina Notificări și nu se mai declanșează.
- **Data locală în loc de UTC**: între 00:00 și 03:00, lista „deja trimise azi” și activitățile școlare ale zilei se calculau pe ziua anterioară.
- Configurația și istoricul notificărilor se golesc la schimbarea contului pe dispozitiv.

### Setări
- Linkul și ID-ul **registrului Google Sheets** se arată doar adminului.
- Profilurile fără „Setări: edit” văd din Setări doar contul Google, versiunea, instalarea și curățarea cache-ului. Personalizarea (poză, titlu, logo, iconiță, meniu, consola de diagnostic) și pagina „Widget” sunt ascunse.

### Corectat
- Salvarea unui profil din Admin nu mai eșuează complet dacă urcarea pozei sau a iconiței pică. Celelalte câmpuri se salvează, iar mesajul spune ce imagine nu a mers.
- `autorizeazaToatePermisiunile()` cere acum și **scrierea** în Drive (actualizează descrierea folderului aplicației). Înainte, cerea doar citirea, iar încărcarea iconiței/pozei dădea „You do not have permission to call DriveApp.createFolder”.

## v24.0 — 2026-10-16 — O singură aplicație, personalizare per profil

Frontend (`index.html`, `andreea.html`, `sw.js`) și backend (`_API.gs`, versiunea 24.0). Push pe GitHub înainte de deploy.

### O singură aplicație
- `andreea.html` nu mai e o copie separată a aplicației: doar redirecționează spre `index.html`. Aplicația Andreei, deja instalată, se deschide în continuare; ce vede depinde acum de contul ei Google.
- **Eliminată partajarea prin link cu cod secret** (`?share=`), cu panoul „Admin — Partajare Acces”, ecranul „Astăzi” partajat, alegerea widgeturilor pentru familie și `manifest-shared.json` / `manifest-shared-casa.json`. Accesul se dă acum doar din Admin → Profile și acces.
- Ce era util din partajare a rămas: profilul Andreei vede în Pomelnic doar persoanele bifate „Pomelnic Andreea” (Col D).

### Personalizare per profil, aceeași pe toate dispozitivele
- Titlul, logo-ul, widgeturile de pe Astăzi, meniul de jos, poza de profil și iconița fiecărui profil se păstrează în tabul **Profile** (coloanele Titlu, Logo, Widgeturi, Meniu, PozaFileId, IconaFileId). Pozele și iconițele sunt în Drive (`DIiH_App_Fisiere`). Se aplică la fiecare sincronizare pe orice dispozitiv.
- **Adminul** poate schimba oricui, din Admin → Profile → Editează: titlu, logo, meniu, widgeturi, poză, iconiță.
- Ceilalți își pot schimba singuri personalizarea doar dacă au **Setări: vede și editează**. Altfel, butoanele respective spun „Ai doar drept de vizualizare la Setări”.
- Backend: acțiune nouă `authSaveMyProfile`, doar pentru câmpurile de personalizare și doar pe propriul profil. Rolul și permisiunile le schimbă numai adminul.
- Înainte, titlul, logo-ul și iconița se citeau dintr-o setare globală, comună tuturor, care suprascria profilul fiecăruia.

### Iconița pe laptop (fără fundal negru)
- Manifestul generat dinamic folosește adrese absolute și iconițe PNG transparente, plus o variantă „maskable”. Înainte, căile relative nu se rezolvau dintr-un manifest `blob:`, iar Chrome pe laptop punea o iconiță generată de el, pe fundal negru.
- Iconițele încărcate se centrează automat pe un pătrat transparent. Pentru efect pe un dispozitiv deja instalat: dezinstalare și reinstalare.

### Securitate
- Serverul nu mai trimite aplicației vechile chei `user_profiles_json` (cu poze base64) și `sharing_config_json`, care ajungeau la orice cont conectat, inclusiv la profilurile cu acces restrâns.

## v23.3 — 2026-10-16 — Doar conectare Google, restricții complete

Frontend (`index.html`, `andreea.html`, `sw.js`) și backend (`_API.gs`, versiunea 23.3). **Ordinea de publicare: întâi push pe GitHub, apoi deploy în Apps Script.**

### Securitate
- **Tokenul vechi al API-ului și parolele profilurilor au fost scoase din cod.** Serverul acceptă doar sesiuni Google (modul e permanent „strict”). Tokenul vechi, rămas în istoricul public al repo-ului, nu mai deschide nimic.
- `DIiH.xlsx` (export local cu date personale) nu mai e urmărit în git și e adăugat în `.gitignore`. Fișierul rămâne pe Drive.
- La orice conectare sau deconectare Google, datele din sheet păstrate local se golesc și aplicația se reîncarcă. Pe un dispozitiv comun nu mai rămân vizibile datele contului anterior.

### Restricții
- Se ascund și butoanele Psaltire, Note Biblia și Gânduri din „Mai multe”, pentru profilurile fără acces.
- **Dreptul „doar vede” e respectat și în aplicație**: adăugarea, editarea, ștergerea și bifele dintr-un modul fără „edit” sunt blocate, cu mesajul „Ai doar drept de vizualizare la …”. Înainte, modificarea apărea local, dar serverul o refuza.

### Schimbat
- Fereastra de autentificare are doar „Sign in with Google” și codul de asociere. Butonul „Treci pe Andreea” devine „Schimbă contul”, iar „Deconectare” deconectează contul Google.
- Fără sesiune Google validă, aplicația cere conectarea în loc să rămână fără date.
- Butonul „Raport Detaliat pe Perioadă” din Școală afișează că raportul e în lucru (înainte nu făcea nimic, pentru că funcția lui lipsea).

### De știut
- Linkurile vechi de partajare cu cod secret nu mai funcționează (foloseau tokenul). Se elimină complet în v24.0.

## v23.2 — 2026-10-15 — Conectare cu Google (aplicație)

Doar `index.html`, `andreea.html`, `sw.js`. Backend-ul rămâne v23.1, deci nu e nevoie de deploy în Apps Script.

### Adăugat
- **Conectare cu Google**: butonul oficial Google apare în fereastra de autentificare și în Setări → Cont Google. Serverul verifică login-ul și deschide o sesiune de 30 de zile pe dispozitiv. Caseta arată emailul, rolul și data expirării, plus butonul „Deconectare Google”.
- **Conectare cu cod de asociere**: pentru dispozitivele unde login-ul Google nu merge (ex. cont de copil cu restricții Family Link, aplicație instalată pe iPhone). Codul îl generează adminul.
- **Admin → Profile și acces**: lista profilurilor (rol, activ, sesiuni active), adăugare și editare (email, nume, rol admin/membru/copil, activ, acces pe fiecare modul: implicit după rol / fără acces / doar vede / vede și editează), generare cod de asociere, închiderea tuturor sesiunilor unui profil, afișarea modului (tranziție/strict).
- **Meniul și widgeturile** modulelor fără acces se ascund pentru profilurile non-admin. Datele lor oricum nu mai pleacă din server.
- Profilul și permisiunile se reîmprospătează la fiecare sincronizare. Dacă sesiunea expiră sau e închisă de admin, aplicația o șterge și cere reconectarea.
- Profilurile noi (ex. Luca) primesc automat un utilizator local separat, cu propriile setări. Numele din antet se ia din profil.

### Tranziție
- Fiecare cerere trimite acum și sesiunea Google, și tokenul vechi. Parola veche mai funcționează până la v23.3.

## v23.1 — 2026-10-15 — Autentificare (backend)

Doar backend (`_API.gs`); aplicația funcționează exact ca înainte, prin modul de tranziție.

### Adăugat
- **Login cu Google verificat pe server**: acțiunea `authGoogle` verifică la Google ID token-ul (client OAuth DIiH, email confirmat) și emite o sesiune de 30 de zile. În tabul `Sesiuni` se păstrează doar hash-ul tokenului.
- **Tab nou `Profile`** (creat automat): `Email, Nume, Rol, Activ, Permisiuni, Widgeturi, Meniu, Titlu, Logo, PozaFileId, IconaFileId, ActualizatLa`. Roluri: admin / membru / copil. Permisiuni pe modul: none / view / edit (pomelnic, scoala, psaltire, notite, cumparaturi, inventar, gandul, scriptura, biblia360, setari).
- **Primul admin fără email în cod**: dacă `Profile` e gol, proprietarul scriptului devine admin la primul login Google.
- **Verificare la fiecare cerere**: acțiunile cer dreptul pe modulul lor; acțiunile necunoscute cer admin; sincronizarea nu mai trimite modulele fără drept de vizualizare.
- **Administrare** (doar admin): `authListProfiles`, `authSaveProfile`, `authRevokeSessions`, `authCreatePairCode` (cod de asociere de 8 caractere, valabil 15 minute, pentru dispozitive fără login Google), `authSetMode`.
- **Mod tranziție / strict** (cheia `auth_mode` din `Setari`): în tranziție tokenul vechi mai funcționează; modul strict se poate porni doar dintr-o sesiune Google de admin. Cheile `auth_*` nu se mai pot scrie prin `setSettingRaw`.
- Login-urile, refuzurile și modificările de profil se scriu în `LOG_app`.

### Corectat (securitate)
- `getDriveImage` putea citi orice fișier din Drive-ul proprietarului, dacă i se știa ID-ul. Acum citește doar fișierele din folderul aplicației (`DIiH_App_Fisiere`).

## v23.0 — 2026-10-14

Actualizare majoră: structuri noi de date (tab ModelCitire, tab GandulZilei, coloane noi în Scoala_Activitati), stocare de imagini în Google Drive, și o serie de corecturi și completări cerute pe modulele existente. Nu s-a modificat, șters sau redenumit nicio dată existentă — toate modificările pe Sheet sunt adăugări idempotente (verifică dacă lipsesc, apoi le creează).

### Fișiere modificate
- `index.html`, `andreea.html` (frontend, profilurile Bogdan/Andreea)
- `_API.gs_cod_din_skript.google.com.txt` (backend — de aplicat manual în script.google.com)
- `manifest.json`, `manifest-andreea.json`, `manifest-shared.json`, `manifest-shared-casa.json`
- `icons/` — PNG-uri noi generate (vezi mai jos)

### Adăugat
- **Tab nou `ModelCitire`** — plan de citire a Scripturii pe modele, cu 3 modele pre-populate: „Pr. Nicolae Dima (propunere video)” (42 de poziții), „Ordinea canonică Anania” (80 de poziții, câte o carte), „Test” (3 poziții, inactiv). Bifarea unei poziții marchează automat (write-through) toate capitolele cărților acelei poziții în evidența existentă de lectură, și se reflectă ca indicator pe fiecare carte din vizualizarea canonică (uniune model + canonic).
- **Tab nou `GandulZilei`** — sursă cloud pentru widgetul „Gândul Zilei” (înainte funcționa doar cu un array local, din cauza unui bug de randare care îl ținea complet gol). Suportă adăugare, editare și dezactivare din aplicație, fără ștergere de rânduri; array-ul local hardcodat rămâne fallback dacă sheet-ul nu răspunde, și e folosit o singură dată pentru populare inițială a tab-ului.
- **Coloane noi `Data_Achitat` și `Comentariu_Plata`** în `Scoala_Activitati` — completate automat când o activitate devine „Achitat”; golirea lor la revenirea pe neachitat cere confirmare și se loghează în tabul nou `LOG_app`.
- **Coloane `Sters`/`DataStergere`** adăugate idempotent (auto-create la prima utilizare) pe `Notite`/`Ganduri` și pe `noteBIBLIA_Anania`, pentru ștergere soft cu fereastră de anulare.
- **Stocare de imagini în Google Drive** (`DIiH_App_Fisiere`) — infrastructură nouă (`doPost` pentru încărcare, acțiunea `getDriveImage` pentru citire), folosită de calendarul școlar și de iconițele custom. ID-ul fișierului se păstrează în Setari; nicio imagine nu se mai salvează în celule.
- **Calendarul anului școlar de la inspectorat** (tab Școală) — încărcare de poză per an școlar (doar Bogdan/administrator), vizualizare full-screen cu zoom (pinch/roată) și pan, salt pe lună pe baza unor puncte marcate manual o singură dată. Date speciale anuale (Săptămâna Verde, Săptămâna Altfel) — formular dedicat care generează automat activități „fără plată” pe fiecare zi din interval, vizibile direct în calendarul lunii.
- **Sumar financiar Școală** extins: Luna trecută, Ultimele 30 de zile, interval personalizat; plus total achitat, număr de activități, și defalcare pe copil și pe tip de activitate.
- **Bifă nouă „Pomelnicul zilei”** în calendarul de rânduială, separată de bifa existentă „Pomelnic” (complet) — nu se combină.
- **Lista de cumpărături** — linkurile din text devin clickabile (etichetă = domeniul, URL complet în tooltip), cu reparare de layout pentru linkuri foarte lungi.
- **Notițe** — ștergere cu confirmare obligatorie, selecție multiplă cu „Șterge selectate (N)”, ștergere soft cu anulare.
- **Note Biblia (registru nou, Mai multe → Note Biblia)** — căutare după carte/capitol/verset/text, ștergere cu confirmare și anulare. Trimiterile între note au fost adăugate pe 2026-10-15 (vezi mai jos).
- **Iconiță aplicație personalizată per profil** (Setări) — încărcare imagine locală, redimensionare automată la 512×512, salvare în Drive, revenire la sigiliul implicit. Manifestul PWA se generează acum dinamic (Blob) cu numele și iconița profilului activ.
- **Logo (emoji) din antet** — buton „Revino la implicit” per profil.
- **Iconițe PNG noi** pentru manifest/apple-touch-icon, generate din sigiliul existent (neatins) și din iconița inimii Andreei: `icons/app-192.png`, `icons/app-512.png`, `icons/app-512-maskable.png`, `icons/apple-touch-180.png`, `icons/icon-heart-apple-180.png`, `icons/icon-heart-ekg-maskable.png`, `icons/icon-family-home-maskable.png`.
- **Tab nou Info** (Mai multe → Info) — ce este aplicația, funcții pe modul, instrucțiuni de utilizare, instalare, schimbare iconiță/logo, date și confidențialitate, versiune.

### Corectat
- Widgetul „Gândul Zilei” nu se actualiza niciodată — funcția de randare căuta elemente DOM cu ID-uri inexistente.
- Un `localStorage.setItem` fără protecție pentru Note Anania / Biblia 360 (seturi mari de date) putea arunca `QuotaExceededError` și oprea silențios restul sincronizării (widgete, programul zilei etc. rămâneau neactualizate după fiecare sincronizare completă).
- Sumarul financiar Școală folosea `todayStr` fără să-l mai declare după refactorizarea filtrului de perioadă.

### Setări noi (chei în tab-ul `Setari`, scrise prin acțiunea generică `setSettingRaw`/citite prin `getSettingsRaw`)
- `drive_folder_id` — ID-ul folderului Drive al aplicației (creat automat la prima încărcare de fișier).
- `ModelCitireActiv` — ID-ul modelului de citire selectat.
- `CalendarScolar_<an>` — ID fișier Drive al calendarului anual (ex. `CalendarScolar_2026-2027`).
- `CalendarScolarPuncte_<an>` — poziții (procente x/y) ale punctelor de start pentru fiecare lună.
- `SaptamanaVerde_<an>` / `SaptamanaAltfel_<an>` — intervalul de date (format `start_end`).
- `IconaApp_<profil>` — ID fișier Drive al iconiței custom per profil.

### Completări 2026-10-15
- **Note Biblia — editare**: fiecare notă se poate edita direct în registru (✏️); salvarea scrie în sheet (`updateNoteAnania`) și completează `DataModificare`.
- **Coloana J „Capitol # / #”** din `noteBIBLIA_Anania` se citește acum din sheet și se afișează în widget, în Nota Zilei și în registru (ex. „Capitol 3/17”), separat de marcajul notei.
- **Note Biblia — trimiteri între note**: trimiterile din Nota de subsol (col. H), de forma „vezi Fc 3, 2”, „vezi nota de la 5, 22” (aceeași carte) sau „vezi v. 5” (același capitol), devin link-uri care deschid nota-țintă, găsită după Carte (col. B), Capitol (col. C) și Verset (col. D). Căutarea acceptă „Fc 3, 2”, „Facerea 3:2”, „1 Rg 2”, „Iș 3, 13-15” și arată nota-țintă plus „Note care trimit către …”. Filtru nou „Doar notele care au trimiteri”, buton „← Înapoi” după salt. Cheia se calculează în memorie; nu s-a adăugat nicio coloană. Trimiterile spre cărți care nu sunt în colecție (ex. Mt, In, Rm) se recunosc, dar nu devin link.
- **Versiune actualizată peste tot la v23.0**: textul „Versiune Curentă” din Setări, cache-ul `sw.js` (`diih-cache-v23`), antetul backend-ului. Backend-ul trimite acum `backendVersion` la sincronizare, iar Setări afișează „Backend (Apps Script): v23.0 ✅” sau avertizează dacă rulează încă versiunea veche.
- **Numele aplicației Andreea** → „ABL - Andreea” (short_name „ABL”) în manifest, titlu și `APP_USERS`.

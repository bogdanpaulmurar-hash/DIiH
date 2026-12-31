# DIiH — note pentru Claude

Reguli generale (v1.1; textul complet: repo `dev-framework`, GLOBAL_RULES.md):
- Răspunde în română, scurt; rezultatul primul; spune ce nu ai putut verifica.
- Lucrează în etape mici: citește doar ce trebuie (caută, apoi deschide porțiunea), scrie doar funcțiile modificate, plan de 3–5 rânduri înainte de schimbări mari.
- După fiecare etapă rulează testele proiectului și notează în CHANGELOG.md.
- Parolele și cheile stau în keyring sau variabile de mediu; documentația vizibilă omite numele angajatorului, e-mailurile de firmă, ID-urile și numerele interne.
- Aplicații Windows: Python cu `pythonw`, tray, fără `.exe`; respectă DevPilot (`DEVPILOT_MANAGED`, `DEVPILOT_SUPPRESS`).
- Git: GitHub e sursa de adevăr; un singur laptop o dată; commit și push înainte de schimbarea laptopului; lasă Drive să termine sincronizarea.

Aplicația familiei (PWA): Astăzi, Pomelnic, Calendar, Notițe, Cumpărături, Scriptură, Nota zilei, Școală/Adservio, remindere, „Ecran pornit”. Frontend static + backend Google Apps Script cu date în Google Sheets.

## Unde e codul
- `index.html` (~12.000 de rânduri) — toată interfața și logica. **Nu-l citi întreg.** Caută:
  - tab-urile: `<section id="tab-` (today, pomelnic, calendar, notite, cumparaturi, scriptura, notazilei, more);
  - modulele: `// ======` (ex. ADSERVIO, ȘCOALĂ → SUBTAB-URI + TEME, NOTIȚE PER PROFIL, CALENDARUL ANULUI ȘCOLAR);
  - apoi deschide doar porțiunea găsită.
- `concordante.js` — datele modelului de citire „Cronologic-paralel cu concordanțe” (poziții, referințe, sursă, nivel); id-urile referințelor nu se reordonează
- `plan-citire.js` — planurile pe zile 2027–2028 (GENERAT: `python3 tools/plan/genereaza.py`; sursele în `tools/plan/`)
- `familie.js` (remindere/familie, Ecran pornit), `adservio-marcaj.js`, `sw.js` (service worker), `manifest*.json`, `icons/`
- `stil.css` — GENERAT din clasele Tailwind folosite în pagină + `tools/css/tema.css`. **După orice clasă nouă în HTML/JS rulează `bash tools/css/construieste.sh`** (altfel clasa nu are efect); `… verifica` spune dacă e la zi. Fonturile sunt în `fonts/`. Nu se mai folosește CDN-ul Tailwind. Butoane noi: `b-pri` (acțiunea principală), `b-sec` (secundară), `b-per` (ștergere); selectat = `bg-cyan-900 text-cyan-200`
- `apk.js` — puntea cu aplicația Android (activă doar dacă există `window.DIiHAndroid`): plan de notificări, conținut widgeturi, acțiuni din widgeturi rulate prin funcțiile paginii
- `android/` — aplicația Android (Kotlin, WebView pe pagina live). Versiunea APK (`versionName` în `android/app/build.gradle.kts`) se schimbă DOAR la modificări native; build local cu SDK, semnat cu cheia din fișierele private ale proiectului (nu din repo), publicat în `apk/` (APK + `apk/latest.json`, citit de aplicație pentru actualizare)
- Backend Apps Script, copiat din script.google.com: `_API.gs…txt` (`doGet`/`doPost`, rutare), `_Familie.gs…txt`, `_Adservio.gs…txt`, `_Cod.gs…txt`, `_Psaltire.gs…txt`

## Versiune și livrare
- La fiecare schimbare: `APP_VERSION` din `index.html` + `CACHE_NAME` din `sw.js` (aceeași versiune) + intrare nouă în `CHANGELOG.md`.
- `sw.js` servește aplicația din cache și verifică serverul în spate; un fișier nou al aplicației se adaugă în `ASSETS` (sw.js) și în `APP_SHELL_FILES` (index.html). Sincronizările redesenează doar ce s-a schimbat (`ch.*` în `fetchDataFromSheet`/`fetchLiveData`): o listă nouă trebuie să aibă steagul ei.
- În CHANGELOG scrie mereu dacă e „doar frontend” sau dacă trebuie **deploy în Apps Script** (și ce fișier `.gs` s-a schimbat).
- Modificările de backend se fac în fișierele `_*.gs…txt`; utilizatorul le copiază în Apps Script și face deploy (adesea de pe telefon), deci spune-i exact ce fișier și ce funcție.
- Verificarea se face pe telefon: Samsung (Android), iPhone XR, iPhone 13 Pro Max.

## Reguli
- Utilizatori: admin (Bogdan), Andreea, Luca — fiecare cu login Google și setări per profil.
- Fiecare membru își poate redenumi aplicația. Ce primesc ceilalți (evenimente, remindere, notificări) **nu** conține „DIiH”, doar prenumele expeditorului. Calendarul comun: „Familia-ABL_Murar”.
- Datele Adservio vin din sincronizarea din Apps Script (butonul „Actualizează din Adservio”, triggere 07:00/16:00; codul 2FA se scrie o dată în aplicație, dispozitivul de încredere stă în `ADSERVIO_TFA_COOKIES`). Marcajul din browser e doar rezervă.
- Școală → Șabloane (v24.59): foi `Scoala_Sabloane` (profile + șabloane) și `Scoala_Tarife` (preț + „valabil de la”). Activitățile își păstrează tariful salvat; tariful nou se alege după data activității, nu se recalculează trecutul. Legătura e `templateId` în JSON-ul din `RemindereJson`.
- Scrierile în `Scoala_Activitati` trec prin coada `schoolEnqueueSave`/`schoolEnqueueDelete` (pe rând) și prin lacătul `withScoalaActivitatiLock` din `_API.gs`; nu trimite salvări multiple în paralel (v24.62). Bifa „Intercalare” din șabloane scoate activitatea din verificarea de suprapunere.
- Pașii de test pe versiune: `TESTING.md`.
- Comentarii, CHANGELOG și commit-uri în română; răspunsuri scurte, ușor de citit pe telefon.
- De verificat: „Încarcă în Drive” din Calendarul Anului Școlar dă eroarea de permisiune `DriveApp.createFolder` (scope Drive în `appsscript.json` + reautorizare).

## Stare și jurnale
- Erori și modificări deschise: documentul **MODIFICARI_PROIECTE (live)**, secțiunea DIiH (+ Inbox). Context: **PROIECTE_CONTEXT (live)**, secțiunea DIiH. Istoric: `CHANGELOG.md`. Ce e implementat și confirmat se șterge din MODIFICARI.

## Când se actualizează fișierul
În același commit, când apare un modul sau un fișier nou, se schimbă procesul de versiune/deploy sau un defect scoate la iveală o regulă de ținut minte. Nu pentru funcții obișnuite. Sub ~60 de rânduri.

/* =====================================================================
 * DIiH — puntea cu aplicația Android (APK), v25.0
 * Activă DOAR când pagina rulează în APK (există window.DIiHAndroid, injectat de aplicație
 * numai pentru adresa DIiH de pe GitHub Pages). În browser și pe iPhone fișierul nu face nimic.
 *
 * Ce face:
 *  1. Notificări: pregătește lista notificărilor pe 7 zile (praguri din Setări → Notificări,
 *     aniversări, remindere din notițe, remindere programate) și o dă telefonului, care le
 *     programează exact la oră, și cu aplicația închisă.
 *  2. Widgeturi: trimite conținutul celor 11 chenare din „Astăzi” (exact ce se vede pe ecran).
 *  3. Acțiuni din widgeturi / notificări („Am citit”, bifă cumpărături, adaugă): rulează
 *     funcțiile existente ale aplicației, fără logică duplicată.
 *  4. Înlocuiri pentru ce WebView-ul nu are: login Google, tipărire, descărcări,
 *     Notification, Wake Lock (Ecran pornit).
 *  5. Setările doar pentru APK (Setări → Notificări → „Pe acest telefon”).
 * ===================================================================== */
(function () {
  'use strict';
  const NATIVE = window.DIiHAndroid;
  if (!NATIVE || typeof NATIVE.postMessage !== 'function') return;

  const HEADLESS = !!window.__DIIH_HEADLESS;
  // în fundal nu scriem jurnale de pornire în LOG_app la fiecare reîmprospătare
  if (HEADLESS) { try { window.logEventToCloud = function () {}; } catch (e) {} }
  const PLAN_DAYS = 7;
  let nativeInfo = { version: '', versionCode: 0, notifPermission: 'default', exactAlarms: true, batteryUnrestricted: false, settings: {} };
  let reqSeq = 0;
  const pending = {};

  function send(type, data) {
    try { NATIVE.postMessage(JSON.stringify(Object.assign({ type }, data || {}))); } catch (e) { console.warn('APK', e); }
  }
  function call(type, data, timeoutMs) {
    return new Promise((resolve, reject) => {
      const id = 'r' + (++reqSeq);
      pending[id] = { resolve, reject };
      setTimeout(() => { if (pending[id]) { delete pending[id]; reject(new Error('Telefonul nu a răspuns.')); } }, timeoutMs || 60000);
      send(type, Object.assign({ reqId: id }, data || {}));
    });
  }

  // ---------- mesaje de la telefon (evaluateJavascript → DIiHApk._recv) ----------
  function recv(msg) {
    try {
      if (typeof msg === 'string') msg = JSON.parse(msg);
      if (msg.reqId && pending[msg.reqId]) {
        const p = pending[msg.reqId]; delete pending[msg.reqId];
        if (msg.error) p.reject(new Error(msg.error)); else p.resolve(msg.result);
        return;
      }
      if (msg.type === 'info') { nativeInfo = Object.assign(nativeInfo, msg.info || {}); renderApkSettings(); renderApkVersion(); syncNotificationShim(); }
      else if (msg.type === 'open') openLink(msg.link);
      else if (msg.type === 'action') runAction(msg.action, msg.args || {}, msg.jobId);
      else if (msg.type === 'fired') (msg.items || []).forEach(it => { try { window.famInboxAddLocal && famInboxAddLocal(it.title, it.body, it.creat); } catch (e) {} });
      else if (msg.type === 'resume') { planSoon(); snapshotSoon(); }
    } catch (e) { console.warn('APK recv', e); }
  }

  // ---------- utilitare ----------
  const ymd = d => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  const txt = el => (el ? (el.textContent || '').replace(/\s+/g, ' ').trim() : '');
  const $ = id => document.getElementById(id);
  const TW = {
    emerald: '#6ee7b7', amber: '#fcd34d', rose: '#fda4af', red: '#f87171', cyan: '#67e8f9', sky: '#7dd3fc',
    violet: '#c4b5fd', orange: '#fdba74', slate: '#cbd5e1', white: '#ffffff', yellow: '#fde047', lime: '#bef264'
  };
  function colorOf(el) {
    let cur = el;
    for (let i = 0; cur && i < 4; i++, cur = cur.firstElementChild) {
      const m = (cur.className || '').toString().match(/text-(emerald|amber|rose|red|cyan|sky|violet|orange|slate|white|yellow|lime)(-\d+)?/);
      if (m) return TW[m[1]];
      if (cur.style && cur.style.color) return cur.style.color;
    }
    return null;
  }
  // Un rând de widget dintr-un element afișat în „Astăzi”: primul bloc de text = titlu, restul = detalii
  function rowFromEl(el, action) {
    const parts = [];
    const walk = n => {
      for (const c of n.childNodes) {
        if (c.nodeType === 3) { const t = c.textContent.replace(/\s+/g, ' ').trim(); if (t && t !== '›') parts.push(t); }
        else if (c.nodeType === 1 && !/^(BUTTON|INPUT|SELECT|SCRIPT|STYLE|svg)$/i.test(c.tagName)) {
          if (/^(P|DIV|LI|SPAN|B|STRONG|EM|A)$/.test(c.tagName) && c.children.length === 0) { const t = txt(c); if (t && t !== '›') parts.push(t); }
          else walk(c);
        }
      }
    };
    walk(el);
    if (!parts.length) return null;
    // textele lipite (ex. „• Ion” + „(Mega Image)”) rămân pe același rând dacă primul e scurt
    return { t: parts[0], s: parts.slice(1).join(' • '), c: colorOf(el), a: action || null };
  }
  function rowsFrom(container, action) {
    if (!container) return [];
    return Array.from(container.children).map(ch => rowFromEl(ch, typeof action === 'function' ? action(ch) : action)).filter(Boolean);
  }
  function hasMod(mod) {
    try {
      const s = getAuthSession();
      if (!s || !s.profile || s.profile.rol === 'admin') return true;
      return ((s.profile.permisiuni || {})[mod] || 'none') !== 'none';
    } catch (e) { return true; }
  }

  // =====================================================================
  // 1. NOTIFICĂRI PROGRAMATE PE TELEFON
  // =====================================================================
  function catismaFor(d) {
    try {
      const day = new Date(d); day.setHours(0, 0, 0, 0);
      const base = new Date(BASE_DATE.getTime()); base.setHours(0, 0, 0, 0);
      const diff = Math.round((day - base) / 86400000);
      const n = ((BASE_RAND - 1 + diff) % 20 + 20) % 20 + 1;
      return { n, info: CATISME_INFO[n] || {} };
    } catch (e) { return null; }
  }
  const CAT_LINK = { psaltire: 'psaltire', birth: 'today', death: 'today', school: 'calendar', misc: 'today', individualAnniversary: 'today', rotatie: 'pomelnic:astazi', note: 'notite', remindere: 'remindere' };

  function buildPlan() {
    const items = [];
    const now = Date.now();
    let cfg = {};
    try { cfg = JSON.parse(localStorage.getItem('diih_notifications_multi') || '{}') || {}; } catch (e) {}
    const title0 = (typeof appTitle !== 'undefined' && appTitle) || 'DIiH';
    // pomenirea de rotație e pornită implicit, la 08:30, chiar dacă nu s-a salvat încă în Setări
    if (!Array.isArray(cfg.rotatie)) cfg.rotatie = [{ t: '08:30', m: '🕯️ Pomenirea de rotație a zilei' }];
    for (let i = 0; i < PLAN_DAYS; i++) {
      const day = new Date(); day.setHours(0, 0, 0, 0); day.setDate(day.getDate() + i);
      const dstr = ymd(day);
      Object.keys(cfg).forEach(catId => {
        if (catId === 'individualAnniversary' || catId === 'off' || !Array.isArray(cfg[catId])) return;
        try { if (!hasNotifAccess(catId) || !isNotifOn(catId)) return; } catch (e) {}
        cfg[catId].forEach((slot, idx) => {
          if (!slot || !slot.t || !/^\d{1,2}:\d{2}$/.test(slot.t)) return;
          const [hh, mm] = slot.t.split(':').map(Number);
          const at = new Date(day.getFullYear(), day.getMonth(), day.getDate(), hh, mm).getTime();
          if (at < now) return;
          let title = `${title0} [${catId.toUpperCase()}]`, body = slot.m || 'Alertă programată';
          if (catId === 'rotatie') { const rb = window.rotatieNotifBody && window.rotatieNotifBody(day, slot.m); if (!rb) return; title = `${title0} • Pomenire`; body = rb; }
          if (catId === 'psaltire') { const c = catismaFor(day); if (c) title = `${title0} • Catisma ${c.info.roman || ''}`; }
          else if (catId === 'school') {
            try { const n = schoolActivities.filter(a => a.date === dstr).length; if (n) body += ` • ${n} activități programate`; } catch (e) {}
          }
          items.push({ id: `${catId}_${idx}_${dstr}`, at, cat: catId, title, body, link: CAT_LINK[catId] || 'today' });
        });
      });
      // aniversare pe persoană
      const ind = cfg.individualAnniversary;
      try {
        if (ind && ind.enabled && ind.time && isNotifOn('individualAnniversary') && hasNotifAccess('individualAnniversary')) {
          const [hh, mm] = ind.time.split(':').map(Number);
          const at = new Date(day.getFullYear(), day.getMonth(), day.getDate(), hh, mm).getTime();
          if (at >= now) {
            computeTodaysAnniversaries(allPeople, day).filter(m => !m.est).forEach(m => {
              const nume = `${m.person.prenume || ''} ${m.person.nume || ''}`.trim();
              let title, body;
              if (m.type === 'BIRTH') { title = `🎂 La mulți ani, ${nume}!`; body = `Împlinește ${m.age} ani astăzi.`; }
              else if (m.type === 'BIRTH_DECEASED') { title = `🕯️ ${nume}`; body = `Ar fi împlinit ${m.ageWouldBe} ani astăzi${m.yearsSinceDeath !== null ? ` • adormit de ${m.yearsSinceDeath} ani` : ''}.`; }
              else { title = `† Veșnica pomenire, ${nume}`; body = `Adormit de ${m.years} ani${m.ageAtDeath !== null ? ` • adormit la ${m.ageAtDeath} ani` : ''}.`; }
              items.push({ id: `indiv_${m.person.rowId}_${m.type}_${dstr}`, at, cat: 'individualAnniversary', title, body, link: 'today' });
            });
          }
        }
      } catch (e) { console.warn('APK aniversări', e); }
    }
    // remindere din notițe (aceleași condiții ca în checkNoteReminders)
    try {
      const admin = (((getAuthSession() || {}).profile || { rol: 'admin' }).rol === 'admin');
      if ((admin || hasNotifAccessModule('notite')) && isNotifOn('note')) {
        const me = getMyAuthEmail();
        allGanduri.forEach(g => {
          if (isNoteForOther(g) || (g.proprietar && g.proprietar !== me)) return;
          const d = parseNoteReminder(g.reminder);
          if (!d || d.getTime() < now || d.getTime() > now + PLAN_DAYS * 86400000) return;
          const from = g.creatDe && g.creatDe !== me ? ` (de la ${noteOwnerLabel(g.creatDe)})` : '';
          items.push({ id: `note_${(g.gand || '').slice(0, 40)}_${g.reminder}`, at: d.getTime(), cat: 'note', title: `📝 Reminder${from}`, body: g.gand || '', link: 'notite' });
        });
      }
    } catch (e) { console.warn('APK notițe', e); }
    // remindere programate (familie.js)
    try { if (window.famRemPlan && isNotifOn('remindere')) items.push(...famRemPlan(PLAN_DAYS)); } catch (e) {}
    items.sort((a, b) => a.at - b.at);
    return items.slice(0, 450);
  }

  let planTimer = null, lastPlanSig = '';
  function pushPlan(force) {
    try {
      const items = buildPlan();
      let off = {};
      try { off = getNotifOff(); } catch (e) {}
      const sig = JSON.stringify(items) + JSON.stringify(off);
      if (!force && sig === lastPlanSig) return;
      lastPlanSig = sig;
      send('plan', { items, off, horizonDays: PLAN_DAYS });
    } catch (e) { console.warn('APK plan', e); }
  }
  function planSoon() { clearTimeout(planTimer); planTimer = setTimeout(() => pushPlan(false), 1500); }

  // =====================================================================
  // 2. CONȚINUTUL WIDGETURILOR (ce se vede în „Astăzi”)
  // =====================================================================
  function widgetData() {
    const W = {};
    const vis = (() => { try { return getOwnerWidgetsConfig(); } catch (e) { return null; } })();
    const allowed = id => { try { const m = AUTH_WIDGET_MODULES[id]; return !m || hasMod(m); } catch (e) { return true; } };
    const base = (id, title, link, accent) => ({ title, badge: '', link, accent, allowed: allowed(id), onToday: !vis || vis.includes(id), pages: [{ rows: [] }], page: 0, buttons: [] });

    // Calendarul zilei: sfinți, post, glas, Apostol, Evanghelie și lectura din plan
    { const w = base('sfinti', 'Calendarul zilei', 'today', '#fcd34d');
      try {
        const c = window.famCalendarZi();
        const rows = [];
        if (c.legal) rows.push({ t: `🔴 Zi liberă — ${c.legal.nume}`, c: '#f87171' });
        // glasul, postul și zilele rămase stau primele, ca să se vadă și pe un widget mic
        rows.push({ t: [c.glas ? `🎵 Glasul ${c.glas}` : '', c.post.text].filter(Boolean).join(' • '), c: '#6ee7b7' });
        c.linii.forEach(l => rows.push({ t: `⏳ ${l}`, c: '#cbd5e1' }));
        c.sfinti.forEach(x => rows.push({ t: `${x.cruce ? '✝ ' : ''}${x.nume}`, c: x.cruce ? '#f87171' : '#ffffff' }));
        if (!c.sfinti.length) rows.push({ t: 'Sfinții zilei apar după sincronizare.', c: '#94a3b8' });
        if (c.apostol) rows.push({ t: c.apostol.text, s: 'Apostolul zilei', c: '#7dd3fc', a: 'url:' + c.apostol.url });
        if (c.evanghelie) rows.push({ t: c.evanghelie.text, s: 'Evanghelia zilei', c: '#7dd3fc', a: 'url:' + c.evanghelie.url });
        if (c.plan) {
          rows.push({ t: 'Lectura din plan', c: '#c4b5fd', h: 1 });
          rows.push({ t: `${c.plan.gata ? '✓ ' : ''}${c.plan.lecturi}`, s: c.plan.ecou, c: c.plan.gata ? '#6ee7b7' : '#ffffff', a: c.plan.url ? 'url:' + c.plan.url : 'open:scriptura' });
          // fără butoane în acest widget (v26.2): rândul lecturii deschide Scriptura, bifa „Am citit” rămâne în aplicație
        }
        w.badge = c.data;
        w.pages[0].rows = rows;
      } catch (e) { console.warn('APK calendar', e); }
      W.sfinti = w; }

    // Psaltire
    { const w = base('psaltire', 'Citirea Psaltirii', 'psaltire', '#fb7185');
      w.pages[0].rows = [{ t: txt($('psaltireTitle')), s: txt($('psaltireStari')), c: '#ffffff' }];
      W.psaltire = w; }

    // Biblia 360 — pagini: dimineața/seara pe câteva zile, ca ◀ ▶ să meargă direct din widget
    { const w = base('biblia360', 'Biblia 360', 'today', '#fbbf24');
      try {
        const om = currentBibliaMoment, oo = currentBibliaOffset;
        const pages = [];
        for (let k = -2; k <= 11; k++) {
          // k = slotul relativ față de dimineața de azi (2 sloturi pe zi: dimineața, seara)
          currentBibliaMoment = 'dimineata'; currentBibliaOffset = oo + k;
          const e = getActiveBibliaEntry();
          if (!e) continue;
          const zi = Math.floor(k / 2);
          pages.push({ label: (k % 2 === 0 ? '☀️ Dimineața' : '🌙 Seara') + (zi < 0 ? ' • ieri' : zi === 1 ? ' • mâine' : zi > 1 ? ` • +${zi} zile` : ''),
            rows: [{ t: `${e.cartea || ''} ${e.indices || e.indice || ''}`.trim(), c: '#fcd34d' }, { t: `„${(e.textVerset || '').trim()}”`, c: '#ffffff' }, { t: (e.noteConcatenate || e.explicatie || '').toString().slice(0, 900), c: '#cbd5e1' }] });
        }
        currentBibliaMoment = om; currentBibliaOffset = oo;
        if (pages.length) { w.pages = pages; w.page = 2 + (om === 'seara' ? 1 : 0); }
        w.badge = txt($('biblicalDayBadge'));
        w.buttons = [{ l: '☀️', a: 'page:2' }, { l: '🌙', a: 'page:3' }, { l: '◀', a: 'page:-1' }, { l: '▶', a: 'page:+1' }];
      } catch (e) { w.pages[0].rows = rowsFrom($('bibliaRenderContainer')); }
      W.biblia360 = w; }

    // Scriptură
    { const w = base('scriptura', 'Citire Sf. Scriptură', 'scriptura', '#fbbf24');
      w.badge = txt($('ownerWidgetScripturaBadge'));
      const rb = $('ownerWidgetScripturaReadBtn');
      w.pages[0].rows = [{ t: txt($('ownerWidgetScripturaNext')), s: 'Următorul capitol', c: '#67e8f9', a: rb && rb.href ? 'url:' + rb.href : null }];
      const conc = $('ownerWidgetScripturaConc');
      if (conc && !conc.classList.contains('hidden')) w.pages[0].rows.push(...rowsFrom(conc).slice(0, 6));
      w.buttons = [{ l: '✓ Am citit', a: 'run:scriptura.advance' }];
      if (rb && rb.href) w.buttons.push({ l: '📖', a: 'url:' + rb.href });
      W.scriptura = w; }

    // Aniversări: Astăzi / Urmează
    { const w = base('anniversaries', 'Aniversări', 'today', '#6ee7b7');
      try { renderUpcomingAnniversaries(); } catch (e) {}
      w.badge = txt($('anniversaryBadge'));
      const azi = []; Array.from(($('anniversaryList') || { children: [] }).children).forEach(ch => { if (ch.hasAttribute && ch.hasAttribute('data-est-group')) azi.push({ t: `≈ ${ch.getAttribute('data-est-group')} cu dată estimată`, c: '#94a3b8' }); else { const r = rowFromEl(ch); if (r) azi.push(r); } });
      w.pages = [{ label: 'Astăzi', rows: azi }, { label: 'Urmează', rows: rowsFrom($('anniversaryUpcomingList')) }];
      w.buttons = [{ l: 'Azi', a: 'page:0' }, { l: 'Urmează', a: 'page:1' }];
      W.anniversaries = w; }

    // Pomelnicul zilei
    { const w = base('pomelnic', 'Pomelnicul zilei', 'pomelnic:astazi', '#6ee7b7');
      w.badge = txt($('pomelnicBatchBadge'));
      const rows = [];
      const sect = (label, color, id, show) => {
        const list = rowsFrom($(id));
        if (!show || !list.length) return;
        rows.push({ t: label, c: color, h: 1 });
        list.forEach(r => rows.push({ t: r.t, s: r.s, c: '#e2e8f0' }));
      };
      sect('Vii', '#6ee7b7', 'dailyPomelnicListVii', true);
      sect('Bolnavi', '#fdba74', 'dailyPomelnicListBolnavi', !($('dailyBolnaviBlock') || {}).classList || !$('dailyBolnaviBlock').classList.contains('hidden'));
      sect('Adormiți', '#fcd34d', 'dailyPomelnicListAdormiti', true);
      sect('Rotație: vii', '#c4b5fd', 'rotatieListVii', true);
      sect('Rotație: adormiți', '#c4b5fd', 'rotatieListAdormiti', true);
      w.pages[0].rows = rows;
      W.pomelnic = w; }

    // Pomelnicul comasat
    { const w = base('comasat', 'Pomelnicul comasat', 'pomelnic:comasat', '#67e8f9');
      w.badge = txt($('pcWidgetBadge'));
      w.pages[0].rows = [{ t: 'Vii, psaltire și adormiți, într-o singură listă', c: '#94a3b8' }];
      W.comasat = w; }

    // Școală
    { const w = base('school', 'Școală & activități', 'calendar', '#67e8f9');
      w.badge = txt($('ownerWidgetSchoolBadge'));
      const box = $('ownerWidgetSchoolContent');
      const rows = [];
      if (box) Array.from(box.querySelectorAll('p')).forEach(p => { const t = txt(p); if (t) rows.push({ t, c: colorOf(p) || '#e2e8f0', h: /în atenția/i.test(t) ? 1 : 0 }); });
      // mâine
      try {
        const tm = new Date(); tm.setDate(tm.getDate() + 1);
        const acts = getRealSchoolActivities().filter(a => a.date === ymd(tm));
        if (acts.length) { rows.push({ t: 'Mâine', c: '#67e8f9', h: 1 }); acts.forEach(a => rows.push({ t: `• ${a.title} (${a.child})`, s: `${a.startHour || '08:00'}-${a.endHour || '16:00'}`, c: '#cbd5e1' })); }
      } catch (e) {}
      w.pages[0].rows = rows;
      W.school = w; }

    // Cumpărături: toată lista, cu bifă „cumpărat”
    { const w = base('shopping', 'Cumpărături', 'cumparaturi', '#6ee7b7');
      let items = [];
      try { items = getVisibleShoppingItems().slice(); } catch (e) {}
      w.badge = `${items.length} de luat`;
      const byStore = {};
      items.forEach(x => { (byStore[x.magazin || 'Oriunde'] = byStore[x.magazin || 'Oriunde'] || []).push(x); });
      const rows = [];
      Object.keys(byStore).sort().forEach(st => {
        let col = null; try { col = shopStoreColor(st); } catch (e) {}
        rows.push({ t: st, c: col || '#6ee7b7', h: 1 });
        byStore[st].forEach(x => rows.push({ t: `${x.cantitate && String(x.cantitate).trim() && String(x.cantitate).trim() !== '1' ? x.cantitate + ' × ' : ''}${x.produs}`, c: '#e2e8f0', a: x.rowId ? `run:shop.bought:${x.rowId}` : null, chk: 1 }));
      });
      if (!rows.length) rows.push({ t: 'Lista este goală.', c: '#94a3b8' });
      w.pages[0].rows = rows;
      w.buttons = [{ l: '+ Adaugă', a: 'quick:shop' }];
      try { w.stores = Array.from(($('quickShopStore') || {}).options || []).map(o => o.value); } catch (e) { w.stores = ['Oriunde']; }
      W.shopping = w; }

    // Notițe
    { const w = base('notite', 'Notițe', 'notite', '#fbbf24');
      w.badge = txt($('ownerWidgetNotiteBadge'));
      const rows = [];
      try {
        const mine = allGanduri.filter(g => !isNoteForOther(g)).sort((a, b) => b.rowId - a.rowId);
        const now = Date.now();
        mine.filter(g => parseNoteReminder(g.reminder) && parseNoteReminder(g.reminder).getTime() > now - 86400000)
          .sort((a, b) => parseNoteReminder(a.reminder) - parseNoteReminder(b.reminder)).slice(0, 5)
          .forEach(g => rows.push({ t: g.gand, s: '⏰ ' + formatNoteReminder(g.reminder), c: parseNoteReminder(g.reminder).getTime() < now ? '#fda4af' : '#e2e8f0' }));
        mine.filter(g => !rows.some(r => r.t === g.gand)).slice(0, 15).forEach(g => rows.push({ t: g.gand, c: '#cbd5e1' }));
      } catch (e) { rows.push(...rowsFrom($('ownerWidgetNotiteContent'))); }
      w.pages[0].rows = rows.length ? rows : [{ t: 'Nicio notiță.', c: '#94a3b8' }];
      w.buttons = [{ l: '+ Notiță', a: 'quick:note' }];
      W.notite = w; }

    // Gândul zilei: toate citatele, pornind de la cel de azi
    { const w = base('gandul_zilei', 'Gândul zilei', 'today', '#fbbf24');
      try {
        const items = getActiveGandulZileiItems().slice(0, 400);
        w.pages = items.map(it => ({ label: it.tema || '', rows: [{ t: `„${it.quote}”`, c: '#f1f5f9' }, { t: `— ${it.author || ''}`, c: '#fcd34d' }] }));
        w.page = getDailyGrandThoughtIndex(0);
        w.today = w.page;
        w.badge = `${w.page + 1}/${items.length}`;
      } catch (e) { w.pages[0].rows = [{ t: txt($('ownerWidgetGrandThoughtQuote')) }, { t: txt($('ownerWidgetGrandThoughtAuthor')) }]; }
      w.buttons = [{ l: '◀', a: 'page:-1' }, { l: '▶', a: 'page:+1' }, { l: '🎲', a: 'page:rnd' }, { l: '📅', a: 'page:today' }];
      W.gandul_zilei = w; }

    // Inventar
    { const w = base('inventory', 'Inventar', 'inventar', '#c4b5fd');
      w.badge = txt($('ownerWidgetInventoryBadge'));
      w.pages[0].rows = rowsFrom($('ownerWidgetInventoryContent'));
      try {
        allInventory.filter(it => isMaintenanceOverdue(it)).slice(0, 10).forEach(it => w.pages[0].rows.push({ t: `⚠️ ${it.nume || it.name || it.obiect || ''}`, c: '#fda4af' }));
      } catch (e) {}
      W.inventory = w; }

    return W;
  }

  let snapTimer = null, lastSnapSig = '';
  function pushSnapshot(force) {
    try {
      const s = getAuthSession();
      const snap = {
        generated: Date.now(),
        day: ymd(new Date()),
        loggedIn: !!s,
        profile: s && s.profile ? { nume: s.profile.nume || '', rol: s.profile.rol || '' } : null,
        appTitle: (typeof appTitle !== 'undefined' && appTitle) || 'DIiH',
        widgets: s ? widgetData() : {}
      };
      const sig = JSON.stringify(snap.widgets) + snap.loggedIn + snap.day;
      // sesiunea și adresa backend-ului: doar pentru butoanele din widgeturi și verificarea din fundal (memorie privată a aplicației)
      snap.session = s ? s.token : '';
      try { snap.api = GOOGLE_SCRIPT_API_URL; } catch (e) {}
      if (!force && sig === lastSnapSig) return;
      lastSnapSig = sig;
      send('snapshot', { snap });
      // ce a văzut deja utilizatorul în clopoțel (ca telefonul să nu le mai anunțe)
      try { const inbox = JSON.parse(localStorage.getItem('diih_inbox_server') || '[]'); send('inboxSeen', { ids: inbox.map(n => n.id).filter(Boolean).slice(0, 200) }); } catch (e) {}
    } catch (e) { console.warn('APK snapshot', e); }
  }
  function snapshotSoon() { clearTimeout(snapTimer); snapTimer = setTimeout(() => pushSnapshot(false), 1200); }

  // =====================================================================
  // 3. ACȚIUNI (din widgeturi și notificări) — rulează funcțiile existente
  // =====================================================================
  const ACTIONS = {
    'scriptura.advance': () => advanceScripturaProgress(),
    'plan.read': () => planCitireBifeazaAzi(),
    'shop.bought': a => removeShoppingItem(Number(a.arg)),
    'shop.add': a => {
      const i = $('quickShopInput'), st = $('quickShopStore');
      if (!i) throw new Error('Cumpărăturile nu sunt disponibile pe acest profil.');
      i.value = a.produs || '';
      if (st && a.magazin) { if (!Array.from(st.options).some(o => o.value === a.magazin)) st.add(new Option(a.magazin, a.magazin)); st.value = a.magazin; }
      quickAddShopping();
    },
    'note.add': a => {
      const i = $('quickNoteInput'), t = $('quickNoteTime');
      if (!i) throw new Error('Notițele nu sunt disponibile pe acest profil.');
      i.value = a.text || ''; if (t) t.value = a.time || '';
      saveQuickNote();
    },
    'refresh': () => {}
  };
  // așteaptă să plece scrierile spre Apps Script (scripturile JSONP dispar din pagină după răspuns)
  function waitNetworkIdle(minMs, maxMs) {
    const start = Date.now();
    return new Promise(res => {
      let quietSince = 0;
      const tick = () => {
        const busy = document.querySelector('script[src*="script.google.com"]') || (typeof scripturaLocalDirty !== 'undefined' && scripturaLocalDirty);
        const t = Date.now();
        if (busy) quietSince = 0; else if (!quietSince) quietSince = t;
        if ((t - start >= minMs && quietSince && t - quietSince >= 1500) || t - start >= maxMs) return res();
        setTimeout(tick, 300);
      };
      tick();
    });
  }
  async function runAction(name, args, jobId) {
    let ok = true, err = '';
    try {
      await whenReady();
      const f = ACTIONS[name];
      if (!f) throw new Error('Acțiune necunoscută: ' + name);
      f(args || {});
      await waitNetworkIdle(2500, 25000);
    } catch (e) { ok = false; err = e.message || String(e); }
    pushSnapshot(true); pushPlan(true);
    send('actionDone', { jobId, ok, error: err });
  }

  // gata = datele locale încărcate (și, în fundal, o sincronizare completă sau 12 s)
  let fullSynced = false, readyResolvers = [];
  function whenReady() {
    if (!HEADLESS || fullSynced) return Promise.resolve();
    return new Promise(r => { readyResolvers.push(r); setTimeout(r, 12000); });
  }

  // =====================================================================
  // 4. ÎNLOCUIRI PENTRU WEBVIEW
  // =====================================================================
  // 4a. Notificările: telefonul le afișează (canal pe categorie, setări din APK)
  function guessCat(title) {
    if (/^🛒/.test(title)) return 'shopping';
    if (/^⏰/.test(title)) return 'remindere';
    if (/^📝/.test(title)) return 'note';
    if (/^(🎂|🕯️|†)/.test(title)) return 'individualAnniversary';
    if (/Catisma/.test(title)) return 'psaltire';
    return 'familie';
  }
  window.triggerNotification = async function (title, body) {
    // produsele adăugate de alții le anunță telefonul din centrul de notificări (fără dubluri)
    if (/^🛒/.test(title || '')) return;
    send('notify', { title: title || '', body: body || '', cat: guessCat(title || '') });
  };

  // 4b. Notification (pentru butoanele și starea din Setări → Notificări)
  function syncNotificationShim() {
    try { if (typeof updateNotificationPermissionBadge === 'function') updateNotificationPermissionBadge(); } catch (e) {}
  }
  function FakeNotification(title, opts) { send('notify', { title: title || '', body: (opts && opts.body) || '', cat: guessCat(title || '') }); }
  Object.defineProperty(FakeNotification, 'permission', { get: () => nativeInfo.notifPermission || 'default' });
  FakeNotification.requestPermission = function (cb) {
    return call('requestNotifPermission', {}, 120000).then(r => { nativeInfo.notifPermission = r || 'denied'; if (cb) cb(nativeInfo.notifPermission); renderApkSettings(); return nativeInfo.notifPermission; })
      .catch(() => 'denied');
  };
  try { window.Notification = FakeNotification; } catch (e) {}

  // 4c. Ecran pornit: blocarea nativă a ecranului
  try {
    const sentinel = () => {
      const s = { released: false, type: 'screen', _l: [], addEventListener(ev, fn) { if (ev === 'release') this._l.push(fn); }, removeEventListener() {},
        release() { if (this.released) return Promise.resolve(); this.released = true; send('keepScreenOn', { on: false }); this._l.forEach(f => { try { f(); } catch (e) {} }); return Promise.resolve(); } };
      return s;
    };
    let current = null;
    Object.defineProperty(navigator, 'wakeLock', { configurable: true, value: { request: () => { if (current && !current.released) current.released = true; current = sentinel(); send('keepScreenOn', { on: true }); return Promise.resolve(current); } } });
    document.addEventListener('visibilitychange', () => { if (document.hidden && current && !current.released) current.release(); });
  } catch (e) {}
  try { navigator.setAppBadge = () => Promise.resolve(); navigator.clearAppBadge = () => Promise.resolve(); } catch (e) {}

  // 4d. Tipărire: conținutul pregătit pentru tipar se trimite telefonului (Android → Tipărire / Salvează PDF)
  window.print = function () {
    const area = $('printablePomelnicArea');
    let html = null;
    if (area && !area.classList.contains('hidden') && area.innerHTML.trim()) {
      html = `<!DOCTYPE html><html lang="ro"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>body{font-family:Georgia,serif;color:#000;background:#fff;margin:16px}</style></head><body>${area.innerHTML}</body></html>`;
    }
    send('print', { html, title: document.title || 'DIiH' });
  };

  // 4e. Descărcări (raport CSV, copie de siguranță): se salvează în Descărcări
  const origClick = HTMLAnchorElement.prototype.click;
  HTMLAnchorElement.prototype.click = function () {
    const href = this.href || '';
    if (this.hasAttribute('download') && /^(blob:|data:)/.test(href)) {
      const name = this.getAttribute('download') || 'fisier';
      fetch(href).then(r => r.blob()).then(b => new Promise(res => { const fr = new FileReader(); fr.onload = () => res({ b, data: fr.result }); fr.readAsDataURL(b); }))
        .then(({ b, data }) => call('saveFile', { name, mime: b.type || 'application/octet-stream', base64: String(data).split(',')[1] || '' }))
        .then(() => { try { showToast(`Salvat în Descărcări: ${name}`); } catch (e) {} })
        .catch(e => { try { showToast('Nu s-a putut salva: ' + e.message); } catch (x) {} });
      return;
    }
    return origClick.apply(this, arguments);
  };

  // 4f. Login Google: Google nu permite loginul în WebView, deci folosim contul de pe telefon
  async function nativeGoogleLogin() {
    try {
      showToast('Se deschide contul Google de pe telefon...');
      const idToken = await call('googleLogin', { clientId: GOOGLE_CLIENT_ID }, 180000);
      if (idToken) await onGoogleCredential({ credential: idToken });
    } catch (e) {
      showToast((e.message || 'Login eșuat') + ' — poți folosi codul de asociere de la administrator.');
    }
  }
  window.DIiHApkLogin = nativeGoogleLogin;
  window.renderGoogleButtons = function () {
    document.querySelectorAll('.google-signin-slot').forEach(el => {
      if (el.dataset.rendered) return;
      el.innerHTML = '<button type="button" onclick="DIiHApkLogin()" style="display:inline-flex;align-items:center;gap:8px;background:#131314;color:#e3e3e3;border:1px solid #8e918f;border-radius:999px;padding:9px 18px;font-weight:600;font-size:14px"><span style="background:#fff;border-radius:50%;width:20px;height:20px;display:inline-flex;align-items:center;justify-content:center;color:#4285f4;font-weight:800">G</span>Conectează-te cu Google</button>';
      el.dataset.rendered = '1';
    });
  };
  // butoanele randate după încărcare (panouri de cont) primesc și ele butonul nativ
  new MutationObserver(() => { if (document.querySelector('.google-signin-slot:not([data-rendered])')) window.renderGoogleButtons(); })
    .observe(document.documentElement, { childList: true, subtree: true });

  // 4g. Legături: tab-uri din widgeturi / notificări
  function openLink(link) {
    if (!link) return;
    const go = () => {
      try {
        const [tab, sub] = String(link).split(':');
        if (tab === 'remindere') { if (window.famRem) famRem.show(); return; }
        if (tab === 'notifcenter') { if (window.famNotif) famNotif.show(); return; }
        if (tab === 'psaltire') { switchTab('today'); openPsaltireIframeModal(); return; }
        if (tab === 'inventar') { switchTab('inventar'); return; }
        if (tab === 'apksettings') { switchTab('more'); switchSubTab('notificari'); setTimeout(() => { const b = $('apkSettingsBox'); if (b) b.scrollIntoView({ behavior: 'smooth' }); }, 300); return; }
        switchTab(tab || 'today');
        if (tab === 'pomelnic' && sub) setPomelnicSubtab(sub);
      } catch (e) { console.warn('APK link', e); }
    };
    if (document.readyState === 'complete') go(); else window.addEventListener('load', () => setTimeout(go, 300));
  }

  // =====================================================================
  // 5. SETĂRI DOAR ÎN APK (Setări → Notificări → „Pe acest telefon”)
  // =====================================================================
  const APK_CATS = [
    { id: 'psaltire', label: '📖 Citirea Psaltirii' }, { id: 'birth', label: '🎂 Zile de naștere' }, { id: 'death', label: '† Adormiți / pomenire' },
    { id: 'rotatie', label: '🕯️ Pomenire de rotație' }, { id: 'individualAnniversary', label: '🎉 Aniversare pe persoană' }, { id: 'school', label: '🎓 Școală' }, { id: 'misc', label: '💡 Gânduri & cumpărături' },
    { id: 'note', label: '📝 Remindere din notițe' }, { id: 'shopping', label: '🛒 Produs adăugat de altcineva' },
    { id: 'remindere', label: '⏰ Remindere programate' }, { id: 'familie', label: '🔔 Evenimente și mesaje' }
  ];
  function catSet(id) { return Object.assign({ persistent: false, lock: 'public', wake: false }, (nativeInfo.settings || {})[id] || {}); }
  function saveCat(id, key, val) {
    const s = Object.assign({}, nativeInfo.settings || {});
    s[id] = Object.assign(catSet(id), { [key]: val });
    nativeInfo.settings = s;
    send('saveSettings', { settings: s });
    renderApkSettings();
  }
  window.DIiHApkSettings = {
    set: saveCat,
    all: (key, val) => { const s = Object.assign({}, nativeInfo.settings || {}); APK_CATS.forEach(c => { s[c.id] = Object.assign(catSet(c.id), { [key]: val }); }); nativeInfo.settings = s; send('saveSettings', { settings: s }); renderApkSettings(); },
    widgetScale: v => { const s = Object.assign({}, nativeInfo.settings || {}); s._widget = { scale: parseInt(v, 10) || 130 }; nativeInfo.settings = s; send('saveSettings', { settings: s }); renderApkSettings(); try { showToast('Widgeturile s-au actualizat.'); } catch (e) {} },
    test: id => send('notify', { title: '🔔 Test notificare', body: 'Așa arată o notificare din această categorie.', cat: id || 'familie' }),
    perm: () => FakeNotification.requestPermission(),
    exact: () => send('openExactAlarmSettings'),
    battery: () => send('openBatterySettings'),
    channel: () => send('openNotifSettings'),
    update: () => call('checkUpdate', {}, 60000).then(r => showToast(r || 'Ai ultima versiune.')).catch(e => showToast(e.message))
  };
  function renderApkSettings() {
    const host = $('subtab-notificari');
    if (!host) return;
    let box = $('apkSettingsBox');
    if (!box) {
      box = document.createElement('div');
      box.id = 'apkSettingsBox';
      box.className = 'bg-cardbg border border-emerald-800/80 rounded-2xl p-4 shadow-sm space-y-3 text-xs';
      host.insertBefore(box, host.firstChild);
    }
    const ok = (b, yes, no) => `<span class="text-[10px] px-2 py-0.5 rounded font-bold ${b ? 'bg-emerald-950 text-emerald-300' : 'bg-rose-950 text-rose-300'}">${b ? yes : no}</span>`;
    const sel = (id, key, val, opts) => `<select onchange="DIiHApkSettings.set('${id}','${key}',${key === 'lock' ? 'this.value' : "this.value==='1'"})" class="bg-darkbg border border-bordercol rounded-lg px-1.5 py-1 text-[11px] text-slate-200">${opts.map(o => `<option value="${o[0]}" ${String(o[0]) === String(val) ? 'selected' : ''}>${o[1]}</option>`).join('')}</select>`;
    box.innerHTML = `
      <div class="border-b border-bordercol pb-2 flex items-center justify-between gap-2">
        <h3 class="font-bold text-emerald-300 uppercase tracking-wider">📱 Pe acest telefon (aplicația Android)</h3>
        <span class="text-[10px] text-slate-500 font-mono">APK ${nativeInfo.version || ''}</span>
      </div>
      <div class="grid grid-cols-1 gap-1.5">
        <div class="flex items-center justify-between gap-2"><span>Notificări permise</span><span class="flex items-center gap-1.5">${ok(nativeInfo.notifPermission === 'granted', 'Da', 'Nu')}${nativeInfo.notifPermission === 'granted' ? '' : '<button onclick="DIiHApkSettings.perm()" class="px-2 py-0.5 rounded bg-cyan-900 border border-cyan-700 text-cyan-100 font-bold text-[10px]">Permite</button>'}</span></div>
        <div class="flex items-center justify-between gap-2"><span>Alarme exacte (la minut)</span><span class="flex items-center gap-1.5">${ok(nativeInfo.exactAlarms, 'Da', 'Nu')}${nativeInfo.exactAlarms ? '' : '<button onclick="DIiHApkSettings.exact()" class="px-2 py-0.5 rounded bg-cyan-900 border border-cyan-700 text-cyan-100 font-bold text-[10px]">Permite</button>'}</span></div>
        <div class="flex items-center justify-between gap-2"><span>Baterie „Fără restricții”</span><span class="flex items-center gap-1.5">${ok(nativeInfo.batteryUnrestricted, 'Da', 'Nu')}${nativeInfo.batteryUnrestricted ? '' : '<button onclick="DIiHApkSettings.battery()" class="px-2 py-0.5 rounded bg-cyan-900 border border-cyan-700 text-cyan-100 font-bold text-[10px]">Setează</button>'}</span></div>
      </div>
      <div class="flex items-center justify-between gap-2"><span>🔠 Mărimea textului din widgeturi</span>
        <select onchange="DIiHApkSettings.widgetScale(this.value)" class="bg-darkbg border border-bordercol rounded-lg px-1.5 py-1 text-[11px] text-slate-200">${[[100, 'Mic (100%)'], [115, 'Mediu (115%)'], [130, 'Mare (130%)'], [150, 'Foarte mare (150%)'], [175, 'Uriaș (175%)'], [200, 'Maxim (200%)']].map(o => `<option value="${o[0]}" ${o[0] === (((nativeInfo.settings || {})._widget || {}).scale || 130) ? 'selected' : ''}>${o[1]}</option>`).join('')}</select></div>
      <p class="text-[10px] text-slate-400 leading-relaxed"><b>Persistentă</b> = rămâne în bară și pe ecranul blocat până o atingi sau apeși „Gata”. <b>Ecran blocat</b> = textul se vede fără deblocare (sau doar „Notificare nouă”, dacă alegi discret). <b>Aprinde ecranul</b> = ecranul se aprinde câteva secunde la sosire și se stinge singur (nu consumă baterie).</p>
      <div class="flex flex-wrap gap-1.5">
        <button onclick="DIiHApkSettings.all('persistent',true)" class="px-2 py-1 rounded-lg bg-darkbg border border-bordercol text-slate-200 text-[10px] font-bold">Toate persistente</button>
        <button onclick="DIiHApkSettings.all('persistent',false)" class="px-2 py-1 rounded-lg bg-darkbg border border-bordercol text-slate-200 text-[10px] font-bold">Toate normale</button>
        <button onclick="DIiHApkSettings.all('wake',true)" class="px-2 py-1 rounded-lg bg-darkbg border border-bordercol text-slate-200 text-[10px] font-bold">Toate aprind ecranul</button>
        <button onclick="DIiHApkSettings.channel()" class="px-2 py-1 rounded-lg bg-darkbg border border-bordercol text-slate-200 text-[10px] font-bold">Sunete (setări Android)</button>
        <button onclick="DIiHApkSettings.update()" class="px-2 py-1 rounded-lg bg-darkbg border border-bordercol text-slate-200 text-[10px] font-bold">Caută actualizare aplicație</button>
      </div>
      <div class="space-y-1.5">
        ${APK_CATS.map(c => { const s = catSet(c.id); return `
          <div class="p-2 bg-darkbg border border-bordercol rounded-lg space-y-1">
            <div class="flex items-center justify-between"><span class="font-bold text-slate-200 text-[11px]">${c.label}</span><button onclick="DIiHApkSettings.test('${c.id}')" class="text-[10px] px-2 py-0.5 rounded bg-emerald-900 border border-emerald-700 text-emerald-100 font-bold">Test</button></div>
            <div class="flex flex-wrap gap-1.5">
              ${sel(c.id, 'persistent', s.persistent ? 1 : 0, [[0, 'Normală'], [1, 'Persistentă']])}
              ${sel(c.id, 'lock', s.lock, [['public', 'Ecran blocat: tot textul'], ['private', 'Ecran blocat: discret'], ['secret', 'Ascunsă pe ecran blocat']])}
              ${sel(c.id, 'wake', s.wake ? 1 : 0, [[0, 'Nu aprinde ecranul'], [1, 'Aprinde ecranul']])}
            </div>
          </div>`; }).join('')}
      </div>`;
  }

  // Setări → versiuni: rândul „Aplicația Android (APK)”, lângă GitHub și Apps Script
  function renderApkVersion() {
    const row = $('apkVersionRow'), lab = $('apkVersionLabel');
    if (!row || !lab) return;
    row.classList.remove('hidden');
    const latest = nativeInfo.latestVersion;
    const v = nativeInfo.version ? 'v' + nativeInfo.version : '—';
    if (latest && nativeInfo.updateAvailable) { lab.textContent = `${v} • disponibilă v${latest} ⬆️`; lab.className = 'font-mono text-amber-400'; }
    else { lab.textContent = `${v}${latest ? ' ✅' : ''}`; lab.className = 'font-mono text-emerald-400'; }
  }

  // =====================================================================
  // PORNIRE
  // =====================================================================
  window.DIiHApk = {
    active: true,
    headless: HEADLESS,
    _recv: recv,
    handlesScheduled: () => true,
    planSoon,
    onTodayRendered: () => { snapshotSoon(); planSoon(); },
    onFullSync: () => {
      fullSynced = true; readyResolvers.splice(0).forEach(r => r());
      pushSnapshot(false); pushPlan(false);
      if (!HEADLESS) return;
      // în fundal așteptăm și sfinții / Apostolul / Evanghelia zilei (cel mult 15 s) înainte de a închide pagina
      const sfinti = window.famDox ? window.famDox.ready() : Promise.resolve();
      Promise.race([sfinti, new Promise(r => setTimeout(r, 15000))]).then(() => { pushSnapshot(false); send('headlessReady'); });
    },
    open: openLink,
    run: runAction
  };
  document.addEventListener('DOMContentLoaded', () => {
    send('hello', { headless: HEADLESS, href: location.href });
    renderApkSettings(); renderApkVersion();
    try { window.renderGoogleButtons(); } catch (e) {}
  });
  document.addEventListener('visibilitychange', () => { if (!document.hidden) { pushSnapshot(false); pushPlan(false); } });
})();

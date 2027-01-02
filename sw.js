// Versiunea din CACHE_NAME = APP_VERSION din index.html (aplicația o citește de aici ca să anunțe „Versiune nouă”).
const CACHE_NAME = 'diih-cache-v26.5';
const ASSETS = [
  './index.html',
  './stil.css',
  './fonts/inter-latin.woff2',
  './fonts/inter-ro.woff2',
  './familie.js',
  './apk.js',
  './rugaciuni-texte.js',
  './rugaciuni.js',
  './autoscroll.js',
  './concordante.js',
  './plan-citire.js',
  './andreea.html',
  './manifest.json',
  './manifest-andreea.json',
  './icons/icon-heart-ekg.png',
  './icons/icon-monograma-hristos-brancoveneasca.svg',
  './icons/icon-sigiliu-monograma-hristos.svg',
  './icons/icon-sigiliu-gravura-monograma.svg',
  './icons/icon-orthodox-cross.svg',
  './icons/icon-heart-cross.svg',
  './icons/icon-family-home.svg',
  './icons/icon-family-vine.svg',
  './icons/icon-family-anchor.svg',
  './icons/icon-monogram-diih.svg',
  './icons/icon-psaltire-candle.svg'
];

self.addEventListener('install', (e) => {
  // cache: 'reload' = direct de pe server, nu din cache-ul HTTP al browserului (10 minute pe GitHub Pages)
  e.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS.map((a) => new Request(a, { cache: 'reload' }))))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  // Site-ul github.io e comun cu alte proiecte: se șterg doar cache-urile acestei aplicații
  e.waitUntil(
    caches.keys().then((keys) => Promise.all(
      keys.filter((k) => k.startsWith('diih-cache-') && k !== CACHE_NAME).map((k) => caches.delete(k))
    ))
  );
  self.clients.claim();
});

// v25.3: aplicația pornește din copia de pe telefon (instant, și cu semnal slab), iar în spate se verifică
// serverul și se împrospătează copia. O versiune nouă (sw.js schimbat) se descarcă întreagă la instalare.
self.addEventListener('fetch', (e) => {
  const req = e.request;
  if (req.method !== 'GET') return;
  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;
  // Mereu de pe server: versiunea publicată, actualizarea APK, video-ul
  if (/\/sw\.js$|\/apk\/|\.mp4$/.test(url.pathname) || req.cache === 'no-store') return;

  const key = url.origin + (url.pathname.endsWith('/') ? url.pathname + 'index.html' : url.pathname);
  const forced = req.cache === 'reload'; // reîncărcare forțată: întâi serverul, copia locală doar fără semnal
  const fresh = fetch(key, { cache: forced ? 'reload' : 'no-cache', credentials: 'same-origin' }).then((res) => {
    if (res.ok) {
      const copy = res.clone();
      e.waitUntil(caches.open(CACHE_NAME).then((c) => c.put(key, copy)));
    }
    return res;
  });
  if (forced) {
    e.respondWith(fresh.catch(() => caches.open(CACHE_NAME).then((c) => c.match(key)).then((hit) => hit || Response.error())));
    return;
  }
  e.respondWith(
    caches.open(CACHE_NAME).then((c) => c.match(key)).then((hit) => {
      if (hit) { e.waitUntil(fresh.catch(() => {})); return hit; }
      return fresh;
    })
  );
});
self.addEventListener('message', (event) => {
  if (event.data && event.data.type === 'SHOW_NOTIFICATION') {
    const { title, options } = event.data;
    self.registration.showNotification(title, options);
  }
});

self.addEventListener('notificationclick', (event) => {
  event.notification.close();
  event.waitUntil(
    clients.matchAll({ type: 'window', includeUncontrolled: true }).then((clientList) => {
      for (const client of clientList) {
        if ('focus' in client) return client.focus();
      }
      if (clients.openWindow) return clients.openWindow('./index.html');
    })
  );
});

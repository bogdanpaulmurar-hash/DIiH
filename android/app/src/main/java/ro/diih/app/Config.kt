package ro.diih.app

/** Adresele fixe ale aplicației. Pagina vine mereu de pe GitHub Pages (actualizări fără APK nou). */
object Config {
    const val ORIGIN = "https://bogdanpaulmurar-hash.github.io"
    const val APP_URL = "$ORIGIN/DIiH/index.html"
    /** Doar pagina de pe aceste adrese rămâne în aplicație; restul se deschid în browser. */
    val IN_APP_HOSTS = setOf("bogdanpaulmurar-hash.github.io")
    /** Ultima versiune APK publicată (fișier pe GitHub Pages: {"version":"1.2.3","url":"…apk"}). */
    const val UPDATE_JSON = "$ORIGIN/DIiH/apk/latest.json"
}

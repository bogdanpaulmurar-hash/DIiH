package ro.diih.app

/** Adresele fixe ale aplicației. Pagina vine mereu de pe GitHub Pages (actualizări fără APK nou). */
object Config {
    const val ORIGIN = "https://bogdanpaulmurar-hash.github.io"
    const val APP_URL = "$ORIGIN/DIiH/index.html"
    /** Doar pagina de pe aceste adrese rămâne în aplicație; restul se deschid în browser. */
    val IN_APP_HOSTS = setOf("bogdanpaulmurar-hash.github.io")
    /** Versiunile APK publicate (Releases din repo; etichete „apk-v1.2.3”). */
    const val RELEASES_API = "https://api.github.com/repos/bogdanpaulmurar-hash/DIiH/releases?per_page=20"
}

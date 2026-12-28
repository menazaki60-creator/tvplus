package com.example.data

/**
 * Resolves channel logos strictly at runtime from playlist tvg-logo URLs
 * or an online open logo library URL convention. Zero channel logos are bundled in the APK.
 */
object LogoResolver {

    private const val TV_LOGO_CDN_BASE =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-states/"

    private val knownSlugs = mapOf(
        "hbo" to "hbo-us.png",
        "espn" to "espn-us.png",
        "cnn" to "cnn-us.png",
        "cnninternational" to "cnn-international-us.png",
        "nationalgeographic" to "national-geographic-us.png",
        "bbcone" to "bbc-one-uk.png",
        "discovery" to "discovery-channel-us.png",
        "skycinema" to "sky-cinema-uk.png",
        "nasa" to "nasa-tv-us.png",
        "dw" to "dw-english-de.png",
        "france24" to "france-24-en-fr.png",
        "bloomberg" to "bloomberg-television-us.png",
        "aljazeera" to "al-jazeera-english-qa.png",
        "cartoon" to "cartoon-network-us.png",
        "eurosport" to "eurosport-1-eu.png",
    )

    fun resolveUrl(channel: Channel, useRuntimeLogoLibrary: Boolean): String? {
        if (channel.logoUrl.startsWith("http://") || channel.logoUrl.startsWith("https://")) {
            return channel.logoUrl
        }
        if (!useRuntimeLogoLibrary) return null

        val key = NameCleaner.epgMatchKey(channel.rawName)
        knownSlugs.entries.firstOrNull { key.contains(it.key) }?.let { match ->
            return when {
                match.value.endsWith("-uk.png") ->
                    "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-kingdom/${match.value}"
                match.value.endsWith("-de.png") ->
                    "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/germany/${match.value}"
                match.value.endsWith("-fr.png") ->
                    "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/france/${match.value}"
                match.value.endsWith("-qa.png") ->
                    "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/qatar/${match.value}"
                match.value.endsWith("-eu.png") ->
                    "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/international/${match.value}"
                else -> "$TV_LOGO_CDN_BASE${match.value}"
            }
        }
        return null
    }

    /** Short crisp monogram shown instantaneously while runtime logos load or when offline. */
    fun monogram(channel: Channel): String {
        val clean = NameCleaner.displayName(channel.rawName, cleanEnabled = true)
        val words = clean.split(" ").filter { it.isNotBlank() }
        return when {
            words.isEmpty() -> "TV"
            words.size == 1 -> words[0].take(4).uppercase()
            else -> words.take(3).joinToString("") { it.first().uppercaseChar().toString() }
        }
    }
}

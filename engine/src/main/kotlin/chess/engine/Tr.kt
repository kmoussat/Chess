package chess.engine

import java.util.Locale

/**
 * Text lookup for engine content (lessons, commentary, opening notes, theme blurbs).
 *
 * Content is written in English in the source. Each text carries a stable [key]
 * (lowercase letters, digits and underscores, so it doubles as an Android string resource name).
 * A host (the Android app) installs a [provider] that returns the translated text for a key, or null to use the English default.
 * The engine has no Android dependency: with no provider installed everything is English, which is what the tests see.
 *
 * Formatting: pass [args] for java.util.Formatter placeholders (%1$s, %2$d); translators may reorder them.
 */
object Tr {
    @Volatile private var provider: ((String) -> String?)? = null

    /** Bumped whenever the language changes; [Localized] values rebuild when it changes. */
    @Volatile var version: Int = 0
        private set

    fun install(provider: ((String) -> String?)?) {
        this.provider = provider
        version++
    }

    fun t(key: String, en: String, vararg args: Any?): String {
        val text = provider?.invoke(key) ?: en
        return if (args.isEmpty()) text else String.format(Locale.ROOT, text, *args)
    }

    /** A lazily built value that is rebuilt after the language changes. Use for content tables: `val all by Tr.localized { build() }`. */
    fun <T> localized(build: () -> T): Localized<T> = Localized(build)

    class Localized<T>(private val build: () -> T) {
        private var builtFor = -1
        private var value: T? = null

        @Synchronized
        operator fun getValue(thisRef: Any?, property: Any?): T {
            if (builtFor != version || value == null) {
                value = build()
                builtFor = version
            }
            @Suppress("UNCHECKED_CAST")
            return value as T
        }
    }
}

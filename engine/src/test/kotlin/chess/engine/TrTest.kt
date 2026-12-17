package chess.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class TrTest {
    @Test
    fun defaultsToEnglishAndUsesProvider() {
        Tr.install(null)
        assertEquals("Hello", Tr.t("hello", "Hello"))
        assertEquals("Move 3 of 7", Tr.t("move_of", "Move %1\$d of %2\$d", 3, 7))
        Tr.install { key -> if (key == "hello") "Bonjour" else if (key == "move_of") "Coup %2\$d sur %1\$d" else null }
        assertEquals("Bonjour", Tr.t("hello", "Hello"))
        assertEquals("Coup 7 sur 3", Tr.t("move_of", "Move %1\$d of %2\$d", 3, 7))
        assertEquals("Other", Tr.t("missing", "Other"))
        Tr.install(null)
    }

    @Test
    fun localizedRebuildsAfterLanguageChange() {
        Tr.install(null)
        var builds = 0
        val table by Tr.localized { builds++; Tr.t("k", "en") }
        assertEquals("en", table); assertEquals("en", table); assertEquals(1, builds)
        Tr.install { if (it == "k") "fr" else null }
        assertEquals("fr", table); assertEquals(2, builds)
        Tr.install(null)
    }
}

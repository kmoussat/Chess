package puech.moussat.netchess

import android.content.Context
import android.content.SharedPreferences
import chess.engine.Puzzle

/** Shared by the app and the home-screen widget so both agree on today's puzzle and the streak. */
object Daily {
    fun today(): Int = java.time.LocalDate.now().toEpochDay().toInt()

    fun loadDays(prefs: SharedPreferences): Set<Int> =
        (prefs.getString("dailyDays", "") ?: "").split(',').mapNotNull { it.toIntOrNull() }.toSet()

    /** Consecutive solved days ending today, or yesterday when today's puzzle is still open. */
    fun streak(days: Set<Int>, today: Int = today()): Int {
        var d = if (today in days) today else if (today - 1 in days) today - 1 else return 0
        var n = 0
        while (d in days) { n++; d-- }
        return n
    }

    fun loadPuzzles(ctx: Context): List<Puzzle> =
        runCatching { Puzzle.parseAll(ctx.assets.open("puzzles.txt").bufferedReader().use { it.readText() }) }.getOrDefault(emptyList())

    fun puzzleOfDay(puzzles: List<Puzzle>, today: Int = today()): Puzzle? =
        if (puzzles.isEmpty()) null else puzzles[today % puzzles.size]
}

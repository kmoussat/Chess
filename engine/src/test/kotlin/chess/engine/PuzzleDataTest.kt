package chess.engine

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PuzzleDataTest {
    private val text = File("../app/src/main/assets/puzzles.tsv").readText()
    private val puzzles = Puzzle.parseAll(text)

    @Test fun everyLineParses() {
        val lines = text.lines().count { it.isNotBlank() && !it.startsWith("#") }
        assertEquals(lines, puzzles.size, "some puzzle lines failed to parse")
        assertTrue(puzzles.size >= 600, "only ${puzzles.size} puzzles")
    }

    @Test fun idsAreUnique() = assertEquals(puzzles.size, puzzles.map { it.id }.toSet().size)

    @Test fun movesAreLegalAndEndWithTheSolver() {
        for (p in puzzles) {
            var pos = Position.fromFen(p.fen)
            for ((i, m) in p.moves.withIndex()) {
                assertTrue(m in pos.legalMoves(), "${p.id}: move $i ${m.uci} is illegal")
                pos = pos.makeMove(m)
            }
            assertTrue(p.moves.size >= 2 && p.moves.size % 2 == 0, "${p.id}: solution must end on the solver's move")
        }
    }

    @Test fun themesAreKnownAndCoverageIsGood() {
        for (p in puzzles) {
            assertTrue(p.themes.isNotEmpty(), "${p.id}: no theme")
            for (t in p.themes) assertTrue(PuzzleThemes.byId(t) != null, "${p.id}: unknown theme $t")
        }
        for (t in PuzzleThemes.all) {
            val n = puzzles.count { t.id in it.themes }
            assertTrue(n >= 30, "theme ${t.id} has only $n puzzles")
            for (lv in PuzzleLevel.entries.drop(1)) {
                assertTrue(puzzles.any { t.id in it.themes && it.rating in lv }, "theme ${t.id} has no ${lv.label} puzzle")
            }
        }
    }

    @Test fun dailySetIsLargeEnough() = assertTrue(puzzles.count { it.daily } >= 100)
}

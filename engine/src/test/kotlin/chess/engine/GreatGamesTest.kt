package chess.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GreatGamesTest {
    @Test fun everyGameIsLegalAndNotesPointAtRealPlies() {
        for (g in GreatGames.all) {
            val game = Pgn.parse(g.moves)
            assertTrue(game != null, "${g.id}: illegal move text")
            val plies = game.moves.size
            for (p in g.notes.keys) assertTrue(p in 1..plies, "${g.id}: note at ply $p but game has $plies plies")
            if (g.moves.trimEnd().endsWith("#")) assertEquals(GameStatus.CHECKMATE, game.status(), "${g.id} should end in checkmate")
        }
    }

    @Test fun dumpPlies() {
        val sb = StringBuilder()
        for (g in GreatGames.all) {
            sb.append("== ${g.id}\n")
            val game = Pgn.parse(g.moves) ?: continue
            game.san.forEachIndexed { i, s -> sb.append("${i + 1}:${s} ") }
            sb.append("\n")
        }
        java.io.File("build/plies.txt").writeText(sb.toString())
    }
}

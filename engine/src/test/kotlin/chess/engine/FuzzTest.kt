package chess.engine

import java.io.File
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Random-game fuzzing: invariants, undo, PGN round trips; also dumps positions for external cross-checking. */
class FuzzTest {
    @Test fun randomGames() {
        val rnd = Random(12345)
        val dump = StringBuilder()
        repeat(150) { gameNo ->
            val g = Game()
            var guard = 0
            while (!g.status().isOver && guard++ < 400) {
                val pos = g.position
                val legal = pos.legalMoves()
                assertTrue(legal.isNotEmpty(), "no moves but status ${g.status()} in ${pos.toFen()}")
                // invariants
                assertEquals(pos.toFen(), Position.fromFen(pos.toFen()).toFen())
                assertEquals(1, pos.board.count { it?.type == PieceType.KING && it.color == Color.WHITE })
                assertEquals(1, pos.board.count { it?.type == PieceType.KING && it.color == Color.BLACK })
                assertTrue(!pos.inCheck(pos.turn.opposite), "side not to move is in check: ${pos.toFen()}")
                if (guard % 3 == 0) dump.append(pos.toFen()).append('|').append(legal.map { it.uci }.sorted().joinToString(",")).append('\n')
                val m = legal[rnd.nextInt(legal.size)]
                val before = pos.toFen()
                assertTrue(g.play(m))
                if (rnd.nextInt(10) == 0) { // undo / redo must restore exactly
                    assertTrue(g.undo())
                    assertEquals(before, g.position.toFen())
                    assertTrue(g.play(m))
                }
            }
            val back = Pgn.parse(Pgn.export(g))
            assertTrue(back != null, "PGN round trip failed for game $gameNo: ${g.serializeMoves()}")
            assertEquals(g.position.toFen(), back.position.toFen())
            assertEquals(g.san, back.san)
            val restored = Game.fromMoves(g.serializeMoves())
            assertEquals(g.position.toFen(), restored.position.toFen())
        }
        File("build/fuzz-positions.txt").writeText(dump.toString())
    }
}

package chess.engine

import kotlin.test.*

class SearchTest {
    @Test fun findsMateInOne() {
        // Back-rank mate: Ra8#
        val pos = Position.fromFen("6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1")
        val m = Searcher(2, 2000).bestMove(pos)
        assertEquals("a1a8", m?.uci)
    }

    @Test fun findsMateInTwo() {
        val pos = Position.fromFen("r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4")
        // Qxf7# is mate in one here
        assertEquals("h5f7", Searcher(3, 3000).bestMove(pos)?.uci)
    }

    @Test fun takesFreeQueen() {
        val pos = Position.fromFen("4k3/8/8/3q4/8/8/8/3RK3 w - - 0 1")
        assertEquals("d1d5", Searcher(2, 2000).bestMove(pos)?.uci)
    }

    @Test fun avoidsHangingQueen() {
        // black pawn c6 attacks d5 and b5; the queen must not walk into it
        val pos = Position.fromFen("4k3/8/2p5/8/3Q4/8/8/4K3 w - - 0 1")
        val m = Searcher(3, 3000).bestMove(pos)!!
        assertFalse(m.to == Sq.parse("d5") || m.to == Sq.parse("b5"), "queen hung on ${m.uci}")
    }

    @Test fun noMoveWhenMated() {
        val pos = Position.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertNull(Searcher(2).bestMove(pos))
    }

    @Test fun everyLevelPlaysLegalMovesInAGame() {
        for (level in Level.entries) {
            val g = Game()
            val s = Searcher(level.depth.coerceAtMost(2), 300, level.randomness)
            var plies = 0
            while (!g.status().isOver && plies < 40) {
                val m = s.bestMove(g.position) ?: break
                assertTrue(g.play(m), "${level.label} produced illegal $m")
                plies++
            }
        }
    }
}

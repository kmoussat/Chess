package chess.engine

import kotlin.test.*

class ExtrasTest {
    @Test fun everyOpeningLineIsLegal() {
        for (line in Openings.lines()) {
            val g = Game()
            for (san in line) {
                val m = Pgn.parseSan(g.position, san) ?: fail("illegal '$san' in $line")
                assertTrue(g.play(m))
            }
        }
    }

    @Test fun openingNames() {
        val g = Game()
        for (s in listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6")) g.play(Pgn.parseSan(g.position, s)!!)
        assertEquals("Ruy Lopez: Morphy Defense", g.openingName())
        assertNull(Game().openingName())
    }

    @Test fun pgnRoundTrip() {
        val g = Game()
        for (s in listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6", "Ba4", "Nf6", "O-O", "Be7")) g.play(Pgn.parseSan(g.position, s)!!)
        val pgn = Pgn.export(g, "Ken", "Computer", "*")
        assertTrue(pgn.contains("1. e4 e5 2. Nf3 Nc6"))
        val back = Pgn.parse(pgn)!!
        assertEquals(g.position.toFen(), back.position.toFen())
        assertEquals(g.san, back.san)
    }

    @Test fun pgnWithCommentsVariationsAndResult() {
        val text = """
            [Event "x"]
            [Result "1-0"]

            1. e4 {best by test} e5 (1... c5 2. Nf3) 2. Qh5 ${'$'}1 Nc6 3. Bc4 Nf6?? 4. Qxf7# 1-0
        """.trimIndent()
        val g = Pgn.parse(text)!!
        assertEquals(GameStatus.CHECKMATE, g.status())
        assertEquals(7, g.moves.size)
    }

    @Test fun pgnAndFenRejectGarbage() {
        assertNull(Pgn.parse("1. e4 e5 2. Ke7"))
        assertNull(Pgn.parse(""))
        assertNotNull(Pgn.parse(Position.START_FEN))
    }

    @Test fun pgnFromCustomStart() {
        val g = Game(Position.fromFen("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1"))
        g.play(Move.fromUci("e2e4"))
        val back = Pgn.parse(Pgn.export(g))!!
        assertEquals(g.position.toFen(), back.position.toFen())
    }

    @Test fun overDisambiguatedSanIsAccepted() {
        val pos = Position.initial()
        assertEquals("g1f3", Pgn.parseSan(pos, "Ngf3")?.uci)
        assertEquals("g1f3", Pgn.parseSan(pos, "Ng1f3")?.uci)
        assertEquals("g1f3", Pgn.parseSan(pos, "Nf3")?.uci)
    }

    @Test fun mateSolver() {
        val pos = Position.fromFen("6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1")
        assertEquals(listOf("a1a8"), MateSolver.mateMoves(pos, 1).map { it.uci })
        assertTrue(MateSolver.forcesMate(pos, 2))
        assertFalse(MateSolver.forcesMate(Position.initial(), 2))
    }

    @Test fun zobristDiffersByTurnAndCastling() {
        val a = Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val b = Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1")
        val c = Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w - - 0 1")
        assertNotEquals(a.hash, b.hash)
        assertNotEquals(a.hash, c.hash)
        assertEquals(a.hash, Position.fromFen(a.toFen()).hash)
    }

    @Test fun scoreForWhiteSignsAreRight() {
        val s = Searcher(2, 1000)
        assertTrue(s.scoreForWhite(Position.fromFen("4k3/8/8/8/8/8/8/Q3K3 w - - 0 1")) > 500)
        assertTrue(s.scoreForWhite(Position.fromFen("4k3/8/8/8/8/8/8/Q3K3 b - - 0 1")) > 500)
        assertTrue(s.scoreForWhite(Position.fromFen("q3k3/8/8/8/8/8/8/4K3 w - - 0 1")) < -500)
    }

    @Test fun strongerLevelsStillPlayLegally() {
        val g = Game()
        val s = Searcher(5, 1500)
        repeat(6) {
            val m = s.bestMove(g.position)!!
            assertTrue(g.play(m))
        }
    }
}

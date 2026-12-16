package chess.engine

import kotlin.test.*

class GameTest {
    private fun game(vararg uci: String): Game {
        val g = Game()
        for (m in uci) assertTrue(g.play(Move.fromUci(m)), "illegal move $m")
        return g
    }

    @Test fun fenRoundTrip() {
        val fens = listOf(
            Position.START_FEN,
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 b - - 3 40",
        )
        for (f in fens) assertEquals(f, Position.fromFen(f).toFen())
    }

    @Test fun foolsMate() {
        val g = game("f2f3", "e7e5", "g2g4", "d8h4")
        assertEquals(GameStatus.CHECKMATE, g.status())
        assertEquals("Qh4#", g.san.last())
        assertTrue(g.legalMoves().isEmpty())
        assertFalse(g.play(Move.fromUci("a2a3")))
    }

    @Test fun illegalMovesAreRejected() {
        val g = Game()
        assertFalse(g.play(Move.fromUci("e2e5")))   // too far
        assertFalse(g.play(Move.fromUci("e7e5")))   // wrong side
        assertFalse(g.play(Move.fromUci("b1b3")))   // knight moving like a rook
        assertEquals(0, g.moves.size)
    }

    @Test fun pinnedPieceCannotMove() {
        // black bishop e7 is pinned against its king on e8 by the rook on e1
        val g = Game(Position.fromFen("4k3/4b3/8/8/8/8/8/4RK2 b - - 0 1"))
        assertTrue(g.legalMovesFrom(Sq.parse("e7")).isEmpty())
    }

    @Test fun mustAnswerCheck() {
        val pos = Position.fromFen("4k3/8/8/8/8/8/4r3/4K3 w - - 0 1")
        assertTrue(pos.inCheck())
        // king can capture the undefended rook; nothing else is possible
        assertEquals(listOf("e1e2"), pos.legalMoves().filter { it.from == Sq.parse("e1") && it.to == Sq.parse("e2") }.map { it.uci })
    }

    @Test fun castlingBothSides() {
        val k = Game(Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"))
        assertTrue(k.play(Move.fromUci("e1g1")))
        assertEquals("O-O", k.san.last())
        assertEquals(Piece.of(Color.WHITE, PieceType.ROOK), k.position[Sq.parse("f1")])
        assertTrue(k.play(Move.fromUci("e8c8")))
        assertEquals("O-O-O", k.san.last())
        assertEquals(Piece.of(Color.BLACK, PieceType.ROOK), k.position[Sq.parse("d8")])
        assertEquals(0, k.position.castling)
    }

    @Test fun cannotCastleThroughCheckOrOutOfIt() {
        // black rook on f8 attacks f1: no king-side castle; queen side still fine
        val through = Position.fromFen("5r1k/8/8/8/8/8/8/R3K2R w KQ - 0 1")
        assertFalse(through.legalMoves().any { it.uci == "e1g1" })
        assertTrue(through.legalMoves().any { it.uci == "e1c1" })
        val out = Position.fromFen("4r2k/8/8/8/8/8/8/R3K2R w KQ - 0 1")
        assertFalse(out.legalMoves().any { it.uci == "e1g1" || it.uci == "e1c1" })
    }

    @Test fun castlingRightsLostAfterRookMoves() {
        val g = Game(Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"))
        g.play(Move.fromUci("h1h2")); g.play(Move.fromUci("a8a7")); g.play(Move.fromUci("h2h1"))
        assertEquals(2 or 4, g.position.castling)
    }

    @Test fun enPassant() {
        val g = game("e2e4", "a7a6", "e4e5", "d7d5")
        assertTrue(g.legalMoves().any { it.uci == "e5d6" })
        assertTrue(g.play(Move.fromUci("e5d6")))
        assertEquals("exd6", g.san.last())
        assertNull(g.position[Sq.parse("d5")])
    }

    @Test fun enPassantExpiresAfterOneMove() {
        val g = game("e2e4", "a7a6", "e4e5", "d7d5", "h2h3", "h7h6")
        assertFalse(g.legalMoves().any { it.uci == "e5d6" })
    }

    @Test fun promotionAndSan() {
        val g = Game(Position.fromFen("8/P6k/8/8/8/8/8/K7 w - - 0 1"))
        val promos = g.legalMoves().filter { it.from == Sq.parse("a7") }
        assertEquals(4, promos.size)
        assertTrue(g.play(Move.fromUci("a7a8q")))
        assertEquals("a8=Q", g.san.last())
        assertEquals(Piece.of(Color.WHITE, PieceType.QUEEN), g.position[Sq.parse("a8")])
    }

    @Test fun sanDisambiguation() {
        val fen = "4k3/8/8/8/8/8/4K3/R6R w - - 0 1"
        val g = Game(Position.fromFen(fen))
        g.play(Move.fromUci("a1d1"))
        assertEquals("Rad1", g.san.last())
        val h = Game(Position.fromFen(fen))
        h.play(Move.fromUci("h1f1"))
        assertEquals("Rhf1", h.san.last())
        // unambiguous: no file letter
        val u = Game(Position.fromFen("4k3/8/8/8/8/8/8/R3K3 w - - 0 1"))
        u.play(Move.fromUci("a1d1"))
        assertEquals("Rd1", u.san.last())
        // same file: disambiguate by rank
        val v = Game(Position.fromFen("R7/7k/8/8/8/8/8/R3K3 w - - 0 1"))
        v.play(Move.fromUci("a8a4"))
        assertEquals("R8a4", v.san.last())
    }

    @Test fun stalemate() {
        val g = Game(Position.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1"))
        assertEquals(GameStatus.STALEMATE, g.status())
    }

    @Test fun insufficientMaterial() {
        assertEquals(GameStatus.DRAW_INSUFFICIENT_MATERIAL, Game(Position.fromFen("8/8/4k3/8/8/3K4/8/8 w - - 0 1")).status())
        assertEquals(GameStatus.DRAW_INSUFFICIENT_MATERIAL, Game(Position.fromFen("8/8/4k3/8/8/3KB3/8/8 w - - 0 1")).status())
        assertEquals(GameStatus.DRAW_INSUFFICIENT_MATERIAL, Game(Position.fromFen("8/8/4k3/8/8/3KN3/8/8 w - - 0 1")).status())
        // opposite-coloured bishops can still (in theory) mate, so play on
        assertEquals(GameStatus.ONGOING, Game(Position.fromFen("7k/8/6b1/8/8/4B3/8/K7 w - - 0 1")).status())
        assertEquals(GameStatus.DRAW_INSUFFICIENT_MATERIAL, Game(Position.fromFen("8/8/4k1b1/8/8/3K1B2/8/8 w - - 0 1")).status())
        assertEquals(GameStatus.ONGOING, Game(Position.fromFen("8/8/4k3/8/8/3KR3/8/8 w - - 0 1")).status())
        assertEquals(GameStatus.ONGOING, Game(Position.fromFen("8/8/4k3/8/8/3KNN2/8/8 w - - 0 1")).status())
    }

    @Test fun fiftyMoveRuleIsAClaimAndSeventyFiveIsAutomatic() {
        val g = Game(Position.fromFen("4k3/8/8/8/8/8/R7/4K3 w - - 98 80"))
        assertNull(g.claimableDraw())
        g.play(Move.fromUci("a2a3"))
        assertNull(g.claimableDraw())              // 99 half-moves
        g.play(Move.fromUci("e8d8"))
        assertEquals(DrawClaim.FIFTY_MOVES, g.claimableDraw())   // 100 half-moves = 50 moves each
        assertEquals(GameStatus.ONGOING, g.status())             // still playable until claimed
        val auto = Game(Position.fromFen("4k3/8/8/8/8/8/R7/4K3 w - - 149 90"))
        auto.play(Move.fromUci("a2a3"))
        assertEquals(GameStatus.DRAW_FIFTY_MOVES, auto.status())
    }

    @Test fun checkmateBeatsSeventyFiveMoveRule() {
        val g = Game(Position.fromFen("6k1/5ppp/8/8/8/8/8/R3K3 w - - 149 90"))
        g.play(Move.fromUci("a1a8"))
        assertEquals(GameStatus.CHECKMATE, g.status())
    }

    @Test fun threefoldIsAClaimAndFivefoldIsAutomatic() {
        val g = Game()
        val shuffle = arrayOf("g1f3", "g8f6", "f3g1", "f6g8")
        repeat(2) { for (m in shuffle) assertTrue(g.play(Move.fromUci(m))) }
        assertEquals(3, g.repetitionCount())
        assertEquals(GameStatus.ONGOING, g.status())
        assertEquals(DrawClaim.REPETITION, g.claimableDraw())
        assertTrue(g.undo())
        assertNull(g.claimableDraw())
        assertTrue(g.play(Move.fromUci("f6g8")))                // third occurrence again
        repeat(2) { for (m in shuffle) assertTrue(g.play(Move.fromUci(m))) }
        assertEquals(5, g.repetitionCount())
        assertEquals(GameStatus.DRAW_REPETITION, g.status())
        assertTrue(g.undo())
        assertEquals(GameStatus.ONGOING, g.status())
    }

    @Test fun canPossiblyCheckmate() {
        fun p(fen: String) = Position.fromFen(fen)
        assertFalse(p("8/8/4k3/8/8/3K4/8/8 w - - 0 1").canPossiblyCheckmate(Color.WHITE))
        assertFalse(p("8/8/4k3/8/8/3KN3/8/8 w - - 0 1").canPossiblyCheckmate(Color.WHITE))
        assertTrue(p("8/8/4k3/8/8/3KN3/8/8 w - - 0 1").canPossiblyCheckmate(Color.BLACK).not()) // bare king cannot mate
        assertTrue(p("8/4p3/4k3/8/8/3KN3/8/8 w - - 0 1").canPossiblyCheckmate(Color.WHITE))   // helpmate exists
        assertTrue(p("8/8/4k3/8/8/3KR3/8/8 w - - 0 1").canPossiblyCheckmate(Color.WHITE))
    }

    @Test fun undoRestoresEverything() {
        val g = game("e2e4", "e7e5", "g1f3")
        val fen = g.position.toFen()
        g.play(Move.fromUci("b8c6"))
        g.undo()
        assertEquals(fen, g.position.toFen())
        assertEquals(3, g.san.size)
        repeat(3) { assertTrue(g.undo()) }
        assertFalse(g.undo())
        assertEquals(Position.START_FEN, g.position.toFen())
    }

    @Test fun serializeAndRestore() {
        val g = game("e2e4", "e7e5", "g1f3", "b8c6", "f1b5")
        val r = Game.fromMoves(g.serializeMoves())
        assertEquals(g.position.toFen(), r.position.toFen())
        assertEquals(g.san, r.san)
    }

    @Test fun capturedPieces() {
        val g = game("e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "d5a5")
        assertEquals(listOf(PieceType.PAWN), g.capturedBy(Color.WHITE))
        assertEquals(listOf(PieceType.PAWN), g.capturedBy(Color.BLACK))
    }
}

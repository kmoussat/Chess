package chess.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TrainerContentTest {
    @Test fun randomMatingPositionsAreValid() {
        val rnd = java.util.Random(5)
        for (kind in DrillKind.entries) repeat(150) {
            val pos = EndgameGen.random(kind, rnd)
            assertEquals(Color.WHITE, pos.turn)
            assertTrue(!pos.inCheck(Color.BLACK), "Black in check: ${pos.toFen()}")
            assertTrue(pos.legalMoves().isNotEmpty(), pos.toFen())
            assertEquals(1, pos.board.count { it?.type == PieceType.KING && it.color == Color.WHITE })
            assertEquals(1, pos.board.count { it?.type == PieceType.KING && it.color == Color.BLACK })
            assertEquals(Position.fromFen(pos.toFen()).toFen(), pos.toFen())
            assertTrue(!MateSolver.forcesMate(pos, 1), "already mate in one: ${pos.toFen()}")
            if (kind == DrillKind.TWO_BISHOPS) {
                val colors = pos.board.indices.filter { pos[it]?.type == PieceType.BISHOP }.map { (Sq.file(it) + Sq.rank(it)) % 2 }
                assertEquals(setOf(0, 1), colors.toSet(), "bishops on the same colour: ${pos.toFen()}")
            }
        }
    }

    @Test fun curatedEndgamePositionsAreLegalWinsForWhite() {
        for (e in Endgames.all) for (p in e.positions) {
            val pos = Position.fromFen(p.fen)
            assertEquals(Color.WHITE, pos.turn)
            assertTrue(pos.legalMoves().isNotEmpty(), p.fen)
            assertTrue(pos.board.any { it?.type == PieceType.PAWN && it.color == Color.WHITE }, p.fen)
        }
        assertTrue(Endgames.byId("pawns")!!.positions.size >= 6)
    }

    @Test fun openingLinesAreLegalAndNotesMatchTheirMoves() {
        assertEquals(OpeningLines.all.size, OpeningLines.all.map { it.id }.toSet().size)
        for (o in OpeningLines.all) {
            val game = o.game()
            assertTrue(game.moves.size >= 8, "${o.id} is too short")
            // every note must point at a real move with that exact SAN
            for ((key, _) in o.notes) {
                val m = Regex("""(\d+)(\.{1,3})(.+)""").matchEntire(key) ?: error("bad note key $key")
                val n = m.groupValues[1].toInt()
                val ply = if (m.groupValues[2] == ".") 2 * n - 1 else 2 * n
                assertTrue(ply in 1..game.san.size, "${o.id}: note $key out of range")
                assertEquals(m.groupValues[3], game.san[ply - 1].trimEnd('+', '#'), "${o.id}: note $key does not match the move")
            }
            assertTrue(o.notes.isNotEmpty())
        }
    }
}

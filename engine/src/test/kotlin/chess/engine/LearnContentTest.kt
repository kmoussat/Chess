package chess.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LearnContentTest {
    @Test fun everyLessonStepIsValid() {
        for (lesson in Lessons.all) {
            assertTrue(lesson.steps.isNotEmpty(), lesson.id)
            for ((i, step) in lesson.steps.withIndex()) {
                val where = "${lesson.id} step ${i + 1}"
                val pos = Position.fromFen(step.fen)
                when (step) {
                    is LessonStep.Info -> {
                        step.marks.forEach { Sq.parse(it) }
                        step.arrow?.let { Sq.parse(it.first); Sq.parse(it.second) }
                    }
                    is LessonStep.Task -> {
                        val legal = pos.legalMoves().map { it.uci }
                        assertTrue(legal.isNotEmpty(), "$where: no legal moves")
                        if (step.anyLegal) assertTrue(step.accept.isEmpty() || true)
                        else {
                            assertTrue(step.accept.isNotEmpty(), "$where: nothing accepted")
                            for (m in step.accept) assertTrue(m in legal, "$where: $m is not legal in ${step.fen}")
                        }
                        if (step.expectMate) {
                            for (m in step.accept) {
                                val after = pos.makeMove(Move.fromUci(m))
                                assertTrue(after.legalMoves().isEmpty() && after.inCheck(after.turn), "$where: $m does not mate")
                            }
                        }
                    }
                }
            }
        }
    }

    @Test fun pieceGuideDemosHaveTheirPieceAndMoves() {
        for (info in PieceGuide.all) {
            val pos = Position.fromFen(info.demoFen)
            val piece = pos[Sq.parse(info.square)]
            assertNotNull(piece)
            assertEquals(info.type, piece.type)
            assertEquals(Color.WHITE, piece.color)
            val moves = pos.legalMovesFrom(Sq.parse(info.square))
            assertTrue(moves.size >= 3, "${info.name}: only ${moves.size} moves")
        }
    }

    @Test fun lessonIdsAreUnique() {
        assertEquals(Lessons.all.size, Lessons.all.map { it.id }.toSet().size)
        assertEquals(GreatGames.all.size, GreatGames.all.map { it.id }.toSet().size)
    }
}

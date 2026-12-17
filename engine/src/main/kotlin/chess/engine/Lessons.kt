package chess.engine

/** One screen of a lesson: either an explanation on a board, or a small exercise the learner plays. */
sealed interface LessonStep {
    val text: String
    val fen: String

    /** Squares to mark (as dots) and an optional arrow, e.g. "e2" to "e4". */
    data class Info(
        override val text: String,
        override val fen: String,
        val marks: List<String> = emptyList(),
        val arrow: Pair<String, String>? = null,
    ) : LessonStep

    /**
     * An exercise. The learner must play one of the [accept] moves (long algebraic, e.g. "e2e4"), or any
     * legal move when [anyLegal] is true. [hint] is shown after a wrong try.
     */
    data class Task(
        override val text: String,
        override val fen: String,
        val accept: List<String> = emptyList(),
        val anyLegal: Boolean = false,
        val hint: String,
        val success: String,
        val expectMate: Boolean = false,
        val marks: List<String> = emptyList(),
    ) : LessonStep
}

data class Lesson(val id: String, val title: String, val summary: String, val steps: List<LessonStep>)

object Lessons {
    private const val START = Position.START_FEN

    val all: List<Lesson> by Tr.localized { buildAll() }

    private fun buildAll(): List<Lesson> = listOf(
        Lesson(
            "board", Tr.t("lesson_board_title", "The board and the armies"), Tr.t("lesson_board_summary", "Squares, files, ranks and how the pieces start."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_board_1_text", "A chess board has 64 squares, 8 by 8, in light and dark colours. The columns are called files (a to h) and the rows are called ranks (1 to 8)."),
                    START,
                ),
                LessonStep.Info(
                    Tr.t("lesson_board_2_text", "Each side has 16 pieces: eight pawns, two rooks, two knights, two bishops, a queen and a king. White always moves first."),
                    START, marks = listOf("a1", "b1", "c1", "d1", "e1", "f1", "g1", "h1"),
                ),
                LessonStep.Info(
                    Tr.t("lesson_board_3_text", "Set up the board so there is a light square in each player's right-hand corner. The queen goes on her own colour: the white queen on a light square (d1), the black queen on a dark square (d8)."),
                    START, marks = listOf("h1", "d1", "d8"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_board_4_text", "Let's make a first move. Move the pawn in front of the king two squares forward: e2 to e4."),
                    START, accept = listOf("e2e4"),
                    hint = Tr.t("lesson_board_4_hint", "Touch the pawn on e2, then the square e4, or drag it there."),
                    success = Tr.t("lesson_board_4_success", "That is the most popular first move in chess. It claims the centre of the board."),
                ),
            ),
        ),
        Lesson(
            "pawn", Tr.t("lesson_pawn_title", "The pawn"), Tr.t("lesson_pawn_summary", "Small, but it can become a queen."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_pawn_1_text", "Pawns move straight forward, one square at a time. Pawns can never move backwards."),
                    "4k3/8/8/8/8/8/4P3/4K3 w - - 0 1", marks = listOf("e3"),
                ),
                LessonStep.Info(
                    Tr.t("lesson_pawn_2_text", "On its very first move, a pawn may move two squares forward instead of one."),
                    "4k3/8/8/8/8/8/4P3/4K3 w - - 0 1", marks = listOf("e3", "e4"), arrow = "e2" to "e4",
                ),
                LessonStep.Task(
                    Tr.t("lesson_pawn_3_text", "Try it: move the pawn two squares."),
                    "4k3/8/8/8/8/8/4P3/4K3 w - - 0 1", accept = listOf("e2e4"),
                    hint = Tr.t("lesson_pawn_3_hint", "Move the pawn from e2 up to e4."), success = Tr.t("lesson_pawn_3_success", "Well done."),
                ),
                LessonStep.Info(
                    Tr.t("lesson_pawn_4_text", "Pawns capture differently from how they move: they capture one square diagonally forward. Here the pawn can take on d3 or f3."),
                    "4k3/8/8/8/8/3p1p2/4P3/4K3 w - - 0 1", marks = listOf("d3", "f3"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_pawn_5_text", "Capture one of the black pawns with your pawn."),
                    "4k3/8/8/8/8/3p1p2/4P3/4K3 w - - 0 1", accept = listOf("e2d3", "e2f3"),
                    hint = Tr.t("lesson_pawn_5_hint", "Pawns capture diagonally. Take the pawn on d3 or on f3."), success = Tr.t("lesson_pawn_5_success", "Captured. Remember: pawns capture diagonally, not straight ahead."),
                ),
                LessonStep.Info(
                    Tr.t("lesson_pawn_6_text", "A pawn can't capture straight ahead. If another piece is directly in front of it, it is blocked and cannot move at all."),
                    "4k3/8/8/8/4p3/4P3/8/4K3 w - - 0 1",
                ),
                LessonStep.Task(
                    Tr.t("lesson_pawn_7_text", "When a pawn reaches the far end of the board it is promoted: it becomes a queen, rook, bishop or knight. Promote the pawn."),
                    "7k/P7/8/8/8/8/8/K7 w - - 0 1", accept = listOf("a7a8q", "a7a8r", "a7a8b", "a7a8n"),
                    hint = Tr.t("lesson_pawn_7_hint", "Move the pawn from a7 to a8."), success = Tr.t("lesson_pawn_7_success", "Promotion! Most players choose a queen, the strongest piece."),
                ),
            ),
        ),
        Lesson(
            "rook", Tr.t("lesson_rook_title", "The rook"), Tr.t("lesson_rook_summary", "Slides in straight lines."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_rook_1_text", "The rook moves any number of squares in a straight line, along a file or a rank. It cannot jump over other pieces."),
                    "4k3/8/8/8/3R4/8/8/4K3 w - - 0 1", marks = listOf("d1", "d2", "d3", "d5", "d6", "d7", "d8", "a4", "b4", "c4", "e4", "f4", "g4", "h4"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_rook_2_text", "Capture the black pawn on g4 with your rook."),
                    "4k3/8/8/8/3R2p1/8/8/4K3 w - - 0 1", accept = listOf("d4g4"),
                    hint = Tr.t("lesson_rook_2_hint", "Slide the rook along the 4th rank to g4."), success = Tr.t("lesson_rook_2_success", "Rooks capture the same way they move: the rook lands on the captured piece's square."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_rook_3_text", "Rooks are strong on open lines. Give check to the black king with your rook."),
                    "4k3/8/8/8/3R4/8/8/4K3 w - - 0 1", accept = listOf("d4d8", "d4e4"),
                    hint = Tr.t("lesson_rook_3_hint", "Try the 8th rank (d8) or the e-file (e4): the king is on e8."), success = Tr.t("lesson_rook_3_success", "Check! The king is attacked."),
                ),
            ),
        ),
        Lesson(
            "bishop", Tr.t("lesson_bishop_title", "The bishop"), Tr.t("lesson_bishop_summary", "Slides diagonally and stays on one colour."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_bishop_1_text", "The bishop moves any number of squares diagonally. A bishop always stays on the same colour of square it started on, so each side has one light-squared and one dark-squared bishop."),
                    "4k3/8/8/8/3B4/8/8/4K3 w - - 0 1", marks = listOf("a1", "b2", "c3", "e5", "f6", "g7", "h8", "a7", "b6", "c5", "e3", "f2", "g1"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_bishop_2_text", "Capture the black pawn on g7 with your bishop."),
                    "4k3/6p1/8/8/3B4/8/8/4K3 w - - 0 1", accept = listOf("d4g7"),
                    hint = Tr.t("lesson_bishop_2_hint", "Follow the long diagonal up and to the right to g7."), success = Tr.t("lesson_bishop_2_success", "A bishop on a long open diagonal is powerful."),
                ),
            ),
        ),
        Lesson(
            "queen", Tr.t("lesson_queen_title", "The queen"), Tr.t("lesson_queen_summary", "The strongest piece: a rook and a bishop in one."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_queen_1_text", "The queen combines the moves of the rook and the bishop: any number of squares in a straight line or diagonally. She is worth about nine pawns."),
                    "4k3/8/8/8/3Q4/8/8/4K3 w - - 0 1",
                    marks = listOf("d1", "d2", "d3", "d5", "d6", "d7", "d8", "a4", "b4", "c4", "e4", "f4", "g4", "h4", "a1", "b2", "c3", "e5", "f6", "g7", "h8", "a7", "b6", "c5", "e3", "f2", "g1"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_queen_2_text", "Capture the black rook on f2 with your queen."),
                    "4k3/8/8/8/3Q4/8/5r2/4K3 w - - 0 1", accept = listOf("d4f2"),
                    hint = Tr.t("lesson_queen_2_hint", "The rook is on the diagonal down and to the right of the queen."), success = Tr.t("lesson_queen_2_success", "The queen reaches almost anywhere, but do not risk her carelessly."),
                ),
            ),
        ),
        Lesson(
            "knight", Tr.t("lesson_knight_title", "The knight"), Tr.t("lesson_knight_summary", "The only piece that jumps."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_knight_1_text", "The knight moves in an 'L': two squares in one direction and then one square sideways. It is the only piece that can jump over others."),
                    "4k3/8/8/8/3N4/8/8/4K3 w - - 0 1", marks = listOf("b3", "b5", "c2", "c6", "e2", "e6", "f3", "f5"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_knight_2_text", "Knights are best developed towards the centre. Jump one of your knights out: b1 to c3 or g1 to f3."),
                    START, accept = listOf("b1c3", "g1f3"),
                    hint = Tr.t("lesson_knight_2_hint", "Pick the knight on b1 or g1 and move it forward to c3 or f3."), success = Tr.t("lesson_knight_2_success", "Knights can jump over their own pawns, so they can come out before the others."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_knight_3_text", "A knight can attack two pieces at once, called a fork. Play Nd6+ to attack the king and the rook together."),
                    "4k3/1r6/8/8/2N5/8/8/4K3 w - - 0 1", accept = listOf("c4d6"),
                    hint = Tr.t("lesson_knight_3_hint", "The knight on c4 can jump to d6, which attacks e8 and b7."), success = Tr.t("lesson_knight_3_success", "A fork! The king must move, then the knight takes the rook."),
                ),
            ),
        ),
        Lesson(
            "king", Tr.t("lesson_king_title", "The king"), Tr.t("lesson_king_summary", "The most important piece, but the slowest."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_king_1_text", "The king moves one square in any direction. If your king is trapped and attacked, you lose the game, so protect it."),
                    "4k3/8/8/8/3K4/8/8/8 w - - 0 1", marks = listOf("c3", "d3", "e3", "c4", "e4", "c5", "d5", "e5"),
                ),
                LessonStep.Info(
                    Tr.t("lesson_king_2_text", "A king may never move to a square that is attacked. Here the black pawn on d6 attacks c5 and e5, so the white king may not go there. The kings may also never stand next to each other."),
                    "4k3/8/3p4/8/3K4/8/8/8 w - - 0 1", marks = listOf("c5", "e5"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_king_3_text", "Move your king to any safe square."),
                    "4k3/8/3p4/8/3K4/8/8/8 w - - 0 1", anyLegal = true,
                    hint = Tr.t("lesson_king_3_hint", "Avoid c5 and e5. Pick a square next to the king that is not attacked."), success = Tr.t("lesson_king_3_success", "Good. The game would not let you step onto an attacked square."),
                ),
            ),
        ),
        Lesson(
            "check", Tr.t("lesson_check_title", "Check, checkmate and stalemate"), Tr.t("lesson_check_summary", "How games are won and drawn."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_check_1_text", "When a king is attacked it is in check. You must always answer a check. There are three ways: move the king, block the attack, or capture the attacker. Here the rook on h1 gives check."),
                    "4k3/8/8/8/8/8/8/4K2r w - - 0 1", marks = listOf("f1", "g1"), arrow = "h1" to "e1",
                ),
                LessonStep.Task(
                    Tr.t("lesson_check_2_text", "You are in check. Move your king out of the attack."),
                    "4k3/8/8/8/8/8/8/4K2r w - - 0 1", anyLegal = true,
                    hint = Tr.t("lesson_check_2_hint", "Step off the first rank, for example to e2, d2 or f2."), success = Tr.t("lesson_check_2_success", "Right, the king escapes."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_check_3_text", "Black's rook on a1 checks your king. Answer by capturing the rook."),
                    "4k3/8/8/8/8/8/R7/r3K3 w - - 0 1", accept = listOf("a2a1"),
                    hint = Tr.t("lesson_check_3_hint", "Your rook on a2 stands right next to the attacker."), success = Tr.t("lesson_check_3_success", "Captured the checking piece."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_check_4_text", "Checkmate means the king is in check and cannot escape. That ends the game. The black king is boxed in by its own pawns. Deliver checkmate."),
                    "6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1", accept = listOf("a1a8"), expectMate = true,
                    hint = Tr.t("lesson_check_4_hint", "Slide the rook to the back rank: a8."), success = Tr.t("lesson_check_4_success", "Checkmate! This is called a back-rank mate."),
                ),
                LessonStep.Info(
                    Tr.t("lesson_check_5_text", "Stalemate: if the player to move is not in check but has no legal move, the game is a draw. Here Black to move has no legal move and is not in check. Always leave your opponent a move when you are winning!"),
                    "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1",
                ),
            ),
        ),
        Lesson(
            "special", Tr.t("lesson_special_title", "Special moves"), Tr.t("lesson_special_summary", "Castling, en passant and promotion."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_special_1_text", "Castling moves the king two squares towards a rook, and the rook jumps to the other side of the king. It is the only move where two pieces move at once. It is allowed only if neither piece has moved, nothing stands between them, and the king does not pass through or land on an attacked square, and is not in check."),
                    "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", marks = listOf("g1", "c1"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_special_2_text", "Castle on either side."),
                    "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", accept = listOf("e1g1", "e1c1"),
                    hint = Tr.t("lesson_special_2_hint", "Move the king two squares: e1 to g1 (short) or e1 to c1 (long)."), success = Tr.t("lesson_special_2_success", "Castled. The king is safer and the rook is in play."),
                ),
                LessonStep.Info(
                    Tr.t("lesson_special_3_text", "En passant is a special pawn capture. If a pawn moves two squares and lands next to an enemy pawn, that enemy pawn may capture it as if it had moved only one square. It must be done immediately, or the chance is gone."),
                    "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2", marks = listOf("d6"), arrow = "e5" to "d6",
                ),
                LessonStep.Task(
                    Tr.t("lesson_special_4_text", "Black just played d7 to d5. Capture it en passant."),
                    "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2", accept = listOf("e5d6"),
                    hint = Tr.t("lesson_special_4_hint", "Move your pawn on e5 diagonally to d6."), success = Tr.t("lesson_special_4_success", "En passant! The black pawn on d5 is removed."),
                ),
            ),
        ),
        Lesson(
            "values", Tr.t("lesson_values_title", "What are pieces worth?"), Tr.t("lesson_values_summary", "Trading wisely."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_values_1_text", "Pieces are given points to help you judge trades: pawn 1, knight 3, bishop 3, rook 5, queen 9. The king cannot be traded, so it has no value. Trade a lesser piece for a greater one, not the other way around."),
                    START,
                ),
                LessonStep.Task(
                    Tr.t("lesson_values_2_text", "Your bishop can capture a pawn on h3 or the queen on b5. Take the more valuable piece."),
                    "4k3/8/8/1q6/8/7p/8/4KB2 w - - 0 1", accept = listOf("f1b5"),
                    hint = Tr.t("lesson_values_2_hint", "A queen is worth nine pawns. Take the queen on b5."), success = Tr.t("lesson_values_2_success", "You won the queen for free, and gave check as well."),
                ),
            ),
        ),
        Lesson(
            "opening", Tr.t("lesson_opening_title", "Opening principles"), Tr.t("lesson_opening_summary", "How to start a game well."),
            listOf(
                LessonStep.Info(
                    Tr.t("lesson_opening_1_text", "Three simple rules for the opening: control the centre, develop your pieces, and castle to keep your king safe. Do not move the same piece twice without a reason, and do not bring out the queen too early."),
                    START, marks = listOf("d4", "e4", "d5", "e5"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_opening_2_text", "Control the centre with a pawn: play e4 or d4."),
                    START, accept = listOf("e2e4", "d2d4"),
                    hint = Tr.t("lesson_opening_2_hint", "Move the pawn in front of the king or the queen two squares."), success = Tr.t("lesson_opening_2_success", "Pawns in the centre give your pieces space."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_opening_3_text", "Develop a knight towards the centre."),
                    "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2", accept = listOf("g1f3", "b1c3"),
                    hint = Tr.t("lesson_opening_3_hint", "Bring a knight out to f3 or c3."), success = Tr.t("lesson_opening_3_success", "Knight f3 also attacks the black pawn on e5."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_opening_4_text", "Your pieces are developed. Now castle to put your king safe."),
                    "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 6 5", accept = listOf("e1g1"),
                    hint = Tr.t("lesson_opening_4_hint", "Move the king two squares towards the h-file: e1 to g1."), success = Tr.t("lesson_opening_4_success", "Castled. A king in the centre is often in danger."),
                ),
            ),
        ),
        Lesson(
            "mates", Tr.t("lesson_mates_title", "Basic checkmates"), Tr.t("lesson_mates_summary", "Patterns every player should know."),
            listOf(
                LessonStep.Task(
                    Tr.t("lesson_mates_1_text", "Scholar's mate is a beginner's trap. The queen and bishop both attack f7. Deliver mate."),
                    "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4", accept = listOf("h5f7"), expectMate = true,
                    hint = Tr.t("lesson_mates_1_hint", "The queen on h5 can capture the pawn on f7. It is protected by the bishop."), success = Tr.t("lesson_mates_1_success", "Scholar's mate in four moves. To defend, guard f7 early, for example with ...Nf6 at the right moment or ...g6."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_mates_2_text", "Another back-rank mate: the black king is shut in by its own pawns. Mate with the rook."),
                    "6k1/5ppp/8/8/8/8/8/3RK3 w - - 0 1", accept = listOf("d1d8"), expectMate = true,
                    hint = Tr.t("lesson_mates_2_hint", "Slide the rook up the open d-file to d8."), success = Tr.t("lesson_mates_2_success", "Back-rank mate. Make 'luft' (an escape square) for your own king by moving a pawn early."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_mates_3_text", "Queen and king can mate together. The queen is protected by your king. Deliver mate."),
                    "7k/8/5K2/8/8/8/8/6Q1 w - - 0 1", accept = listOf("g1g7"), expectMate = true,
                    hint = Tr.t("lesson_mates_3_hint", "Put the queen on g7, protected by the king on f6."), success = Tr.t("lesson_mates_3_success", "The king supports the queen: the black king cannot take it."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_mates_4_text", "Rook and king can mate on the edge. The rook cuts off the king and your king stops the escape. Deliver mate."),
                    "k7/8/1K6/8/8/8/8/7R w - - 0 1", accept = listOf("h1h8"), expectMate = true,
                    hint = Tr.t("lesson_mates_4_hint", "Slide the rook to the back rank: h8."), success = Tr.t("lesson_mates_4_success", "Mate on the edge of the board."),
                ),
            ),
        ),
        Lesson(
            "tactics", Tr.t("lesson_tactics_title", "First tactics"), Tr.t("lesson_tactics_summary", "Forks, pins and loose pieces."),
            listOf(
                LessonStep.Task(
                    Tr.t("lesson_tactics_1_text", "A loose piece is one nobody protects. Find the free piece and take it."),
                    "4k3/8/8/3n4/8/8/8/3QK3 w - - 0 1", accept = listOf("d1d5"),
                    hint = Tr.t("lesson_tactics_1_hint", "The black knight on d5 is undefended and in line with your queen."), success = Tr.t("lesson_tactics_1_success", "Always ask: is anything undefended?"),
                ),
                LessonStep.Task(
                    Tr.t("lesson_tactics_2_text", "A pin attacks a piece that cannot move without exposing something more valuable behind it. Pin the knight on f6 to the queen on d8 with your bishop."),
                    "3qk3/8/5n2/8/8/8/8/2B1K3 w - - 0 1", accept = listOf("c1g5"),
                    hint = Tr.t("lesson_tactics_2_hint", "Put the bishop on g5, on the diagonal that points at f6 and d8."), success = Tr.t("lesson_tactics_2_success", "Pinned. If the knight moves, the bishop takes the queen."),
                ),
                LessonStep.Task(
                    Tr.t("lesson_tactics_3_text", "Another fork: play the knight where it attacks the king and the rook together."),
                    "4k3/1r6/8/8/2N5/8/8/4K3 w - - 0 1", accept = listOf("c4d6"),
                    hint = Tr.t("lesson_tactics_3_hint", "From d6 the knight attacks e8 (the king) and b7 (the rook)."), success = Tr.t("lesson_tactics_3_success", "Forks win material. Look for squares where one piece attacks two targets."),
                ),
            ),
        ),
    )

    fun byId(id: String): Lesson? = all.firstOrNull { it.id == id }
}

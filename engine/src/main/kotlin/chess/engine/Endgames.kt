package chess.engine

enum class DrillGoal { MATE, PROMOTE }

enum class DrillKind { QUEEN, ROOK, TWO_ROOKS, TWO_BISHOPS }

/** A fixed position for a curated endgame drill, with a hint for the learner. */
data class DrillPosition(val fen: String, val hint: String)

data class Endgame(
    val id: String,
    val title: String,
    val summary: String,
    val goal: DrillGoal,
    val difficulty: Int,
    val intro: List<String>,
    /** Set for drills that start from a freshly generated random position. */
    val kind: DrillKind? = null,
    /** Set for curated positions. */
    val positions: List<DrillPosition> = emptyList(),
)

object Endgames {
    val all: List<Endgame> by Tr.localized { build() }

    private fun build(): List<Endgame> = listOf(
        Endgame(
            "kq", Tr.t("endg_kq_title", "King and queen against king"), Tr.t("endg_kq_summary", "The basic checkmate every player must know."), DrillGoal.MATE, 1,
            listOf(
                Tr.t("endg_kq_intro_1", "Use the queen to confine the enemy king to a smaller and smaller area, one 'box' at a time."),
                Tr.t("endg_kq_intro_2", "Bring your own king close, then deliver mate. Watch out for stalemate: always leave the enemy king a move unless it is mate."),
            ),
            kind = DrillKind.QUEEN,
        ),
        Endgame(
            "kr", Tr.t("endg_kr_title", "King and rook against king"), Tr.t("endg_kr_summary", "Drive the king to the edge, then mate with king and rook together."), DrillGoal.MATE, 2,
            listOf(
                Tr.t("endg_kr_intro_1", "The rook cuts the king off along a rank or file. Use the 'opposition' with your king to push it back."),
                Tr.t("endg_kr_intro_2", "When the kings face each other with one square between, the rook gives the final check along the edge."),
            ),
            kind = DrillKind.ROOK,
        ),
        Endgame(
            "krr", Tr.t("endg_krr_title", "Two rooks: the ladder mate"), Tr.t("endg_krr_summary", "Two rooks push the king off the board, rank by rank."), DrillGoal.MATE, 1,
            listOf(
                Tr.t("endg_krr_intro_1", "The rooks take turns giving check on neighbouring ranks, each cutting off one more rank, like a ladder."),
                Tr.t("endg_krr_intro_2", "The rooks protect each other, so keep them on different ranks and never let the king attack one of them."),
            ),
            kind = DrillKind.TWO_ROOKS,
        ),
        Endgame(
            "kbb", Tr.t("endg_kbb_title", "Two bishops against king"), Tr.t("endg_kbb_summary", "The bishop pair is enough to mate in the corner."), DrillGoal.MATE, 3,
            listOf(
                Tr.t("endg_kbb_intro_1", "The bishops control squares of both colours. Work them side by side to shrink the king's space."),
                Tr.t("endg_kbb_intro_2", "Mate happens in a corner. Use your own king to take away the last escape squares."),
            ),
            kind = DrillKind.TWO_BISHOPS,
        ),
        Endgame(
            "pawns", Tr.t("endg_pawns_title", "Pawn endings: win the only way"), Tr.t("endg_pawns_summary", "Each position has exactly one winning first move. Find it."), DrillGoal.PROMOTE, 3,
            listOf(
                Tr.t("endg_pawns_intro_1", "In king and pawn endings the kings do the work. The key ideas are the opposition and the key squares in front of the pawn."),
                Tr.t("endg_pawns_intro_2", "Every position here is a win for White with one precise first move. The computer defends as well as it can."),
            ),
            positions = listOf(
            DrillPosition("8/8/8/5P1k/5K2/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_1", "Look for a king move that takes the opposition or reaches a square in front of the pawn.")),
            DrillPosition("8/8/8/3kP3/6K1/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_2", "The king must lead the pawn. Which king move gets in front of it?")),
            DrillPosition("5K2/3k4/8/4P3/8/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_3", "Use the opposition: place your king so the enemy king must give way.")),
            DrillPosition("8/5k2/8/3P1K2/8/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_4", "Do not rush the pawn. A king move first.")),
            DrillPosition("4k3/2K5/8/4P3/8/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_5", "Reach the key squares in front of the pawn with your king.")),
            DrillPosition("8/8/3P1k2/8/4K3/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_6", "Bring the king up beside the pawn, not behind it.")),
            DrillPosition("8/8/8/4Pk2/3K4/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_7", "Keep the king in front of or beside the pawn.")),
            DrillPosition("3k4/8/8/4P1K1/8/8/8/8 w - - 0 1", Tr.t("endg_pawns_hint_8", "Think about the opposition before moving the pawn.")),
            ),
        ),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }
}

object EndgameGen {
    /** A random legal starting position for a mating drill: White to move, White has the extra material. */
    fun random(kind: DrillKind, rnd: java.util.Random = java.util.Random()): Position {
        while (true) {
            val board = arrayOfNulls<Piece>(64)
            val used = HashSet<Int>()
            fun place(p: Piece, color: Int? = null): Int {
                while (true) {
                    val s = rnd.nextInt(64)
                    if (s in used) continue
                    if (color != null && (Sq.file(s) + Sq.rank(s)) % 2 != color) continue
                    used.add(s)
                    board[s] = p
                    return s
                }
            }
            val wk = place(Piece.of(Color.WHITE, PieceType.KING))
            val bk = place(Piece.of(Color.BLACK, PieceType.KING))
            val whites = ArrayList<Int>()
            when (kind) {
                DrillKind.QUEEN -> whites.add(place(Piece.of(Color.WHITE, PieceType.QUEEN)))
                DrillKind.ROOK -> whites.add(place(Piece.of(Color.WHITE, PieceType.ROOK)))
                DrillKind.TWO_ROOKS -> { whites.add(place(Piece.of(Color.WHITE, PieceType.ROOK))); whites.add(place(Piece.of(Color.WHITE, PieceType.ROOK))) }
                DrillKind.TWO_BISHOPS -> {
                    whites.add(place(Piece.of(Color.WHITE, PieceType.BISHOP), 0))
                    whites.add(place(Piece.of(Color.WHITE, PieceType.BISHOP), 1))
                }
            }
            if (kotlin.math.abs(Sq.file(wk) - Sq.file(bk)) <= 1 && kotlin.math.abs(Sq.rank(wk) - Sq.rank(bk)) <= 1) continue
            val pos = Position(board, Color.WHITE, 0, -1, 0, 1)
            if (pos.inCheck(Color.BLACK)) continue          // White is to move, so Black cannot be in check
            // do not hand the defender a free piece on move one
            var free = false
            for (s in whites) {
                val adjacent = kotlin.math.abs(Sq.file(s) - Sq.file(bk)) <= 1 && kotlin.math.abs(Sq.rank(s) - Sq.rank(bk)) <= 1
                if (adjacent && !pos.isAttacked(s, Color.WHITE)) free = true
            }
            if (free) continue
            // keep it interesting: not already mate or stalemate for either side
            if (pos.legalMoves().isEmpty()) continue
            // make the learner do some work: no mate in one, and no mate in two for the easier drills
            if (MateSolver.forcesMate(pos, 1)) continue
            if ((kind == DrillKind.TWO_ROOKS || kind == DrillKind.QUEEN) && MateSolver.forcesMate(pos, 2)) continue
            return pos
        }
    }
}

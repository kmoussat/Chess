package chess.engine

/** Brute-force forced-mate search used to build and check mate puzzles. */
object MateSolver {
    /** True if the side to move can force checkmate within [n] of its own moves. */
    fun forcesMate(pos: Position, n: Int): Boolean {
        for (m in pos.pseudoLegalMoves()) {
            val after = pos.makeMove(m)
            if (after.inCheck(pos.turn)) continue // illegal
            if (leadsToMate(after, n)) return true
        }
        return false
    }

    /** All first moves that force mate within [n] moves. */
    fun mateMoves(pos: Position, n: Int): List<Move> {
        val out = ArrayList<Move>()
        for (m in pos.legalMoves()) if (leadsToMate(pos.makeMove(m), n)) out.add(m)
        return out
    }

    /** [after] is the position after the attacker's move; true if mate follows within [n] attacker moves. */
    private fun leadsToMate(after: Position, n: Int): Boolean {
        val replies = after.legalMoves()
        if (replies.isEmpty()) return after.inCheck(after.turn)
        if (n <= 1) return false
        for (r in replies) if (!forcesMate(after.makeMove(r), n - 1)) return false
        return true
    }

    /** The defender's reply that holds out longest (prefers moves that avoid the quickest mate). */
    fun bestDefense(after: Position, remaining: Int): Move? {
        val replies = after.legalMoves()
        if (replies.isEmpty()) return null
        var best = replies[0]
        var bestLen = -1
        for (r in replies) {
            val p = after.makeMove(r)
            var len = 1
            while (len <= remaining && !forcesMate(p, len)) len++
            if (len > bestLen) { bestLen = len; best = r }
        }
        return best
    }
}

enum class PuzzleLevel(val label: String, val min: Int, val max: Int) {
    ANY("Any", 0, 4000), EASY("Easy", 0, 1399), MEDIUM("Medium", 1400, 1899), HARD("Hard", 1900, 4000);

    operator fun contains(rating: Int) = rating in min..max
}

/** A tactics theme with a one-line explanation, shown after a puzzle is solved. */
data class PuzzleTheme(val id: String, val label: String, val blurb: String)

object PuzzleThemes {
    val all: List<PuzzleTheme> = listOf(
        PuzzleTheme("mateIn1", "Mate in 1", "Checkmate on the very next move."),
        PuzzleTheme("mateIn2", "Mate in 2", "Force checkmate in two moves, whatever the defender plays."),
        PuzzleTheme("mateIn3", "Mate in 3", "Force checkmate in three moves."),
        PuzzleTheme("backRankMate", "Back-rank mate", "The king is trapped on its first rank by its own pawns and a rook or queen delivers mate."),
        PuzzleTheme("smotheredMate", "Smothered mate", "A knight checkmates a king that is boxed in by its own pieces."),
        PuzzleTheme("fork", "Fork", "One piece attacks two or more enemy pieces at the same time."),
        PuzzleTheme("pin", "Pin", "A piece cannot move without exposing a more valuable piece behind it."),
        PuzzleTheme("skewer", "Skewer", "A valuable piece is forced to move and exposes a less valuable piece behind it."),
        PuzzleTheme("discoveredAttack", "Discovered attack", "Moving one piece uncovers an attack by another piece."),
        PuzzleTheme("doubleCheck", "Double check", "Two pieces give check at once, so the king must move."),
        PuzzleTheme("hangingPiece", "Hanging piece", "An enemy piece is left undefended and can simply be taken."),
        PuzzleTheme("trappedPiece", "Trapped piece", "An enemy piece has no safe square to go to and is won."),
        PuzzleTheme("deflection", "Deflection", "Lure a defending piece away from the square or job it protects."),
        PuzzleTheme("attraction", "Attraction", "Force an enemy piece, often the king, onto a square where it can be hit."),
        PuzzleTheme("sacrifice", "Sacrifice", "Give up material to gain a bigger advantage or a mating attack."),
        PuzzleTheme("quietMove", "Quiet move", "A calm move, not a check or capture, that sets up an unstoppable threat."),
        PuzzleTheme("advancedPawn", "Advanced pawn", "A pawn close to promotion decides the position."),
        PuzzleTheme("endgame", "Endgame", "A tactic with few pieces left on the board."),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }
    fun label(id: String) = byId(id)?.label ?: id.replaceFirstChar { it.uppercase() }
}

/**
 * A tactics puzzle in the Lichess format (Lichess puzzle database, CC0): [fen] is the position before the
 * opponent's move, [moves].first() is that move, and the rest is the solution, alternating solver and opponent.
 */
data class Puzzle(
    val id: String,
    val fen: String,
    val moves: List<Move>,
    val rating: Int,
    val themes: List<String>,
    val daily: Boolean,
) {
    /** The position the solver sees: after the opponent's first move. */
    val start: Position by lazy(LazyThreadSafetyMode.NONE) { Position.fromFen(fen).makeMove(moves[0]) }

    /** Moves still to be played: solver, opponent, solver ... ending on a solver move. */
    val solution: List<Move> get() = moves.drop(1)

    val userColor: Color get() = start.turn

    val level: PuzzleLevel get() = PuzzleLevel.entries.drop(1).first { rating in it }

    companion object {
        /** Lines of `id;fen;moves;rating;themes;daily` (moves and themes space separated). */
        fun parseAll(text: String): List<Puzzle> =
            text.lines().filter { it.isNotBlank() && !it.startsWith("#") }.mapNotNull { line ->
                runCatching {
                    val f = line.split(';')
                    Puzzle(
                        f[0], f[1], f[2].trim().split(' ').map { Move.fromUci(it) }, f[3].toInt(),
                        f[4].trim().split(' ').filter { it.isNotEmpty() }, f[5].trim() == "1",
                    )
                }.getOrNull()
            }
    }
}

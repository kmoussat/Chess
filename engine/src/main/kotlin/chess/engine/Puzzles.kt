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

data class Puzzle(val id: Int, val fen: String, val mateIn: Int, val solution: String) {
    val position: Position get() = Position.fromFen(fen)

    companion object {
        /** Parses lines of the form `fen;mateIn;firstMoveUci`. */
        fun parseAll(text: String): List<Puzzle> =
            text.lines().filter { it.isNotBlank() && !it.startsWith("#") }.mapIndexed { i, line ->
                val (fen, n, sol) = line.split(';')
                Puzzle(i, fen.trim(), n.trim().toInt(), sol.trim())
            }
    }
}

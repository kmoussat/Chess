package chess.engine

import kotlin.random.Random

/**
 * A small alpha-beta searching computer opponent.
 * Strength is controlled by [maxDepth], an optional [randomness] (in centipawns) that
 * makes weaker levels sometimes choose a slightly worse move, and a time limit.
 */
class Searcher(
    private val maxDepth: Int,
    private val timeLimitMs: Long = 3000,
    private val randomness: Int = 0,
    private val random: Random = Random.Default,
) {
    private val ttSize = 1 shl 18
    private val ttKey = LongArray(ttSize)
    private val ttDepth = IntArray(ttSize) { -1 }
    private val ttScore = IntArray(ttSize)
    private val ttFlag = IntArray(ttSize) // 0 exact, 1 lower bound, 2 upper bound
    private val ttMove = IntArray(ttSize) { -1 }
    private var deadline = 0L
    private var aborted = false
    var nodes = 0L
        private set

    private val onPath = HashSet<Long>()

    /** [history] are hashes of earlier positions of the game; repeating one scores as a draw. */
    fun bestMove(pos: Position, history: List<Long> = emptyList()): Move? {
        onPath.clear()
        onPath.addAll(history)
        val root = pos.legalMoves()
        if (root.isEmpty()) return null
        if (root.size == 1) return root[0]
        deadline = System.nanoTime() + timeLimitMs * 1_000_000
        aborted = false
        nodes = 0

        var best: Move = root[0]
        var ordered = orderMoves(pos, root)

        for (depth in 1..maxDepth) {
            val results = ArrayList<Pair<Move, Int>>(ordered.size)
            var alpha = -INF
            var bestHere: Move? = null
            for (m in ordered) {
                val score = -negamax(pos.makeMove(m), depth - 1, -INF, -alpha, 1)
                if (aborted) break
                results.add(m to score)
                if (score > alpha) {
                    alpha = score
                    bestHere = m
                }
            }
            if (aborted) break
            best = bestHere ?: best
            // principal variation first on the next iteration
            ordered = ordered.sortedByDescending { m -> results.firstOrNull { it.first == m }?.second ?: -INF }
            if (alpha >= MATE - 100) break // forced mate found
        }

        if (randomness > 0 && !aborted) {
            // Weaker levels: score every root move with a full window one ply shallower and pick
            // randomly among those within [randomness] centipawns of the best, so play varies.
            val rescored = root.map { m -> m to -negamax(pos.makeMove(m), maxOf(0, maxDepth - 1), -INF, INF, 1) }
            if (!aborted) {
                val bestScore = rescored.maxOf { it.second }
                if (bestScore < MATE - 100) {
                    val ok = rescored.filter { it.second >= bestScore - randomness }
                    return ok[random.nextInt(ok.size)].first
                }
            }
        }
        return best
    }

    /** Every legal root move with its full-window score (side-to-move point of view) at [depth]; used to verify drills. */
    fun rootScores(pos: Position, depth: Int, timeMs: Long = 120_000): List<Pair<Move, Int>> {
        deadline = System.nanoTime() + timeMs * 1_000_000
        aborted = false
        onPath.clear()
        return pos.legalMoves().map { m -> m to -negamax(pos.makeMove(m), depth - 1, -INF, INF, 1) }
    }

    /** Search score in centipawns from White's point of view (mate scores clamped to +-3000). */
    fun scoreForWhite(pos: Position): Int {
        deadline = System.nanoTime() + timeLimitMs * 1_000_000
        aborted = false
        var score = 0
        for (depth in 1..maxDepth) {
            val s = negamax(pos, depth, -INF, INF, 0)
            if (aborted) break
            score = s
        }
        score = score.coerceIn(-3000, 3000)
        return if (pos.turn == Color.WHITE) score else -score
    }

    private fun negamax(pos: Position, depth: Int, alphaIn: Int, betaIn: Int, ply: Int): Int {
        if (ply > 0) {
            val h = pos.hash
            if (!onPath.add(h)) return 0 // repetition of a position from the game or the current line
            try {
                return search(pos, depth, alphaIn, betaIn, ply)
            } finally {
                onPath.remove(h)
            }
        }
        return search(pos, depth, alphaIn, betaIn, ply)
    }

    private fun search(pos: Position, depth: Int, alphaIn: Int, betaIn: Int, ply: Int): Int {
        nodes++
        if ((nodes and 1023L) == 0L && System.nanoTime() > deadline) aborted = true
        if (aborted) return 0
        if (pos.halfmoveClock >= 100 || pos.hasInsufficientMaterial()) return 0

        val inCheck = pos.inCheck()
        val d = if (inCheck) depth + 1 else depth // check extension
        if (d <= 0) return quiescence(pos, alphaIn, betaIn, ply)

        var alpha = alphaIn
        var beta = betaIn
        val key = pos.hash
        val idx = ((key xor (key ushr 29)).toInt()) and (ttSize - 1)
        var hashMove = -1
        if (ttKey[idx] == key) {
            hashMove = ttMove[idx]
            if (ttDepth[idx] >= d) {
                val sc = ttScore[idx]
                when (ttFlag[idx]) {
                    0 -> return sc
                    1 -> if (sc > alpha) alpha = sc
                    else -> if (sc < beta) beta = sc
                }
                if (alpha >= beta) return sc
            }
        }

        val origAlpha = alpha
        var legal = 0
        var bestMove = -1
        for (m in orderMoves(pos, pos.pseudoLegalMoves(), hashMove)) {
            val next = pos.makeMove(m)
            if (next.inCheck(pos.turn)) continue
            legal++
            val score = -negamax(next, d - 1, -beta, -alpha, ply + 1)
            if (aborted) return 0
            if (score >= beta) {
                store(idx, key, d, beta, 1, pack(m))
                return beta
            }
            if (score > alpha) {
                alpha = score
                bestMove = pack(m)
            }
        }
        if (legal == 0) return if (inCheck) -(MATE - ply) else 0
        if (kotlin.math.abs(alpha) < MATE - 200) {
            store(idx, key, d, alpha, if (alpha > origAlpha) 0 else 2, bestMove)
        }
        return alpha
    }

    private fun pack(m: Move): Int = m.from or (m.to shl 6) or ((m.promotion?.ordinal ?: 7) shl 12)

    private fun store(idx: Int, key: Long, depth: Int, score: Int, flag: Int, move: Int) {
        if (kotlin.math.abs(score) >= MATE - 200) return
        val same = ttKey[idx] == key
        if (same && ttDepth[idx] > depth) return
        ttKey[idx] = key
        ttDepth[idx] = depth
        ttScore[idx] = score
        ttFlag[idx] = flag
        if (move >= 0 || !same) ttMove[idx] = move
    }

    private fun quiescence(pos: Position, alphaIn: Int, beta: Int, ply: Int): Int {
        nodes++
        if ((nodes and 1023L) == 0L && System.nanoTime() > deadline) aborted = true
        if (aborted) return 0
        var alpha = alphaIn
        val standPat = evaluate(pos)
        if (standPat >= beta) return beta
        if (standPat > alpha) alpha = standPat
        if (ply > 24) return alpha
        val captures = pos.pseudoLegalMoves().filter { pos.isCapture(it) || it.promotion == PieceType.QUEEN }
        for (m in orderMoves(pos, captures)) {
            val next = pos.makeMove(m)
            if (next.inCheck(pos.turn)) continue
            val score = -quiescence(next, -beta, -alpha, ply + 1)
            if (aborted) return 0
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun orderMoves(pos: Position, moves: List<Move>, hashMove: Int = -1): List<Move> =
        moves.sortedByDescending { m ->
            var s = if (hashMove >= 0 && pack(m) == hashMove) 1_000_000 else 0
            val victim = pos[m.to]
            val mover = pos[m.from]
            if (victim != null) s += 10 * victim.type.value - (mover?.type?.value ?: 0) / 10 + 1000
            else if (mover?.type == PieceType.PAWN && Sq.file(m.from) != Sq.file(m.to)) s += 1000 + 100
            if (m.promotion != null) s += m.promotion.value
            s
        }

    companion object {
        const val INF = 1_000_000
        const val MATE = 100_000

        /** Static evaluation in centipawns from the point of view of the side to move. */
        fun evaluate(pos: Position): Int {
            var score = 0
            var nonPawnMaterial = 0
            for (i in 0 until 64) {
                val p = pos.board[i] ?: continue
                if (p.type != PieceType.PAWN && p.type != PieceType.KING) nonPawnMaterial += p.type.value
            }
            val endgame = nonPawnMaterial <= 2600
            for (i in 0 until 64) {
                val p = pos.board[i] ?: continue
                // tables are written from white's view with rank 8 on top
                val idx = if (p.color == Color.WHITE) (7 - Sq.rank(i)) * 8 + Sq.file(i) else Sq.rank(i) * 8 + Sq.file(i)
                val table = when (p.type) {
                    PieceType.PAWN -> PAWN_PST
                    PieceType.KNIGHT -> KNIGHT_PST
                    PieceType.BISHOP -> BISHOP_PST
                    PieceType.ROOK -> ROOK_PST
                    PieceType.QUEEN -> QUEEN_PST
                    PieceType.KING -> if (endgame) KING_END_PST else KING_MID_PST
                }
                val v = p.type.value + table[idx]
                score += if (p.color == Color.WHITE) v else -v
            }
            return if (pos.turn == Color.WHITE) score else -score
        }

        private val PAWN_PST = intArrayOf(
            0, 0, 0, 0, 0, 0, 0, 0,
            50, 50, 50, 50, 50, 50, 50, 50,
            10, 10, 20, 30, 30, 20, 10, 10,
            5, 5, 10, 25, 25, 10, 5, 5,
            0, 0, 0, 20, 20, 0, 0, 0,
            5, -5, -10, 0, 0, -10, -5, 5,
            5, 10, 10, -20, -20, 10, 10, 5,
            0, 0, 0, 0, 0, 0, 0, 0,
        )
        private val KNIGHT_PST = intArrayOf(
            -50, -40, -30, -30, -30, -30, -40, -50,
            -40, -20, 0, 0, 0, 0, -20, -40,
            -30, 0, 10, 15, 15, 10, 0, -30,
            -30, 5, 15, 20, 20, 15, 5, -30,
            -30, 0, 15, 20, 20, 15, 0, -30,
            -30, 5, 10, 15, 15, 10, 5, -30,
            -40, -20, 0, 5, 5, 0, -20, -40,
            -50, -40, -30, -30, -30, -30, -40, -50,
        )
        private val BISHOP_PST = intArrayOf(
            -20, -10, -10, -10, -10, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 10, 10, 5, 0, -10,
            -10, 5, 5, 10, 10, 5, 5, -10,
            -10, 0, 10, 10, 10, 10, 0, -10,
            -10, 10, 10, 10, 10, 10, 10, -10,
            -10, 5, 0, 0, 0, 0, 5, -10,
            -20, -10, -10, -10, -10, -10, -10, -20,
        )
        private val ROOK_PST = intArrayOf(
            0, 0, 0, 0, 0, 0, 0, 0,
            5, 10, 10, 10, 10, 10, 10, 5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            0, 0, 0, 5, 5, 0, 0, 0,
        )
        private val QUEEN_PST = intArrayOf(
            -20, -10, -10, -5, -5, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 5, 5, 5, 0, -10,
            -5, 0, 5, 5, 5, 5, 0, -5,
            0, 0, 5, 5, 5, 5, 0, -5,
            -10, 5, 5, 5, 5, 5, 0, -10,
            -10, 0, 5, 0, 0, 0, 0, -10,
            -20, -10, -10, -5, -5, -10, -10, -20,
        )
        private val KING_MID_PST = intArrayOf(
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -20, -30, -30, -40, -40, -30, -30, -20,
            -10, -20, -20, -20, -20, -20, -20, -10,
            20, 20, 0, 0, 0, 0, 20, 20,
            20, 30, 10, 0, 0, 10, 30, 20,
        )
        private val KING_END_PST = intArrayOf(
            -50, -40, -30, -20, -20, -30, -40, -50,
            -30, -20, -10, 0, 0, -10, -20, -30,
            -30, -10, 20, 30, 30, 20, -10, -30,
            -30, -10, 30, 40, 40, 30, -10, -30,
            -30, -10, 30, 40, 40, 30, -10, -30,
            -30, -10, 20, 30, 30, 20, -10, -30,
            -30, -30, 0, 0, 0, 0, -30, -30,
            -50, -30, -30, -30, -30, -30, -30, -50,
        )
    }
}

/** Difficulty levels shown in the UI. */
enum class Level(private val labelEn: String, val depth: Int, val randomness: Int, val timeMs: Long) {
    BEGINNER("Beginner", 1, 150, 500),
    CASUAL("Casual", 2, 60, 1000),
    CLUB("Club", 3, 15, 2500),
    STRONG("Strong", 5, 0, 5000),
    MASTER("Master", 8, 0, 10000);

    val label: String get() = Tr.t("content_level_" + name.lowercase(), labelEn)

    fun searcher() = Searcher(depth, timeMs, randomness)
}

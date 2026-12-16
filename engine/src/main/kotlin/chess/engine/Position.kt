package chess.engine

/**
 * An immutable chess position. [board] must never be mutated after construction;
 * [makeMove] returns a fresh position.
 */
class Position(
    val board: Array<Piece?>,
    val turn: Color,
    /** Bit mask: 1 = white king side, 2 = white queen side, 4 = black king side, 8 = black queen side. */
    val castling: Int,
    /** En passant target square (the square a capturing pawn lands on), or -1. */
    val epSquare: Int,
    val halfmoveClock: Int,
    val fullmoveNumber: Int,
) {
    operator fun get(sq: Int): Piece? = board[sq]

    /** Zobrist hash of placement, side to move, castling rights and en passant file. */
    val hash: Long by lazy(LazyThreadSafetyMode.NONE) {
        var h = 0L
        for (i in 0 until 64) {
            val p = board[i] ?: continue
            h = h xor Zobrist.piece[(p.color.ordinal * 6 + p.type.ordinal) * 64 + i]
        }
        if (turn == Color.BLACK) h = h xor Zobrist.side
        h = h xor Zobrist.castling[castling]
        if (epSquare >= 0) h = h xor Zobrist.epFile[Sq.file(epSquare)]
        h
    }

    fun kingSquare(color: Color): Int {
        for (i in 0 until 64) {
            val p = board[i]
            if (p != null && p.type == PieceType.KING && p.color == color) return i
        }
        return -1
    }

    // ---------- attack detection ----------

    /** True if [sq] is attacked by any piece of [by]. */
    fun isAttacked(sq: Int, by: Color): Boolean {
        val f = Sq.file(sq)
        val r = Sq.rank(sq)

        // pawns: an attacking white pawn sits one rank below the target, a black pawn one above
        val pr = if (by == Color.WHITE) r - 1 else r + 1
        if (pr in 0..7) {
            for (df in intArrayOf(-1, 1)) {
                val pf = f + df
                if (pf in 0..7) {
                    val p = board[Sq.make(pf, pr)]
                    if (p != null && p.color == by && p.type == PieceType.PAWN) return true
                }
            }
        }
        for (o in KNIGHT_OFFSETS) {
            val nf = f + o[0]
            val nr = r + o[1]
            if (Sq.valid(nf, nr)) {
                val p = board[Sq.make(nf, nr)]
                if (p != null && p.color == by && p.type == PieceType.KNIGHT) return true
            }
        }
        for (o in KING_OFFSETS) {
            val nf = f + o[0]
            val nr = r + o[1]
            if (Sq.valid(nf, nr)) {
                val p = board[Sq.make(nf, nr)]
                if (p != null && p.color == by && p.type == PieceType.KING) return true
            }
        }
        for (d in DIAGONALS) {
            if (slideHits(f, r, d[0], d[1], by, PieceType.BISHOP)) return true
        }
        for (d in ORTHOGONALS) {
            if (slideHits(f, r, d[0], d[1], by, PieceType.ROOK)) return true
        }
        return false
    }

    private fun slideHits(f: Int, r: Int, df: Int, dr: Int, by: Color, kind: PieceType): Boolean {
        var nf = f + df
        var nr = r + dr
        while (Sq.valid(nf, nr)) {
            val p = board[Sq.make(nf, nr)]
            if (p != null) {
                return p.color == by && (p.type == kind || p.type == PieceType.QUEEN)
            }
            nf += df
            nr += dr
        }
        return false
    }

    fun inCheck(color: Color = turn): Boolean {
        val k = kingSquare(color)
        return k >= 0 && isAttacked(k, color.opposite)
    }

    // ---------- move generation ----------

    /** Moves that obey piece movement rules but may leave the own king in check. */
    fun pseudoLegalMoves(): List<Move> {
        val moves = ArrayList<Move>(48)
        for (from in 0 until 64) {
            val p = board[from] ?: continue
            if (p.color != turn) continue
            when (p.type) {
                PieceType.PAWN -> pawnMoves(from, moves)
                PieceType.KNIGHT -> stepMoves(from, KNIGHT_OFFSETS, moves)
                PieceType.KING -> {
                    stepMoves(from, KING_OFFSETS, moves)
                    castlingMoves(from, moves)
                }
                PieceType.BISHOP -> slideMoves(from, DIAGONALS, moves)
                PieceType.ROOK -> slideMoves(from, ORTHOGONALS, moves)
                PieceType.QUEEN -> {
                    slideMoves(from, DIAGONALS, moves)
                    slideMoves(from, ORTHOGONALS, moves)
                }
            }
        }
        return moves
    }

    fun legalMoves(): List<Move> {
        val result = ArrayList<Move>(40)
        for (m in pseudoLegalMoves()) {
            if (!makeMove(m).inCheck(turn)) result.add(m)
        }
        return result
    }

    fun legalMovesFrom(from: Int): List<Move> = legalMoves().filter { it.from == from }

    fun isLegal(move: Move): Boolean = legalMoves().contains(move)

    private fun pawnMoves(from: Int, out: MutableList<Move>) {
        val f = Sq.file(from)
        val r = Sq.rank(from)
        val dir = if (turn == Color.WHITE) 1 else -1
        val startRank = if (turn == Color.WHITE) 1 else 6
        val lastRank = if (turn == Color.WHITE) 7 else 0
        val nr = r + dir
        if (nr !in 0..7) return

        fun add(to: Int) {
            if (Sq.rank(to) == lastRank) {
                for (t in PROMOTION_TYPES) out.add(Move(from, to, t))
            } else {
                out.add(Move(from, to))
            }
        }

        val one = Sq.make(f, nr)
        if (board[one] == null) {
            add(one)
            if (r == startRank) {
                val two = Sq.make(f, r + 2 * dir)
                if (board[two] == null) out.add(Move(from, two))
            }
        }
        for (df in intArrayOf(-1, 1)) {
            val nf = f + df
            if (nf !in 0..7) continue
            val to = Sq.make(nf, nr)
            val target = board[to]
            if (target != null && target.color != turn) add(to)
            else if (target == null && to == epSquare) out.add(Move(from, to))
        }
    }

    private fun stepMoves(from: Int, offsets: Array<IntArray>, out: MutableList<Move>) {
        val f = Sq.file(from)
        val r = Sq.rank(from)
        for (o in offsets) {
            val nf = f + o[0]
            val nr = r + o[1]
            if (!Sq.valid(nf, nr)) continue
            val to = Sq.make(nf, nr)
            val target = board[to]
            if (target == null || target.color != turn) out.add(Move(from, to))
        }
    }

    private fun slideMoves(from: Int, dirs: Array<IntArray>, out: MutableList<Move>) {
        val f = Sq.file(from)
        val r = Sq.rank(from)
        for (d in dirs) {
            var nf = f + d[0]
            var nr = r + d[1]
            while (Sq.valid(nf, nr)) {
                val to = Sq.make(nf, nr)
                val target = board[to]
                if (target == null) {
                    out.add(Move(from, to))
                } else {
                    if (target.color != turn) out.add(Move(from, to))
                    break
                }
                nf += d[0]
                nr += d[1]
            }
        }
    }

    private fun castlingMoves(from: Int, out: MutableList<Move>) {
        val white = turn == Color.WHITE
        val home = if (white) 4 else 60
        if (from != home) return
        val enemy = turn.opposite
        val kingSide = if (white) 1 else 4
        val queenSide = if (white) 2 else 8
        val rook = Piece.of(turn, PieceType.ROOK)
        if (castling and (kingSide or queenSide) == 0) return
        if (isAttacked(home, enemy)) return
        if (castling and kingSide != 0 && board[home + 3] == rook &&
            board[home + 1] == null && board[home + 2] == null &&
            !isAttacked(home + 1, enemy) && !isAttacked(home + 2, enemy)
        ) out.add(Move(home, home + 2))
        if (castling and queenSide != 0 && board[home - 4] == rook &&
            board[home - 1] == null && board[home - 2] == null && board[home - 3] == null &&
            !isAttacked(home - 1, enemy) && !isAttacked(home - 2, enemy)
        ) out.add(Move(home, home - 2))
    }

    // ---------- making moves ----------

    /** Plays [move] (assumed pseudo-legal) and returns the resulting position. */
    fun makeMove(move: Move): Position {
        val nb = board.copyOf()
        val piece = nb[move.from]!!
        val captured = nb[move.to]
        var newEp = -1
        var rights = castling
        var capture = captured != null

        nb[move.from] = null
        nb[move.to] = if (move.promotion != null) Piece.of(piece.color, move.promotion) else piece

        if (piece.type == PieceType.PAWN) {
            if (captured == null && Sq.file(move.from) != Sq.file(move.to)) {
                // en passant: remove the pawn that was passed
                val victimSq = Sq.make(Sq.file(move.to), Sq.rank(move.from))
                nb[victimSq] = null
                capture = true
            }
            if (kotlin.math.abs(Sq.rank(move.to) - Sq.rank(move.from)) == 2) {
                newEp = (move.from + move.to) / 2
            }
        }
        if (piece.type == PieceType.KING) {
            if (move.to - move.from == 2) { // king side
                nb[move.from + 1] = nb[move.from + 3]
                nb[move.from + 3] = null
            } else if (move.from - move.to == 2) { // queen side
                nb[move.from - 1] = nb[move.from - 4]
                nb[move.from - 4] = null
            }
            rights = rights and (if (piece.color == Color.WHITE) 3 else 12).inv()
        }
        // touching a rook's home corner (moving or capturing it) removes that right
        rights = rights and CASTLE_MASK[move.from] and CASTLE_MASK[move.to]

        return Position(
            nb,
            turn.opposite,
            rights,
            newEp,
            if (piece.type == PieceType.PAWN || capture) 0 else halfmoveClock + 1,
            if (turn == Color.BLACK) fullmoveNumber + 1 else fullmoveNumber,
        )
    }

    fun isCapture(move: Move): Boolean {
        val p = board[move.from] ?: return false
        return board[move.to] != null ||
            (p.type == PieceType.PAWN && Sq.file(move.from) != Sq.file(move.to))
    }

    // ---------- material / drawing helpers ----------

    fun hasInsufficientMaterial(): Boolean {
        var knights = 0
        var bishopsLight = 0
        var bishopsDark = 0
        for (i in 0 until 64) {
            val p = board[i] ?: continue
            when (p.type) {
                PieceType.PAWN, PieceType.ROOK, PieceType.QUEEN -> return false
                PieceType.KNIGHT -> knights++
                PieceType.BISHOP -> if ((Sq.file(i) + Sq.rank(i)) % 2 == 0) bishopsDark++ else bishopsLight++
                PieceType.KING -> {}
            }
        }
        val bishops = bishopsLight + bishopsDark
        if (knights + bishops <= 1) return true
        // only bishops, all on squares of the same colour
        if (knights == 0 && (bishopsLight == 0 || bishopsDark == 0)) return true
        return false
    }

    /**
     * Whether [attacker] could possibly deliver checkmate by any series of legal moves, including
     * cooperation from the opponent (FIDE 6.9 and 5.2.2). Conservative: it only answers false for
     * the clear cases (bare king, or a lone minor piece against a bare king).
     */
    fun canPossiblyCheckmate(attacker: Color): Boolean {
        var others = 0
        var minors = 0
        var defenderOthers = 0
        for (p in board) {
            if (p == null || p.type == PieceType.KING) continue
            if (p.color == attacker) {
                others++
                if (p.type == PieceType.KNIGHT || p.type == PieceType.BISHOP) minors++
            } else defenderOthers++
        }
        if (others == 0) return false
        if (others == 1 && minors == 1 && defenderOthers == 0) return false
        return true
    }

    /**
     * Key used for repetition detection: placement, side to move, castling rights, and the
     * en passant square only when an en passant capture is actually possible.
     */
    fun repetitionKey(): String {
        val sb = StringBuilder(80)
        sb.append(placement()).append(' ').append(if (turn == Color.WHITE) 'w' else 'b')
            .append(' ').append(castling)
        if (epSquare >= 0 && pseudoLegalMoves().any {
                it.to == epSquare && board[it.from]?.type == PieceType.PAWN
            }
        ) sb.append(' ').append(epSquare)
        return sb.toString()
    }

    private fun placement(): String {
        val sb = StringBuilder()
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val p = board[Sq.make(file, rank)]
                if (p == null) empty++ else {
                    if (empty > 0) { sb.append(empty); empty = 0 }
                    sb.append(p.fenChar)
                }
            }
            if (empty > 0) sb.append(empty)
            if (rank > 0) sb.append('/')
        }
        return sb.toString()
    }

    fun toFen(): String {
        val castleStr = buildString {
            if (castling and 1 != 0) append('K')
            if (castling and 2 != 0) append('Q')
            if (castling and 4 != 0) append('k')
            if (castling and 8 != 0) append('q')
            if (isEmpty()) append('-')
        }
        val ep = if (epSquare >= 0) Sq.name(epSquare) else "-"
        return "${placement()} ${if (turn == Color.WHITE) 'w' else 'b'} $castleStr $ep $halfmoveClock $fullmoveNumber"
    }

    override fun toString() = toFen()

    companion object {
        const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        private val KNIGHT_OFFSETS = arrayOf(
            intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2),
            intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2),
        )
        private val KING_OFFSETS = arrayOf(
            intArrayOf(1, 0), intArrayOf(1, 1), intArrayOf(0, 1), intArrayOf(-1, 1),
            intArrayOf(-1, 0), intArrayOf(-1, -1), intArrayOf(0, -1), intArrayOf(1, -1),
        )
        private val DIAGONALS = arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1))
        private val ORTHOGONALS = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
        private val PROMOTION_TYPES = arrayOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)

        private val CASTLE_MASK = IntArray(64) { 15 }.also {
            it[0] = 15 and 2.inv()    // a1
            it[7] = 15 and 1.inv()    // h1
            it[56] = 15 and 8.inv()   // a8
            it[63] = 15 and 4.inv()   // h8
        }

        fun initial(): Position = fromFen(START_FEN)

        fun fromFen(fen: String): Position {
            val parts = fen.trim().split(Regex("\\s+"))
            require(parts.size >= 4) { "Bad FEN: $fen" }
            val board = arrayOfNulls<Piece>(64)
            val rows = parts[0].split('/')
            require(rows.size == 8) { "Bad FEN placement: $fen" }
            for ((i, row) in rows.withIndex()) {
                val rank = 7 - i
                var file = 0
                for (c in row) {
                    if (c.isDigit()) file += c.digitToInt()
                    else {
                        require(file < 8) { "Bad FEN row: $row" }
                        board[Sq.make(file++, rank)] = Piece.fromFen(c) ?: throw IllegalArgumentException("Bad piece $c")
                    }
                }
                require(file == 8) { "Bad FEN row: $row" }
            }
            val turn = when (parts[1]) {
                "w" -> Color.WHITE
                "b" -> Color.BLACK
                else -> throw IllegalArgumentException("Bad side to move")
            }
            var rights = 0
            for (c in parts[2]) when (c) {
                'K' -> rights = rights or 1
                'Q' -> rights = rights or 2
                'k' -> rights = rights or 4
                'q' -> rights = rights or 8
            }
            val ep = if (parts[3] == "-") -1 else Sq.parse(parts[3])
            val half = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val full = parts.getOrNull(5)?.toIntOrNull() ?: 1
            return Position(board, turn, rights, ep, half, full)
        }

        /** Counts leaf nodes of the legal move tree; used to validate move generation. */
        fun perft(pos: Position, depth: Int): Long {
            if (depth == 0) return 1
            var nodes = 0L
            for (m in pos.legalMoves()) {
                nodes += if (depth == 1) 1 else perft(pos.makeMove(m), depth - 1)
            }
            return nodes
        }
    }
}

internal object Zobrist {
    private val rng = java.util.Random(0x5EEDC0FFEEL)
    val piece = LongArray(12 * 64) { rng.nextLong() }
    val side = rng.nextLong()
    val castling = LongArray(16) { rng.nextLong() }
    val epFile = LongArray(8) { rng.nextLong() }
}

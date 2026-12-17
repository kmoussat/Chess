package chess.engine

/** Draws a player may claim under FIDE Laws 9.2 (threefold repetition) and 9.3 (fifty-move rule). */
enum class DrawClaim(private val labelEn: String) {
    REPETITION("threefold repetition"), FIFTY_MOVES("fifty-move rule");

    val label: String get() = Tr.t("content_draw_" + name.lowercase(), labelEn)
}

enum class GameStatus {
    ONGOING, CHECK, CHECKMATE, STALEMATE, DRAW_INSUFFICIENT_MATERIAL, DRAW_FIFTY_MOVES, DRAW_REPETITION;

    val isOver: Boolean get() = this != ONGOING && this != CHECK
}

/** Standard algebraic notation for [move], played from [pos]. */
fun toSan(pos: Position, move: Move): String {
    val piece = pos[move.from] ?: return move.uci
    val after = pos.makeMove(move)
    val suffix = when {
        !after.inCheck(after.turn) -> ""
        after.legalMoves().isEmpty() -> "#"
        else -> "+"
    }
    if (piece.type == PieceType.KING && kotlin.math.abs(move.to - move.from) == 2) {
        return (if (move.to > move.from) "O-O" else "O-O-O") + suffix
    }
    val capture = pos.isCapture(move)
    val sb = StringBuilder()
    if (piece.type == PieceType.PAWN) {
        if (capture) sb.append('a' + Sq.file(move.from))
    } else {
        sb.append(piece.type.letter)
        val rivals = pos.legalMoves().filter {
            it.to == move.to && it.from != move.from && pos[it.from] == piece
        }
        if (rivals.isNotEmpty()) {
            val sameFile = rivals.any { Sq.file(it.from) == Sq.file(move.from) }
            val sameRank = rivals.any { Sq.rank(it.from) == Sq.rank(move.from) }
            when {
                !sameFile -> sb.append('a' + Sq.file(move.from))
                !sameRank -> sb.append('1' + Sq.rank(move.from))
                else -> sb.append(Sq.name(move.from))
            }
        }
    }
    if (capture) sb.append('x')
    sb.append(Sq.name(move.to))
    if (move.promotion != null) sb.append('=').append(move.promotion.letter)
    sb.append(suffix)
    return sb.toString()
}

/** A game in progress: move history, undo, and automatic result detection. */
class Game(start: Position = Position.initial()) {
    private val positions = mutableListOf(start)
    private val played = mutableListOf<Move>()
    private val sans = mutableListOf<String>()
    private val keyCounts = HashMap<String, Int>()

    init {
        keyCounts.merge(start.repetitionKey(), 1, Int::plus)
    }

    val startPosition: Position get() = positions.first()
    val position: Position get() = positions.last()
    val moves: List<Move> get() = played
    val san: List<String> get() = sans
    val lastMove: Move? get() = played.lastOrNull()

    /** The position after [ply] half-moves (0 = start position). */
    fun positionAt(ply: Int): Position = positions[ply.coerceIn(0, positions.lastIndex)]

    fun openingName(): String? = Openings.nameFor(sans)
    val turn: Color get() = position.turn

    fun legalMoves(): List<Move> = if (status().isOver) emptyList() else position.legalMoves()

    fun legalMovesFrom(sq: Int): List<Move> = legalMoves().filter { it.from == sq }

    /** Plays [move] if it is legal. Returns false (and changes nothing) otherwise. */
    fun play(move: Move): Boolean {
        if (status().isOver) return false
        val pos = position
        if (!pos.isLegal(move)) return false
        sans.add(toSan(pos, move))
        val next = pos.makeMove(move)
        played.add(move)
        positions.add(next)
        keyCounts.merge(next.repetitionKey(), 1, Int::plus)
        return true
    }

    fun undo(): Boolean {
        if (played.isEmpty()) return false
        val key = position.repetitionKey()
        keyCounts.computeIfPresent(key) { _, v -> if (v <= 1) null else v - 1 }
        positions.removeAt(positions.lastIndex)
        played.removeAt(played.lastIndex)
        sans.removeAt(sans.lastIndex)
        return true
    }

    /** A draw the player to move may claim right now (FIDE 9.2 / 9.3), or null. */
    fun claimableDraw(): DrawClaim? {
        if (status().isOver) return null
        if (repetitionCount() >= 3) return DrawClaim.REPETITION
        if (position.halfmoveClock >= 100) return DrawClaim.FIFTY_MOVES
        return null
    }

    /** Hashes of all earlier positions, so a search can recognise repetitions of the game so far. */
    fun historyHashes(): List<Long> = positions.dropLast(1).map { it.hash }

    /** How many times the current position has occurred in this game. */
    fun repetitionCount(): Int = keyCounts[position.repetitionKey()] ?: 0

    fun status(): GameStatus {
        val pos = position
        val check = pos.inCheck()
        if (pos.legalMoves().isEmpty()) return if (check) GameStatus.CHECKMATE else GameStatus.STALEMATE
        if (pos.hasInsufficientMaterial()) return GameStatus.DRAW_INSUFFICIENT_MATERIAL
        // FIDE 9.6: fivefold repetition and the seventy-five-move rule end the game automatically
        // (checkmate, tested above, takes precedence). Threefold and fifty moves are claims, see claimableDraw().
        if (repetitionCount() >= 5) return GameStatus.DRAW_REPETITION
        if (pos.halfmoveClock >= 150) return GameStatus.DRAW_FIFTY_MOVES
        return if (check) GameStatus.CHECK else GameStatus.ONGOING
    }

    /** Pieces of [color] that the opponent has captured, ordered by value (for display). */
    fun capturedBy(opponent: Color): List<PieceType> {
        val start = IntArray(6)
        val now = IntArray(6)
        for (p in startPosition.board) if (p != null && p.color == opponent.opposite) start[p.type.ordinal]++
        for (p in position.board) if (p != null && p.color == opponent.opposite) now[p.type.ordinal]++
        val out = mutableListOf<PieceType>()
        // promotions can make "now" exceed "start" for queens; clamp at zero
        for (t in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN)) {
            repeat(maxOf(0, start[t.ordinal] - now[t.ordinal])) { out.add(t) }
        }
        return out
    }

    fun materialBalance(): Int {
        var s = 0
        for (p in position.board) if (p != null) s += if (p.color == Color.WHITE) p.type.value else -p.type.value
        return s
    }

    /** Space separated long algebraic moves, for saving and restoring a game. */
    fun serializeMoves(): String = played.joinToString(" ") { it.uci }

    companion object {
        fun fromMoves(serialized: String, start: Position = Position.initial()): Game {
            val g = Game(start)
            if (serialized.isBlank()) return g
            for (token in serialized.trim().split(' ')) {
                if (!g.play(Move.fromUci(token))) break
            }
            return g
        }
    }
}

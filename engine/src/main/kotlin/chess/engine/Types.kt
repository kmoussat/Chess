package chess.engine

enum class Color {
    WHITE, BLACK;

    val opposite: Color get() = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val letter: Char, val value: Int) {
    PAWN('P', 100), KNIGHT('N', 320), BISHOP('B', 330), ROOK('R', 500), QUEEN('Q', 900), KING('K', 0)
}

class Piece private constructor(val color: Color, val type: PieceType) {
    val fenChar: Char get() = if (color == Color.WHITE) type.letter else type.letter.lowercaseChar()

    override fun toString(): String = fenChar.toString()

    companion object {
        private val all = Array(12) { Piece(Color.entries[it / 6], PieceType.entries[it % 6]) }
        fun of(color: Color, type: PieceType): Piece = all[color.ordinal * 6 + type.ordinal]
        fun fromFen(c: Char): Piece? {
            val type = PieceType.entries.firstOrNull { it.letter == c.uppercaseChar() } ?: return null
            return of(if (c.isUpperCase()) Color.WHITE else Color.BLACK, type)
        }
    }
}

/** Squares are 0..63 with a1 = 0, b1 = 1, ... h1 = 7, a2 = 8, ... h8 = 63. */
object Sq {
    fun file(sq: Int) = sq and 7
    fun rank(sq: Int) = sq shr 3
    fun make(file: Int, rank: Int) = rank * 8 + file
    fun valid(file: Int, rank: Int) = file in 0..7 && rank in 0..7
    fun name(sq: Int) = "${'a' + file(sq)}${'1' + rank(sq)}"
    fun parse(s: String): Int {
        require(s.length == 2 && s[0] in 'a'..'h' && s[1] in '1'..'8') { "Bad square: $s" }
        return make(s[0] - 'a', s[1] - '1')
    }
}

data class Move(val from: Int, val to: Int, val promotion: PieceType? = null) {
    /** Long algebraic notation, e.g. e2e4 or e7e8q. */
    val uci: String
        get() = Sq.name(from) + Sq.name(to) + (promotion?.letter?.lowercaseChar()?.toString() ?: "")

    override fun toString() = uci

    companion object {
        fun fromUci(s: String): Move {
            require(s.length in 4..5) { "Bad move: $s" }
            val promo = if (s.length == 5) PieceType.entries.first { it.letter == s[4].uppercaseChar() } else null
            return Move(Sq.parse(s.substring(0, 2)), Sq.parse(s.substring(2, 4)), promo)
        }
    }
}

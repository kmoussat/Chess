package chess.engine

/** Description of a piece for the piece guide, with a position that demonstrates its movement. */
data class PieceInfo(
    val type: PieceType,
    val name: String,
    val points: String,
    val moves: String,
    val special: String,
    val tip: String,
    /** A position with a white [type] on [square], to show its moves. */
    val demoFen: String,
    val square: String,
)

object PieceGuide {
    val all: List<PieceInfo> = listOf(
        PieceInfo(
            PieceType.PAWN, "Pawn", "1 point",
            "Moves one square straight forward, or two squares on its first move. Captures one square diagonally forward.",
            "Promotes to a queen, rook, bishop or knight on the last rank. Can capture en passant.",
            "Pawns are the soul of chess: they cannot move backwards, so think before pushing them.",
            "4k3/8/8/8/8/3p1p2/4P3/4K3 w - - 0 1", "e2",
        ),
        PieceInfo(
            PieceType.KNIGHT, "Knight", "3 points",
            "Moves in an L shape: two squares one way and one square sideways.",
            "The only piece that can jump over other pieces.",
            "Knights are strongest near the centre. A knight on the edge controls few squares.",
            "4k3/8/3p4/8/4N3/8/5P2/4K3 w - - 0 1", "e4",
        ),
        PieceInfo(
            PieceType.BISHOP, "Bishop", "3 points",
            "Moves any number of squares diagonally.",
            "Always stays on one colour of square. Two bishops together cover both colours.",
            "Bishops love open diagonals. Keep your pawns off the colour of your own bishop when you can.",
            "4k3/6p1/8/8/3B4/8/1P6/4K3 w - - 0 1", "d4",
        ),
        PieceInfo(
            PieceType.ROOK, "Rook", "5 points",
            "Moves any number of squares along a rank or a file.",
            "Takes part in castling together with the king.",
            "Rooks are strongest on open files and on the seventh rank. They need space, so they join the game late.",
            "4k3/8/8/8/3R2p1/8/3P4/4K3 w - - 0 1", "d4",
        ),
        PieceInfo(
            PieceType.QUEEN, "Queen", "9 points",
            "Moves any number of squares along a rank, a file or a diagonal: rook and bishop combined.",
            "The most powerful piece, but not the one to bring out first.",
            "Do not trade your queen for lesser pieces. Early queen attacks are easy to chase away.",
            "4k3/8/5p2/8/3Q4/8/1P4P1/4K3 w - - 0 1", "d4",
        ),
        PieceInfo(
            PieceType.KING, "King", "priceless",
            "Moves one square in any direction.",
            "Cannot move into check. Castling lets it move two squares towards a rook.",
            "Keep your king safe in the opening and middlegame, then use it as a fighting piece in the endgame.",
            "4k3/8/3p4/8/3K4/8/8/8 w - - 0 1", "d4",
        ),
    )

    fun of(type: PieceType): PieceInfo = all.first { it.type == type }
}

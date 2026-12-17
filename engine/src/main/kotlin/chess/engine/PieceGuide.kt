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
    val all: List<PieceInfo> by Tr.localized { buildAll() }

    private fun buildAll(): List<PieceInfo> = listOf(
        PieceInfo(
            PieceType.PAWN, Tr.t("guide_pawn_name", "Pawn"), Tr.t("guide_pawn_points", "1 point"),
            Tr.t("guide_pawn_moves", "Moves one square straight forward, or two squares on its first move. Captures one square diagonally forward."),
            Tr.t("guide_pawn_special", "Promotes to a queen, rook, bishop or knight on the last rank. Can capture en passant."),
            Tr.t("guide_pawn_tip", "Pawns are the soul of chess: they cannot move backwards, so think before pushing them."),
            "4k3/8/8/8/8/3p1p2/4P3/4K3 w - - 0 1", "e2",
        ),
        PieceInfo(
            PieceType.KNIGHT, Tr.t("guide_knight_name", "Knight"), Tr.t("guide_knight_points", "3 points"),
            Tr.t("guide_knight_moves", "Moves in an L shape: two squares one way and one square sideways."),
            Tr.t("guide_knight_special", "The only piece that can jump over other pieces."),
            Tr.t("guide_knight_tip", "Knights are strongest near the centre. A knight on the edge controls few squares."),
            "4k3/8/3p4/8/4N3/8/5P2/4K3 w - - 0 1", "e4",
        ),
        PieceInfo(
            PieceType.BISHOP, Tr.t("guide_bishop_name", "Bishop"), Tr.t("guide_bishop_points", "3 points"),
            Tr.t("guide_bishop_moves", "Moves any number of squares diagonally."),
            Tr.t("guide_bishop_special", "Always stays on one colour of square. Two bishops together cover both colours."),
            Tr.t("guide_bishop_tip", "Bishops love open diagonals. Keep your pawns off the colour of your own bishop when you can."),
            "4k3/6p1/8/8/3B4/8/1P6/4K3 w - - 0 1", "d4",
        ),
        PieceInfo(
            PieceType.ROOK, Tr.t("guide_rook_name", "Rook"), Tr.t("guide_rook_points", "5 points"),
            Tr.t("guide_rook_moves", "Moves any number of squares along a rank or a file."),
            Tr.t("guide_rook_special", "Takes part in castling together with the king."),
            Tr.t("guide_rook_tip", "Rooks are strongest on open files and on the seventh rank. They need space, so they join the game late."),
            "4k3/8/8/8/3R2p1/8/3P4/4K3 w - - 0 1", "d4",
        ),
        PieceInfo(
            PieceType.QUEEN, Tr.t("guide_queen_name", "Queen"), Tr.t("guide_queen_points", "9 points"),
            Tr.t("guide_queen_moves", "Moves any number of squares along a rank, a file or a diagonal: rook and bishop combined."),
            Tr.t("guide_queen_special", "The most powerful piece, but not the one to bring out first."),
            Tr.t("guide_queen_tip", "Do not trade your queen for lesser pieces. Early queen attacks are easy to chase away."),
            "4k3/8/5p2/8/3Q4/8/1P4P1/4K3 w - - 0 1", "d4",
        ),
        PieceInfo(
            PieceType.KING, Tr.t("guide_king_name", "King"), Tr.t("guide_king_points", "priceless"),
            Tr.t("guide_king_moves", "Moves one square in any direction."),
            Tr.t("guide_king_special", "Cannot move into check. Castling lets it move two squares towards a rook."),
            Tr.t("guide_king_tip", "Keep your king safe in the opening and middlegame, then use it as a fighting piece in the endgame."),
            "4k3/8/3p4/8/3K4/8/8/8 w - - 0 1", "d4",
        ),
    )

    fun of(type: PieceType): PieceInfo = all.first { it.type == type }
}

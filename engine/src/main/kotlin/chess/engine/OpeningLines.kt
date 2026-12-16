package chess.engine

/** A main line from a popular opening, to be studied and then practised from one side. */
data class OpeningLine(
    val id: String,
    val name: String,
    val youPlay: Color,
    val family: String,
    val idea: String,
    /** Moves in SAN (PGN movetext without result). */
    val moves: String,
    /** Short comments keyed like "3.Bc4" (White's third move) or "3...Bc5" (Black's third move). */
    val notes: List<Pair<String, String>>,
) {
    fun game(): Game = Pgn.parse(moves) ?: error("Opening $id has illegal moves")

    /** The comment for [ply] (1 = White's first move), or null. */
    fun noteAt(ply: Int, san: String): String? {
        val key = if (ply % 2 == 1) "${(ply + 1) / 2}.$san" else "${ply / 2}...$san"
        return notes.firstOrNull { it.first == key }?.second
    }

    val difficulty: Int get() = (game().moves.size / 6).coerceIn(1, 5)
}

object OpeningLines {
    val all: List<OpeningLine> = listOf(
        OpeningLine(
            "italian", "Italian Game", Color.WHITE, "Open games",
            "Develop fast, aim the bishop at f7 and build a strong centre with c3 and d3.",
            "1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 4. c3 Nf6 5. d3 d6 6. O-O O-O 7. Re1 a6 8. Bb3 Ba7 9. h3",
            listOf(
                "1.e4" to "Claim the centre and open lines for the queen and the bishop.",
                "2.Nf3" to "Develops a knight and attacks the pawn on e5.",
                "3.Bc4" to "The bishop eyes f7, the weakest point near Black's king.",
                "4.c3" to "Prepares d4 to build a big pawn centre.",
                "5.d3" to "A calm, solid set-up. White keeps the tension and plays on both wings later.",
                "6.O-O" to "Castle: king safe, rook ready for the e-file.",
            ),
        ),
        OpeningLine(
            "ruylopez", "Ruy Lopez", Color.WHITE, "Open games",
            "Pressure the knight that guards e5 and keep a long-term initiative.",
            "1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 Nf6 5. O-O Be7 6. Re1 b5 7. Bb3 d6 8. c3 O-O 9. h3",
            listOf(
                "3.Bb5" to "The bishop pressures the knight that defends e5.",
                "4.Ba4" to "Keeps the bishop; retreating to a4 keeps the pin on the long run.",
                "5.O-O" to "White castles and lets the e4 pawn be defended by the rook later.",
                "6.Re1" to "Protects e4 so that the knight on f6 cannot take it.",
                "7.Bb3" to "The bishop retreats to a safe diagonal, aiming at f7.",
                "8.c3" to "Prepares d4 and gives the bishop a retreat square on c2.",
            ),
        ),
        OpeningLine(
            "scotch", "Scotch Game", Color.WHITE, "Open games",
            "Open the centre immediately with d4 and get active pieces.",
            "1. e4 e5 2. Nf3 Nc6 3. d4 exd4 4. Nxd4 Nf6 5. Nxc6 bxc6 6. e5 Qe7 7. Qe2 Nd5 8. c4 Nb6",
            listOf(
                "3.d4" to "White strikes at the centre straight away.",
                "4.Nxd4" to "The knight lands on a strong central square.",
                "5.Nxc6" to "Trades off Black's active knight and damages the pawn structure.",
                "6.e5" to "Gains space and attacks the knight on f6.",
                "7.Qe2" to "Defends the e5 pawn and pins the black queen to the e-file.",
            ),
        ),
        OpeningLine(
            "london", "London System", Color.WHITE, "Queen's pawn",
            "A simple, solid set-up that works against almost anything: bishop out, e3, Nf3, c3.",
            "1. d4 d5 2. Bf4 Nf6 3. e3 e6 4. Nf3 Bd6 5. Bg3 O-O 6. Nbd2 c5 7. c3 Nc6 8. Bd3",
            listOf(
                "2.Bf4" to "Develop the bishop before playing e3, so it is not locked in.",
                "3.e3" to "Solid: supports d4 and opens the bishop on f1.",
                "5.Bg3" to "Offers a bishop trade, or keeps the diagonal controlled.",
                "7.c3" to "A sturdy pawn chain protects d4.",
            ),
        ),
        OpeningLine(
            "qgwhite", "Queen's Gambit", Color.WHITE, "Queen's pawn",
            "Offer a pawn for the centre; Black cannot hold it easily.",
            "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5 Be7 5. e3 O-O 6. Nf3 h6 7. Bh4 b6 8. cxd5 Nxd5 9. Bxe7 Qxe7 10. Nxd5 exd5",
            listOf(
                "2.c4" to "The Queen's Gambit: White fights for the centre with a flank pawn.",
                "4.Bg5" to "Pins the knight against the queen and adds pressure on d5.",
                "8.cxd5" to "Releases the tension in the centre.",
                "9.Bxe7" to "A trade of White's good bishop for a defender.",
            ),
        ),
        OpeningLine(
            "english", "English Opening", Color.WHITE, "Flank openings",
            "Control the centre from the side with the c-pawn and a fianchettoed bishop.",
            "1. c4 e5 2. Nc3 Nf6 3. Nf3 Nc6 4. g3 d5 5. cxd5 Nxd5 6. Bg2 Nb6 7. O-O Be7 8. d3 O-O",
            listOf(
                "1.c4" to "White controls d5 and keeps options for the centre.",
                "4.g3" to "Prepares the fianchetto: the bishop will sit on g2.",
                "6.Bg2" to "The bishop is powerful on the long diagonal.",
                "7.O-O" to "King to safety before the centre opens.",
            ),
        ),
        OpeningLine(
            "kga", "King's Gambit", Color.WHITE, "Open games",
            "Sacrifice a pawn for rapid development and a direct attack on the king.",
            "1. e4 e5 2. f4 exf4 3. Nf3 g5 4. h4 g4 5. Ne5 Nf6 6. Bc4 d5 7. exd5 Bd6",
            listOf(
                "2.f4" to "The King's Gambit: White offers a pawn to open the f-file.",
                "3.Nf3" to "Develops while stopping ...Qh4+.",
                "4.h4" to "Strikes at the g5 pawn that tries to keep the extra pawn.",
                "5.Ne5" to "The knight lands on a strong central outpost.",
            ),
        ),
        OpeningLine(
            "najdorf", "Sicilian Najdorf", Color.BLACK, "Sicilian",
            "Fight for the centre asymmetrically; ...a6 prepares ...e5 or ...b5.",
            "1. e4 c5 2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 a6 6. Be3 e5 7. Nb3 Be6 8. f3 Be7 9. Qd2 O-O 10. O-O-O Nbd7",
            listOf(
                "1...c5" to "The Sicilian: Black fights for the centre without copying White.",
                "2...d6" to "Prepares ...Nf6 and keeps e5 in check.",
                "3...cxd4" to "Trades the wing pawn for White's central d-pawn.",
                "5...a6" to "The Najdorf move: stops Nb5 and prepares ...b5 or ...e5.",
                "6...e5" to "Kicks the knight away and claims the centre.",
            ),
        ),
        OpeningLine(
            "french", "French Defence", Color.BLACK, "Closed defences",
            "Build a solid pawn chain and strike at the centre with ...c5.",
            "1. e4 e6 2. d4 d5 3. Nc3 Nf6 4. Bg5 Be7 5. e5 Nfd7 6. Bxe7 Qxe7 7. f4 O-O 8. Nf3 c5 9. Qd2 Nc6",
            listOf(
                "1...e6" to "Prepares ...d5 and a solid centre.",
                "2...d5" to "Challenges the e4 pawn at once.",
                "5...Nfd7" to "The knight steps back and attacks the e5 pawn.",
                "8...c5" to "The key break: Black attacks White's pawn chain at its base.",
            ),
        ),
        OpeningLine(
            "caro", "Caro-Kann Defence", Color.BLACK, "Closed defences",
            "A very solid defence: prepare ...d5 with ...c6 and develop the light bishop first.",
            "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. Ng3 Bg6 6. h4 h6 7. Nf3 Nd7 8. h5 Bh7 9. Bd3 Bxd3 10. Qxd3 e6",
            listOf(
                "1...c6" to "Prepares ...d5 with pawn support, without blocking the bishop.",
                "4...Bf5" to "The bishop comes out before ...e6 closes its diagonal.",
                "6...h6" to "Keeps the bishop safe from h5 pushes.",
                "10...e6" to "Black is solid and ready to castle and play ...Ngf6.",
            ),
        ),
        OpeningLine(
            "kid", "King's Indian Defence", Color.BLACK, "Indian defences",
            "Let White build a big centre, then attack it with ...e5 and a kingside attack.",
            "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6 5. Nf3 O-O 6. Be2 e5 7. O-O Nc6 8. d5 Ne7",
            listOf(
                "2...g6" to "Prepares the fianchetto of the bishop.",
                "3...Bg7" to "The bishop will aim at White's centre and queenside.",
                "6...e5" to "Black strikes at the centre.",
                "8...Ne7" to "The knight heads for the kingside, where Black plans to attack.",
            ),
        ),
        OpeningLine(
            "qgd", "Queen's Gambit Declined", Color.BLACK, "Closed defences",
            "Decline the pawn and keep a firm hold on d5.",
            "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5 Be7 5. e3 O-O 6. Nf3 h6 7. Bh4 b6",
            listOf(
                "2...e6" to "Black keeps the d5 pawn firmly protected.",
                "4...Be7" to "Breaks the pin and prepares castling.",
                "6...h6" to "Asks the bishop what it wants to do.",
                "7...b6" to "The Tartakower set-up: the bishop will go to b7.",
            ),
        ),
        OpeningLine(
            "scandi", "Scandinavian Defence", Color.BLACK, "Closed defences",
            "Challenge e4 at once; the queen comes out early but is developed with tempo.",
            "1. e4 d5 2. exd5 Qxd5 3. Nc3 Qa5 4. d4 Nf6 5. Nf3 c6 6. Bc4 Bf5 7. Bd2 e6",
            listOf(
                "1...d5" to "Black immediately attacks the centre pawn.",
                "2...Qxd5" to "Recaptures at once, with the queen in the centre.",
                "3...Qa5" to "The queen avoids the knight and keeps an eye on the centre.",
                "6...Bf5" to "The bishop is developed outside the pawn chain.",
            ),
        ),
        OpeningLine(
            "petrov", "Petrov's Defence", Color.BLACK, "Open games",
            "Copy White's development and counter-attack in the centre.",
            "1. e4 e5 2. Nf3 Nf6 3. Nxe5 d6 4. Nf3 Nxe4 5. d4 d5 6. Bd3 Nc6 7. O-O Be7 8. c4 Nb4",
            listOf(
                "2...Nf6" to "Black counter-attacks the e4 pawn instead of defending e5.",
                "3...d6" to "Kicks the knight away before capturing on e4. Never take at once on e4.",
                "4...Nxe4" to "Now Black wins the pawn back.",
                "5...d5" to "Black takes a firm hold on the centre.",
            ),
        ),
        OpeningLine(
            "slav", "Slav Defence", Color.BLACK, "Closed defences",
            "Support d5 with ...c6 while keeping the light-squared bishop free.",
            "1. d4 d5 2. c4 c6 3. Nf3 Nf6 4. Nc3 dxc4 5. a4 Bf5 6. e3 e6 7. Bxc4 Bb4 8. O-O Nbd7",
            listOf(
                "2...c6" to "Holds d5 without blocking the bishop on c8.",
                "4...dxc4" to "Black takes the pawn; White's a4 stops ...b5.",
                "5...Bf5" to "The bishop comes out before ...e6.",
                "7...Bb4" to "Pins the knight and prepares to castle.",
            ),
        ),
    )

    fun byId(id: String): OpeningLine? = all.firstOrNull { it.id == id }
}

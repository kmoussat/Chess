package chess.engine

/** Parsing SAN moves, and reading / writing PGN. */
object Pgn {
    private fun clean(s: String) = s.trimEnd('+', '#', '!', '?').replace("0-0", "O-O").replace('0', 'O')

    /** Finds the legal move in [pos] whose SAN (or long algebraic form) matches [text]. */
    fun parseSan(pos: Position, text: String): Move? {
        val want = clean(text)
        val legal = pos.legalMoves()
        legal.firstOrNull { clean(toSan(pos, it)) == want }?.let { return it }
        legal.firstOrNull { it.uci == want.lowercase() }?.let { return it }
        // tolerate over-disambiguated SAN such as Ngf3 or Ng1f3 (extra file, rank or full from-square)
        legal.firstOrNull {
            val pc = pos[it.from] ?: return@firstOrNull false
            if (pc.type == PieceType.PAWN) return@firstOrNull false
            val letter = pc.type.letter.toString()
            val to = Sq.name(it.to)
            val from = Sq.name(it.from)
            val variants = listOf(letter + from[0] + to, letter + from[1] + to, letter + from + to)
            variants.any { v -> v == want.replace("x", "") }
        }?.let { return it }
        // tolerate "e8Q" style promotions without "="
        val noEq = want.replace("=", "")
        return legal.firstOrNull { clean(toSan(pos, it)).replace("=", "") == noEq }
    }

    fun export(
        game: Game,
        white: String = "White",
        black: String = "Black",
        result: String = "*",
        event: String = "Casual game",
        date: String = "????.??.??",
    ): String {
        val sb = StringBuilder()
        fun tag(k: String, v: String) = sb.append("[$k \"$v\"]\n")
        tag("Event", event)
        tag("Site", "Chess app")
        tag("Date", date)
        tag("Round", "-")
        tag("White", white)
        tag("Black", black)
        tag("Result", result)
        if (game.startPosition.toFen() != Position.START_FEN) {
            tag("SetUp", "1")
            tag("FEN", game.startPosition.toFen())
        }
        sb.append('\n')
        val start = game.startPosition
        var moveNo = start.fullmoveNumber
        var whiteToMove = start.turn == Color.WHITE
        val body = StringBuilder()
        for ((i, s) in game.san.withIndex()) {
            if (whiteToMove) body.append("$moveNo. ") else if (i == 0) body.append("$moveNo... ")
            body.append(s).append(' ')
            if (!whiteToMove) moveNo++
            whiteToMove = !whiteToMove
        }
        body.append(result)
        sb.append(body)
        sb.append('\n')
        return sb.toString()
    }

    /** Parses the first game in [text]. Returns null if it is not valid PGN or FEN. */
    fun parse(text: String): Game? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        // a bare FEN
        if (!trimmed.contains('[') && trimmed.count { it == '/' } == 7) {
            return runCatching { Game(Position.fromFen(trimmed)) }.getOrNull()
        }
        val tags = Regex("""\[(\w+)\s+"([^"]*)"\]""").findAll(trimmed).associate { it.groupValues[1] to it.groupValues[2] }
        var body = trimmed.replace(Regex("""\[[^\]]*\]"""), " ")
        body = body.replace(Regex("""\{[^}]*\}"""), " ").replace(Regex(""";[^\n]*"""), " ")
        // remove (possibly nested) variations
        var prev: String
        do {
            prev = body
            body = body.replace(Regex("""\([^()]*\)"""), " ")
        } while (body != prev)
        body = body.replace(Regex("""\$\d+"""), " ")
        val start = tags["FEN"]?.let { runCatching { Position.fromFen(it) }.getOrNull() } ?: Position.initial()
        val game = Game(start)
        for (raw in body.split(Regex("\\s+"))) {
            var tok = raw.trim()
            if (tok.isEmpty()) continue
            if (tok in setOf("1-0", "0-1", "1/2-1/2", "*")) break
            tok = tok.replace(Regex("""^\d+\.+"""), "")
            if (tok.isEmpty()) continue
            val move = parseSan(game.position, tok) ?: return null
            if (!game.play(move)) return null
        }
        return game
    }
}

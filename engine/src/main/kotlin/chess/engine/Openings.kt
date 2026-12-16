package chess.engine

/** A small opening book used only to name the opening being played. */
object Openings {
    private class Entry(val moves: List<String>, val name: String)

    private val entries: List<Entry> = """
e4|King's Pawn Game
e4 e5|Open Game
e4 e5 Nf3|King's Knight Opening
e4 e5 Nf3 Nc6|King's Knight Opening
e4 e5 Nf3 Nc6 Bb5|Ruy Lopez
e4 e5 Nf3 Nc6 Bb5 a6|Ruy Lopez: Morphy Defense
e4 e5 Nf3 Nc6 Bb5 Nf6|Ruy Lopez: Berlin Defense
e4 e5 Nf3 Nc6 Bc4|Italian Game
e4 e5 Nf3 Nc6 Bc4 Bc5|Italian Game: Giuoco Piano
e4 e5 Nf3 Nc6 Bc4 Nf6|Italian Game: Two Knights Defense
e4 e5 Nf3 Nc6 d4|Scotch Game
e4 e5 Nf3 Nc6 Nc3 Nf6|Four Knights Game
e4 e5 Nf3 Nc6 Nc3|Three Knights Game
e4 e5 Nf3 Nf6|Petrov's Defense
e4 e5 Nf3 d6|Philidor Defense
e4 e5 Nf3 Nc6 Bb5 f5|Ruy Lopez: Schliemann Defense
e4 e5 f4|King's Gambit
e4 e5 f4 exf4|King's Gambit Accepted
e4 e5 Bc4|Bishop's Opening
e4 e5 Nc3|Vienna Game
e4 e5 d4 exd4|Center Game
e4 c5|Sicilian Defense
e4 c5 Nf3 d6|Sicilian Defense: Najdorf and Dragon setups
e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 a6|Sicilian Defense: Najdorf Variation
e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 g6|Sicilian Defense: Dragon Variation
e4 c5 Nf3 Nc6|Sicilian Defense: Old Sicilian
e4 c5 Nf3 e6|Sicilian Defense: French Variation
e4 c5 Nc3|Sicilian Defense: Closed
e4 c5 c3|Sicilian Defense: Alapin Variation
e4 e6|French Defense
e4 e6 d4 d5|French Defense
e4 e6 d4 d5 Nc3|French Defense: Classical and Winawer
e4 e6 d4 d5 Nd2|French Defense: Tarrasch Variation
e4 e6 d4 d5 e5|French Defense: Advance Variation
e4 c6|Caro-Kann Defense
e4 c6 d4 d5|Caro-Kann Defense
e4 c6 d4 d5 e5|Caro-Kann Defense: Advance Variation
e4 c6 d4 d5 Nc3 dxe4 Nxe4|Caro-Kann Defense: Classical Variation
e4 d5|Scandinavian Defense
e4 d5 exd5 Qxd5|Scandinavian Defense: Main Line
e4 Nf6|Alekhine's Defense
e4 d6|Pirc Defense
e4 g6|Modern Defense
d4|Queen's Pawn Game
d4 d5|Closed Game
d4 d5 c4|Queen's Gambit
d4 d5 c4 dxc4|Queen's Gambit Accepted
d4 d5 c4 e6|Queen's Gambit Declined
d4 d5 c4 c6|Slav Defense
d4 d5 Nf3|Queen's Pawn Game: Zukertort
d4 d5 Bf4|London System
d4 Nf6|Indian Defense
d4 Nf6 c4 g6|King's Indian Defense
d4 Nf6 c4 g6 Nc3 Bg7 e4 d6|King's Indian Defense: Classical
d4 Nf6 c4 e6|Indian Defense: Normal Variations
d4 Nf6 c4 e6 Nc3 Bb4|Nimzo-Indian Defense
d4 Nf6 c4 e6 Nf3 b6|Queen's Indian Defense
d4 Nf6 c4 c5|Benoni Defense
d4 Nf6 c4 e6 g3|Catalan Opening
d4 Nf6 Bg5|Trompowsky Attack
d4 Nf6 Nf3 g6 Bf4|London System
d4 Nf6 Nf3 e6 Bf4|London System
d4 f5|Dutch Defense
d4 d5 Nf3 Nf6 Bf4|London System
c4|English Opening
c4 e5|English Opening: Reversed Sicilian
c4 c5|English Opening: Symmetrical Variation
c4 Nf6|English Opening: Anglo-Indian Defense
Nf3|Zukertort Opening
Nf3 d5|Zukertort Opening
Nf3 Nf6 c4|English Opening: Anglo-Indian
Nf3 d5 g3|King's Indian Attack
Nf3 Nf6 g3|King's Indian Attack
b3|Nimzo-Larsen Attack
f4|Bird's Opening
g3|King's Fianchetto Opening
b4|Polish Opening
e3|Van't Kruijs Opening
Nc3|Dunst Opening
""".trim().lines().map { line ->
        val (m, n) = line.split('|')
        Entry(m.trim().split(' '), n.trim())
    }

    /** All book lines, for tests. */
    internal fun lines(): List<List<String>> = entries.map { it.moves }

    /** The name of the longest book line that is a prefix of [san] (moves without check marks), or null. */
    fun nameFor(san: List<String>): String? {
        if (san.isEmpty()) return null
        val clean = san.map { it.trimEnd('+', '#', '!', '?') }
        var best: Entry? = null
        for (e in entries) {
            if (e.moves.size > clean.size) continue
            if (e.moves.indices.all { e.moves[it] == clean[it] } && (best == null || e.moves.size >= best.moves.size)) best = e
        }
        return best?.name
    }
}

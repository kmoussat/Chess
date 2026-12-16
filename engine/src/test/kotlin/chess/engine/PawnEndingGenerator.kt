package chess.engine

import java.util.concurrent.ConcurrentLinkedQueue

/** Offline tool: finds king-and-pawn endings with exactly one winning first move (verified by search). */
fun main() {
    val found = ConcurrentLinkedQueue<String>()
    val squares = (0 until 64).toList()
    val jobs = ArrayList<Pair<Int, Int>>() // pawn square, white king square
    for (pf in 2..5) for (pr in 4..5) for (wk in squares) jobs.add(Sq.make(pf, pr) to wk)
    jobs.shuffle(java.util.Random(11))
    val threads = (1..Runtime.getRuntime().availableProcessors().coerceAtLeast(2)).map { t ->
        Thread {
            val searcher = Searcher(11, 60_000)
            var i = t - 1
            while (i < jobs.size && found.size < 60) {
                val (pawn, wk) = jobs[i]
                i += Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
                if (wk == pawn || kotlin.math.abs(Sq.file(wk) - Sq.file(pawn)) > 2 || Sq.rank(wk) < 2) continue
                val rnd = java.util.Random((pawn * 100 + wk).toLong())
                repeat(3) {
                    val bk = rnd.nextInt(64)
                    if (bk == pawn || bk == wk) return@repeat
                    if (kotlin.math.abs(Sq.file(bk) - Sq.file(wk)) <= 1 && kotlin.math.abs(Sq.rank(bk) - Sq.rank(wk)) <= 1) return@repeat
                    if (Sq.rank(bk) < 4) return@repeat
                    val board = arrayOfNulls<Piece>(64)
                    board[pawn] = Piece.of(Color.WHITE, PieceType.PAWN)
                    board[wk] = Piece.of(Color.WHITE, PieceType.KING)
                    board[bk] = Piece.of(Color.BLACK, PieceType.KING)
                    val pos = Position(board, Color.WHITE, 0, -1, 0, 1)
                    if (pos.inCheck(Color.BLACK) || pos.inCheck(Color.WHITE)) return@repeat
                    val scores = searcher.rootScores(pos, 11, 30_000)
                    val winners = scores.filter { it.second >= 700 }
                    val others = scores.filter { it.second < 300 }
                    if (winners.size == 1 && others.size == scores.size - 1 && scores.size >= 3) {
                        found.add("${pos.toFen()};${winners[0].first.uci}")
                    }
                }
            }
        }.also { it.start() }
    }
    threads.forEach { it.join() }
    java.io.File("build/pawn-endings.txt").writeText(found.joinToString("\n") + "\n")
    println("found ${found.size}")
}

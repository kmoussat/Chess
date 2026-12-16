package chess.engine

import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

/** Offline tool: `./gradlew :engine:generatePuzzles` writes app/src/main/assets/puzzles.txt. */
fun main(args: Array<String>) {
    val out = File(args.getOrElse(0) { "../app/src/main/assets/puzzles.txt" })
    val want1 = 40
    val want2 = 70
    val seen = ConcurrentHashMap<String, Boolean>()
    val found1 = ConcurrentHashMap<String, String>()
    val found2 = ConcurrentHashMap<String, String>()
    val games = AtomicInteger()
    val threads = (1..Runtime.getRuntime().availableProcessors().coerceAtLeast(2)).map { t ->
        Thread {
            val rnd = Random(1000 + t)
            val searcher = Searcher(2, 60, 250, rnd)
            while (found1.size < want1 || found2.size < want2) {
                games.incrementAndGet()
                val g = Game()
                var ply = 0
                while (!g.status().isOver && ply < 90 && (found1.size < want1 || found2.size < want2)) {
                    val pos = g.position
                    if (ply >= 14 && pos.board.count { it != null } >= 7) {
                        val key = pos.repetitionKey()
                        if (seen.putIfAbsent(key, true) == null) {
                            val m1 = MateSolver.mateMoves(pos, 1)
                            if (m1.size == 1 && found1.size < want1) {
                                found1[pos.toFen()] = m1[0].uci
                            } else if (m1.isEmpty() && found2.size < want2 && pos.legalMoves().size >= 12) {
                                val m2 = MateSolver.mateMoves(pos, 2)
                                if (m2.size == 1) found2[pos.toFen()] = m2[0].uci
                            }
                        }
                    }
                    val legal = g.legalMoves()
                    val move = if (ply < 8) legal[rnd.nextInt(legal.size)] else searcher.bestMove(pos) ?: break
                    g.play(move)
                    ply++
                }
            }
        }.also { it.start() }
    }
    threads.forEach { it.join() }
    val lines = mutableListOf("# fen;mateIn;firstMove  (generated from engine self-play, each has a unique mating first move)")
    found1.entries.sortedBy { it.key }.take(want1).forEach { lines.add("${it.key};1;${it.value}") }
    found2.entries.sortedBy { it.key }.take(want2).forEach { lines.add("${it.key};2;${it.value}") }
    out.parentFile.mkdirs()
    out.writeText(lines.joinToString("\n") + "\n")
    println("Wrote ${lines.size - 1} puzzles to ${out.absolutePath} after ${games.get()} games")
}

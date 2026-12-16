package puech.moussat.netchess

import chess.engine.GreatGames
import chess.engine.Lessons
import puech.moussat.netchess.ui.IconKind

/** A snapshot of everything achievements are computed from. */
class StatsView(val map: Map<String, Int>, val lessonsDone: Int, val bestStreak: Int) {
    fun get(key: String) = map[key] ?: 0
    fun sumEndingWith(prefix: String, suffix: String) = map.filterKeys { it.startsWith(prefix) && it.endsWith(suffix) }.values.sum()
    fun countKeys(prefix: String, min: Int = 1) = map.filterKeys { it.startsWith(prefix) }.values.count { it >= min }
    fun countWhere(prefix: String, predicate: (Int) -> Boolean) =
        map.filterKeys { it.startsWith(prefix) && it.count { c -> c == '.' } == 1 }.values.count(predicate)
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: IconKind,
    val target: Int,
    val group: String,
    val value: (StatsView) -> Int,
)

object Achievements {
    val all: List<Achievement> = listOf(
        Achievement("first_lesson", "First lesson", "Complete a lesson in Learn mode.", IconKind.BOOK, 1, "Learning") { it.lessonsDone },
        Achievement("graduate", "Graduate", "Complete every lesson.", IconKind.BOOK, Lessons.all.size, "Learning") { it.lessonsDone },
        Achievement("film3", "Film buff", "Watch three great games to the end.", IconKind.FILM, 3, "Learning") { it.countWhere("watched.") { v -> v > 0 } },
        Achievement("film_all", "Historian", "Watch every great game to the end.", IconKind.FILM, GreatGames.all.size, "Learning") { it.countWhere("watched.") { v -> v > 0 } },

        Achievement("first_win", "First victory", "Beat the computer once.", IconKind.TROPHY, 1, "Games") { it.get("games.won") },
        Achievement("win10", "Ten wins", "Win ten games against the computer.", IconKind.TROPHY, 10, "Games") { it.get("games.won") },
        Achievement("beat_beginner", "Beat Beginner", "Win against the Beginner level.", IconKind.STAR, 1, "Games") { it.get("won.BEGINNER") },
        Achievement("beat_casual", "Beat Casual", "Win against the Casual level.", IconKind.STAR, 1, "Games") { it.get("won.CASUAL") },
        Achievement("beat_club", "Beat Club", "Win against the Club level.", IconKind.STAR, 1, "Games") { it.get("won.CLUB") },
        Achievement("beat_strong", "Beat Strong", "Win against the Strong level.", IconKind.STAR, 1, "Games") { it.get("won.STRONG") },
        Achievement("beat_master", "Giant killer", "Win against the Master level.", IconKind.STAR, 1, "Games") { it.get("won.MASTER") },
        Achievement("mate10", "Finisher", "Deliver checkmate ten times.", IconKind.CHECK, 10, "Games") { it.get("mates") },
        Achievement("promote", "Queen me", "Promote a pawn in a game.", IconKind.SPARK, 1, "Games") { it.get("promotions") },
        Achievement("draw", "Hold the line", "Draw a game against the computer.", IconKind.EQUALS, 1, "Games") { it.get("games.draw") },
        Achievement("veteran", "Veteran", "Play 25 games.", IconKind.CLOCK, 25, "Games") { it.get("games.played") },

        Achievement("puzzle1", "Puzzle starter", "Solve a puzzle.", IconKind.PUZZLE, 1, "Puzzles") { it.get("puzzles.solved") },
        Achievement("puzzle10", "Puzzle fan", "Solve ten puzzles.", IconKind.PUZZLE, 10, "Puzzles") { it.get("puzzles.solved") },
        Achievement("puzzle50", "Puzzle master", "Solve fifty puzzles.", IconKind.PUZZLE, 50, "Puzzles") { it.get("puzzles.solved") },
        Achievement("mate2", "Two-move mate", "Solve a mate in 2 puzzle.", IconKind.PUZZLE, 1, "Puzzles") { it.get("puzzles.m2") },
        Achievement("fork5", "Fork finder", "Solve five fork puzzles.", IconKind.PUZZLE, 5, "Puzzles") { it.get("puzzles.theme.fork") },
        Achievement("pin5", "Pin pro", "Solve five pin puzzles.", IconKind.PUZZLE, 5, "Puzzles") { it.get("puzzles.theme.pin") },
        Achievement("backrank3", "Back-rank hunter", "Solve three back-rank mate puzzles.", IconKind.CHECK, 3, "Puzzles") { it.get("puzzles.theme.backRankMate") },
        Achievement("hard1", "Hard nut", "Solve a Hard puzzle.", IconKind.STAR, 1, "Puzzles") { it.get("puzzles.hard") },
        Achievement("tactician", "Tactician", "Solve puzzles from eight different themes.", IconKind.SPARK, 8, "Puzzles") { it.countKeys("puzzles.theme.") },
        Achievement("streak3", "On a roll", "Solve the daily puzzle three days in a row.", IconKind.FLAME, 3, "Puzzles") { it.bestStreak },
        Achievement("streak7", "Week streak", "Solve the daily puzzle seven days in a row.", IconKind.FLAME, 7, "Puzzles") { it.bestStreak },
        Achievement("streak30", "Month streak", "Solve the daily puzzle thirty days in a row.", IconKind.FLAME, 30, "Puzzles") { it.bestStreak },

        Achievement("endgame1", "Endgame apprentice", "Solve an endgame drill.", IconKind.FLAG, 1, "Trainers") { it.sumEndingWith("end.", ".solved") },
        Achievement("endgame25", "Endgame expert", "Solve 25 endgame drills.", IconKind.FLAG, 25, "Trainers") { it.sumEndingWith("end.", ".solved") },
        Achievement("opening1", "Opening scholar", "Practise an opening with 100% accuracy.", IconKind.ROUTE, 1, "Trainers") { it.countWhere("open.") { v -> v == 100 } },
        Achievement("opening5", "Repertoire builder", "Play five different openings perfectly.", IconKind.ROUTE, 5, "Trainers") { it.countWhere("open.") { v -> v == 100 } },
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }
}

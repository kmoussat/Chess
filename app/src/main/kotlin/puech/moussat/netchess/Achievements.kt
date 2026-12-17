package puech.moussat.netchess

import androidx.annotation.StringRes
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

class Achievement(
    val id: String,
    @StringRes private val titleRes: Int,
    @StringRes private val descriptionRes: Int,
    val icon: IconKind,
    val target: Int,
    @StringRes private val groupRes: Int,
    val value: (StatsView) -> Int,
) {
    val title: String get() = Str.t(titleRes)
    val description: String get() = Str.t(descriptionRes)
    val group: String get() = Str.t(groupRes)
}

object Achievements {
    val all: List<Achievement> = listOf(
        Achievement("first_lesson", R.string.ach_first_lesson_title, R.string.ach_first_lesson_desc, IconKind.BOOK, 1, R.string.ach_group_learning) { it.lessonsDone },
        Achievement("graduate", R.string.ach_graduate_title, R.string.ach_graduate_desc, IconKind.BOOK, Lessons.all.size, R.string.ach_group_learning) { it.lessonsDone },
        Achievement("film3", R.string.ach_film3_title, R.string.ach_film3_desc, IconKind.FILM, 3, R.string.ach_group_learning) { it.countWhere("watched.") { v -> v > 0 } },
        Achievement("film_all", R.string.ach_film_all_title, R.string.ach_film_all_desc, IconKind.FILM, GreatGames.all.size, R.string.ach_group_learning) { it.countWhere("watched.") { v -> v > 0 } },

        Achievement("first_win", R.string.ach_first_win_title, R.string.ach_first_win_desc, IconKind.TROPHY, 1, R.string.ach_group_games) { it.get("games.won") },
        Achievement("win10", R.string.ach_win10_title, R.string.ach_win10_desc, IconKind.TROPHY, 10, R.string.ach_group_games) { it.get("games.won") },
        Achievement("beat_beginner", R.string.ach_beat_beginner_title, R.string.ach_beat_beginner_desc, IconKind.STAR, 1, R.string.ach_group_games) { it.get("won.BEGINNER") },
        Achievement("beat_casual", R.string.ach_beat_casual_title, R.string.ach_beat_casual_desc, IconKind.STAR, 1, R.string.ach_group_games) { it.get("won.CASUAL") },
        Achievement("beat_club", R.string.ach_beat_club_title, R.string.ach_beat_club_desc, IconKind.STAR, 1, R.string.ach_group_games) { it.get("won.CLUB") },
        Achievement("beat_strong", R.string.ach_beat_strong_title, R.string.ach_beat_strong_desc, IconKind.STAR, 1, R.string.ach_group_games) { it.get("won.STRONG") },
        Achievement("beat_master", R.string.ach_beat_master_title, R.string.ach_beat_master_desc, IconKind.STAR, 1, R.string.ach_group_games) { it.get("won.MASTER") },
        Achievement("mate10", R.string.ach_mate10_title, R.string.ach_mate10_desc, IconKind.CHECK, 10, R.string.ach_group_games) { it.get("mates") },
        Achievement("promote", R.string.ach_promote_title, R.string.ach_promote_desc, IconKind.SPARK, 1, R.string.ach_group_games) { it.get("promotions") },
        Achievement("draw", R.string.ach_draw_title, R.string.ach_draw_desc, IconKind.EQUALS, 1, R.string.ach_group_games) { it.get("games.draw") },
        Achievement("veteran", R.string.ach_veteran_title, R.string.ach_veteran_desc, IconKind.CLOCK, 25, R.string.ach_group_games) { it.get("games.played") },

        Achievement("puzzle1", R.string.ach_puzzle1_title, R.string.ach_puzzle1_desc, IconKind.PUZZLE, 1, R.string.ach_group_puzzles) { it.get("puzzles.solved") },
        Achievement("puzzle10", R.string.ach_puzzle10_title, R.string.ach_puzzle10_desc, IconKind.PUZZLE, 10, R.string.ach_group_puzzles) { it.get("puzzles.solved") },
        Achievement("puzzle50", R.string.ach_puzzle50_title, R.string.ach_puzzle50_desc, IconKind.PUZZLE, 50, R.string.ach_group_puzzles) { it.get("puzzles.solved") },
        Achievement("mate2", R.string.ach_mate2_title, R.string.ach_mate2_desc, IconKind.PUZZLE, 1, R.string.ach_group_puzzles) { it.get("puzzles.m2") },
        Achievement("fork5", R.string.ach_fork5_title, R.string.ach_fork5_desc, IconKind.PUZZLE, 5, R.string.ach_group_puzzles) { it.get("puzzles.theme.fork") },
        Achievement("pin5", R.string.ach_pin5_title, R.string.ach_pin5_desc, IconKind.PUZZLE, 5, R.string.ach_group_puzzles) { it.get("puzzles.theme.pin") },
        Achievement("backrank3", R.string.ach_backrank3_title, R.string.ach_backrank3_desc, IconKind.CHECK, 3, R.string.ach_group_puzzles) { it.get("puzzles.theme.backRankMate") },
        Achievement("hard1", R.string.ach_hard1_title, R.string.ach_hard1_desc, IconKind.STAR, 1, R.string.ach_group_puzzles) { it.get("puzzles.hard") },
        Achievement("tactician", R.string.ach_tactician_title, R.string.ach_tactician_desc, IconKind.SPARK, 8, R.string.ach_group_puzzles) { it.countKeys("puzzles.theme.") },
        Achievement("streak3", R.string.ach_streak3_title, R.string.ach_streak3_desc, IconKind.FLAME, 3, R.string.ach_group_puzzles) { it.bestStreak },
        Achievement("streak7", R.string.ach_streak7_title, R.string.ach_streak7_desc, IconKind.FLAME, 7, R.string.ach_group_puzzles) { it.bestStreak },
        Achievement("streak30", R.string.ach_streak30_title, R.string.ach_streak30_desc, IconKind.FLAME, 30, R.string.ach_group_puzzles) { it.bestStreak },

        Achievement("endgame1", R.string.ach_endgame1_title, R.string.ach_endgame1_desc, IconKind.FLAG, 1, R.string.ach_group_trainers) { it.sumEndingWith("end.", ".solved") },
        Achievement("endgame25", R.string.ach_endgame25_title, R.string.ach_endgame25_desc, IconKind.FLAG, 25, R.string.ach_group_trainers) { it.sumEndingWith("end.", ".solved") },
        Achievement("opening1", R.string.ach_opening1_title, R.string.ach_opening1_desc, IconKind.ROUTE, 1, R.string.ach_group_trainers) { it.countWhere("open.") { v -> v == 100 } },
        Achievement("opening5", R.string.ach_opening5_title, R.string.ach_opening5_desc, IconKind.ROUTE, 5, R.string.ach_group_trainers) { it.countWhere("open.") { v -> v == 100 } },
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }
}

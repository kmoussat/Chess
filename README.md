# Chess

A complete chess game for Android: play a friend on one phone, or play the computer.
Originally a 2017 class project (preserved in the history up to tag `legacy-2017`); version 2 is a ground-up rewrite.

## Features

- Languages: English, French, German, Spanish, Italian and Brazilian Portuguese (follows the system language; per-app language on Android 13+).
- Animated main menu: continue, new game, daily puzzle, history, and a list of paused games grouped by
  difficulty (sort by difficulty, recent or most moves); every unfinished game is kept so it can be resumed
- Learn mode: 13 interactive lessons (board, each piece, check and mate, castling and en passant, piece values,
  opening principles, basic mates, first tactics) with exercises that check your move and give hints
- Great games: a cinematic player that replays 10 famous games (Opera Game, Immortal, Evergreen, Game of the
  Century, Kasparov's Immortal, Fischer vs Spassky game 6, Deep Blue vs Kasparov game 6 and classic traps) with
  commentary, autoplay, speed control and "play on from here"
- Endgame trainer: random mating drills (queen, rook, two rooks, two bishops) and verified pawn endings, played
  against the computer with hints, undo and best-result tracking
- Opening trainer: 15 popular lines (7 for White, 8 for Black). Study each with comments, then practise it from
  memory; the computer plays the other side, mistakes are explained and accuracy is saved
- Piece guide with animated move demos; long-press a piece in a game for its rules
- Rules per the FIDE Laws of Chess: legal moves, castling, en passant, promotion, check, checkmate, stalemate;
  threefold repetition and the fifty-move rule are claims, fivefold repetition and the 75-move rule are
  automatic; flag fall is a draw when the opponent cannot mate; draw offers
- Computer opponent (Beginner, Casual, Club, Strong, Master): alpha-beta search with a transposition table
- Hint button, optional evaluation bar, and a post-game review that flags blunders, mistakes and inaccuracies
- Themed tactics puzzles (916 real puzzles across 18 themes: mate in 1/2/3, forks, pins, skewers, back-rank and smothered mates, deflection and more) in Easy, Medium and Hard, plus a daily puzzle with a day streak and a last-14-days strip
- 26 achievements with progress bars and an unlock banner (learning, games, puzzles, streaks, trainers); progress
  made before they existed is counted quietly
- Drag and drop or tap to move, spring-animated pieces with capture effects, sound effects and haptics
- 12 themes (Classical, Old times, Minimalist, High tech, Christmas, Halloween, St Patrick's Day, Summer, Forest,
  Candy, Midnight, Ocean) with wood, marble, paper and circuit textures, a framed board, themed background
  animation, optional 3D tilt, a launcher icon that can follow the theme, and a custom colour editor
- Chess clocks with increments, undo, flip, resign, replay of any move, opening names
- PGN and FEN export and import, game history and win/draw/loss stats
- Home-screen widget: today's puzzle in your current theme, the streak, and a tap to start it; resizable, with an
  "Add widget" button in Look & settings
- Tablet layouts: two-pane menu on wide screens, larger board, vertical move list, multi-column lists
- Accessibility: three text sizes on top of the system font size; colour-vision modes (red-green, blue-yellow) with
  safe highlight colours, neutral high-contrast pieces, guaranteed square contrast and shape cues (a ring on a king in
  check, outlined move dots); high-contrast highlights; screen-reader board description
- Light/dark mode, portrait and landscape, screen-reader description of the board
- Fully custom-drawn vector icons (no emoji), Nunito typeface (SIL Open Font License)

## Layout
| Path | What |
|------|------|
| `engine/` | Pure Kotlin chess library (no Android): `Position`, `Game`, `Searcher`. Unit tested, including perft against the published reference node counts |
| `app/` | Jetpack Compose Android app |
| `scripts/release.sh` | Test, build, sign and package a release APK |
| `docs/legacy/` | Original 2017 project report |

## Build
Requires JDK 17+ and the Android SDK (`local.properties` with `sdk.dir=...`).

```
./gradlew :engine:test          # rules engine tests (perft etc.)
./gradlew :app:installDebug     # debug build (application id ...chess.debug)
scripts/release.sh              # signed release APK -> releases/Chess-v<version>.apk
scripts/release.sh --publish    # ... and create the GitHub release (needs `gh auth login`)
```


## Versioning
Semantic versions, tagged `vX.Y.Z`; each GitHub release carries the signed APK and its SHA-256.
Bump `versionName` and `versionCode` in `app/build.gradle.kts` before running the release script.

Font: Nunito, Copyright 2014 The Nunito Project Authors, SIL Open Font License 1.1 (https://openfontlicense.org).

## Credits

- Puzzles come from the open Lichess puzzle database (https://database.lichess.org/#puzzles), released under CC0. `tools/make_puzzles.py` rebuilds the curated set in `app/src/main/assets/puzzles.tsv`.
- Nunito typeface by Vernon Adams and contributors, SIL Open Font License.

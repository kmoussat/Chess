# Chess

A complete chess game for Android: play a friend on one phone, or play the computer.
Originally a 2017 class project (preserved in the history up to tag `legacy-2017`); version 2 is a ground-up rewrite.

## Features
- Full rules: legal-move checking, castling, en passant, promotion, check, checkmate, stalemate, draws by
  insufficient material, threefold repetition and the fifty-move rule; draw offers
- Computer opponent (Beginner, Casual, Club, Strong, Master): alpha-beta search with a transposition table
- Hint button, optional evaluation bar, and a post-game review that flags blunders, mistakes and inaccuracies
- Mate-in-1 and mate-in-2 puzzles plus a daily puzzle
- Drag and drop or tap to move, animated pieces, sound effects and haptics
- 12 themes (Classical, Old times, Minimalist, High tech, Christmas, Halloween, St Patrick's Day, Summer, Forest,
  Candy, Midnight, Ocean) and a fully custom colour editor for squares and both piece colours
- Chess clocks with increments, undo, flip, resign, replay of any move, opening names
- PGN and FEN export and import, game history and win/draw/loss stats
- Light/dark mode, portrait and landscape, screen-reader description of the board
- The game, settings and clocks survive rotation, app restarts and process death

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
./gradlew :app:installDebug     # debug build (application id ...netchess.debug)
scripts/release.sh              # signed release APK -> releases/Chess-v<version>.apk
scripts/release.sh --publish    # ... and create the GitHub release (needs `gh auth login`)
```


## Versioning
Semantic versions, tagged `vX.Y.Z`; each GitHub release carries the signed APK and its SHA-256.
Bump `versionName` and `versionCode` in `app/build.gradle.kts` before running the release script.

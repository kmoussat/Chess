# Dev log

## 2026-12-16 – v2.0.0 rewrite
- Reviewed the 2017 code: no legal-move filtering, fake checkmate detection, broken draw check,
  global first-round flag for pawns, 2,947-line copy-pasted `Pos.java`, game state stored in Views,
  static Activity references, AGP 3.0.1 / Gradle 4.1 build that no longer builds.
- Rewrote as `engine` (pure Kotlin, perft-verified: start position depth 4, Kiwipete depth 3 and four
  more reference positions all match) + `app` (Compose). Gradle 9.6 / AGP 9.4.1, minSdk 26, targetSdk 36.
- Verified on the Pixel_4 API 34 emulator (light, dark, landscape, restart persistence, signed release APK).
- Ideas backlog: drag and drop, move animation, sound/haptics, board themes, PGN export, hints, puzzles,
  opening names, game review, online play.

## 2026-12-16 – v2.1.0
- Engine: Zobrist hashing and a transposition table (deeper search), Master level, opening-name table,
  PGN/FEN parser and exporter, brute-force mate solver, puzzle generator (`./gradlew :engine:generatePuzzles`
  wrote 40 mate-in-1 and 70 mate-in-2 puzzles with unique solutions from engine self-play).
- App: themes and custom colours, drag and drop, move animation, synthesized sound effects (res/raw), haptics,
  hint arrow, evaluation bar, game review, replay, draw offers, puzzles, history and stats, PGN share/import.
- Game review compares equal total depth (depth 3 before the move vs depth 2 after) to avoid horizon-parity noise.
- Tested on the Pixel 9 Pro and the API 34 emulator.

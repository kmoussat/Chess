# Dev log

## 2026-12-16 – v2.0.0 rewrite
- Reviewed the 2017 code: no legal-move filtering, fake checkmate detection, broken draw check,
  global first-round flag for pawns, 2,947-line copy-pasted `Pos.java`, game state stored in Views,
  static Activity references, AGP 3.0.1 / Gradle 4.1 build that no longer builds.
- Rewrote as `engine` (pure Kotlin, perft-verified: start position depth 4, Kiwipete depth 3 and four
  more reference positions all match) + `app` (Compose). Gradle 9.6 / AGP 9.4.1, minSdk 26, targetSdk 36.
- Verified on the Pixel_4 API 34 emulator (light, dark, landscape, restart persistence, signed release APK).
- Release keystore created at `~/Documents/Development/Chess-signing/chess-release.jks`; password in macOS Keychain.
- Ideas backlog: drag and drop, move animation, sound/haptics, board themes, PGN export, hints, puzzles,
  opening names, game review, online play.

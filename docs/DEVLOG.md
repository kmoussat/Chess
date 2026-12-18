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

## 2026-12-16 – rules audit (v2.1.1)
- Checked against the FIDE Laws of Chess (2023 edition, still the latest on handbook.fide.com): articles 3.7 (pawn,
  en passant, promotion), 3.8 (castling), 5.2.2 (dead position), 5.2.3 (agreement), 6.9 (flag fall), 9.2/9.3
  (claims), 9.6 (fivefold, 75 moves, checkmate takes precedence).
- Changed: threefold repetition and the fifty-move rule are now claims (Draw button turns into Claim); fivefold
  repetition and the 75-move rule are automatic; a flag fall is a draw when the opponent cannot possibly
  checkmate; the computer avoids repeating positions and claims draws when it is not clearly better.
- Cross-check: 16,301 positions from 150 random games compared with python-chess legal moves, 0 mismatches
  (FuzzTest dumps the positions; the comparison script is not part of the repo). Fuzz test also checks undo,
  PGN and move-list round trips.

## 2026-12-16 – v2.2.0
- Rules audit fixes (claims, flag-fall draw, repetition-aware search) and the independent code review's nine bug
  fixes (stale jobs after undo/new game, wrong draw-offer text, repeated daily puzzle, duplicate import records,
  over-disambiguated SAN, animation replay).
- Visuals: piece bevel and drop shadow, framed board with textures and sheen, glowing highlights, pulsing check,
  spring move animation and capture effect, themed background animation, optional 3D tilt, Nunito typeface,
  confetti result card, per-theme launcher icons (activity aliases), custom vector icon set.
- Main menu with animated intro, Continue card, paused-game library (library.tsv) grouped by difficulty.
- Lesson: sharing one VectorPainter between different draw sizes in the same frame ghosts; use separate painters
  or non-painter thumbnails.
- Global rule recorded: no emoji icons in development projects.

## 2026-12-16 – v2.3.0 (learning and cinema)
- engine: GreatGames (10 games, move text and commentary), Lessons (13 lessons, 40+ steps), PieceGuide. All validated
  by tests: every game plays legally and mate claims end in checkmate, every lesson exercise is a legal move and
  mate exercises really mate, every guide demo has real moves.
- app: Great games player (autoplay, speed, scrubber, play on from here), Learn mode (interactive exercises with
  hints and progress), Piece guide (looping move demo), long-press piece info in games, menu rework.
- Content note: game scores and the commentary were written from memory and checked for legality only, not against
  a published database. Treat annotations as teaching aids.

## 2026-12-16 – v2.4.0 (trainers)
- Endgame trainer: engine generates random legal mating positions (no mate in one, bishops on opposite colours,
  no free pieces for the defender); pawn endings were found by search (`./gradlew :engine:generatePawnEndings`)
  as positions with exactly one winning first move at depth 11. Goal for pawn drills is a safe promotion.
- Opening trainer: 15 lines in OpeningLines.kt; comment keys such as "3.Bc4" are checked against the real move by
  a test, so notes cannot drift. Practice accepts only the book move, gives a hint arrow after two tries and plays
  it after three.
- Searcher.rootScores added for verifying drills.

## 2026-12-16 – v2.5.0 (streak and achievements)
- Daily puzzle streak: only the real daily puzzle counts (not "next puzzle"); the streak is computed from the set of
  solved local dates, so a missed day shows as 0 without any reset job. Daily puzzle now follows the local date.
- Achievements.kt: 26 achievements computed from counters in the trainer stats map; unlock days are stored as
  ach.<id>; the first run after the update backfills counters from history and solved puzzles and unlocks silently.
- Correction: there are 10 great games, not 11 as stated in the v2.3.0 notes and earlier README.

## 2026-12-16 – v2.6.0 (tablet layout)
- Menu: two panes at 840 dp wide or more (actions left, paused games right).
- Lists (lessons, great games, trainers, achievements) are adaptive grids: one column on phones, several on tablets.
- Game screen: board up to 720 dp, a vertical move list uses the spare height on tablets in portrait, action bar
  keeps its labels unless the screen is really short; settings dialog content is capped at 640 dp.
- Tested by resizing the emulator (`wm size 1600x2560`, `wm density 320`, then back with `wm size reset`).

## 2026-12-16 – v2.7.0 (home-screen widget)
- DailyWidgetProvider (AppWidgetProvider) draws the whole card into one bitmap with the Android canvas (board from
  the same vector pieces and the user's theme, text, flame or tick), so the look matches the app and needs no
  RemoteViews styling. Resizable from 2x2; landscape-style layout when wide.
- Refreshes on solve, theme change, date/time/timezone change and every 30 minutes. Tap opens the daily puzzle
  (or the menu when it is already solved) through a MainActivity extra; MainActivity is now singleTop.
- Daily.kt now holds today's date, the streak calculation and the puzzle-of-the-day choice for app and widget.
- Debug builds can render the widget to PNG files (`am start ... --es open widgetpng`, then `run-as ... cat files/widget-*.png`).
- The emulator's launcher has no widget picker, so placement was not tested there; rendering, provider
  registration and the pin button path were. First real placement test needs the phone.
- Variable font weights in bitmap text use Paint.setFontVariationSettings (the default instance of Nunito is ExtraLight).

## 2026-12-16 – v2.8.0 (colour-blind and large-text options)
- Text size: 1.0 / 1.3 / 1.6 times the system font size. Applied in MainActivity.attachBaseContext (a configuration
  context with the scaled fontScale) so dialogs scale too; a LocalDensity override did not reach dialog windows.
  Changing it recreates the activity; the settings dialog state is rememberSaveable so it stays open.
- Layout for big text: menu buttons stack one per row (>1.3), the game action bar becomes two rows of four (>1.2),
  the portrait game screen scrolls (>1.15), move list rows grow.
- Colour vision (A11y.kt): palettes follow Okabe-Ito; theme pieces are replaced by neutral black/white with outlines,
  light/dark squares are forced to differ in luminance, highlights change per mode, king-in-check gets a ring and
  legal-move dots get a white outline so colour is never the only cue.
- Also fixed: board coordinate letters no longer grow with the font scale (drawn with toSp).

## 2026-12-16 - v2.9.0 (themed puzzles)
- Replaced the self-play mate puzzles with 916 curated puzzles from the Lichess puzzle database (CC0):
  `tools/make_puzzles.py` filters by rating deviation, popularity and plays, samples per theme and level,
  and flags 160 puzzles as daily-friendly. Output: `app/src/main/assets/puzzles.tsv` (id;fen;moves;rating;themes;daily).
- Engine: `Puzzle` now follows the Lichess format (first move is the opponent's set-up move, the rest alternates
  solver/opponent), `PuzzleThemes` (18, each with a one-line explanation) and `PuzzleLevel`. `PuzzleDataTest` checks
  every line parses, ids are unique, every move is legal in sequence, every theme has puzzles at every level.
- App: New game > Puzzles > By theme with theme and level chips; the set-up move is already on the board (shown as
  the last move); any checkmating move is accepted besides the book move; the result card names the themes.
  Hint draws the book move. Undo cannot remove the set-up move. Old saves with the previous puzzle ids resume as
  free games; old `MATE1`/`MATE2` settings open as the daily puzzle.
- Five new achievements (fork, pin, back-rank, hard puzzle, eight themes). Widget text now shows side and rating.
- Emulator: wrong move rejected, full fork puzzle solved with the opponent replies, result card with themes.

## 2026-12-16 - Play preparation and website
- `scripts/play-bundle.sh` builds the signed AAB (`releases/Chess-v<version>.aab`, 3.9 MB for 2.9.0) and copies the R8 mapping; same signing inputs as release.sh. AAB and mapping are git-ignored.
- `docs/play/LISTING.md` has the store text (name 27/30, short 74/80, full 1825/4000), data-safety and content-rating drafts, build notes and the release checklist. `docs/play/graphics/` has the 512 icon, 1024x500 feature graphic and 8 phone screenshots (1080x2160: Play allows a long side of at most twice the short side, so the 2280 px screens were cropped by the status bar).
- The manifest declares no permissions (no INTERNET), which is what the data-safety answers and the privacy policy rely on. Re-check this before every release.
- Website (separate repo kxkomega-alt.github.io): direct APK download hosted on the site, with `latest.json` and SHA-256. The site does not link to the source repository on purpose, to keep the developer identities separate.
- Not done: tablet screenshots for Play, Play Console actions (the account is not ready; closed test with 12 testers for 14 days comes first).



## 2026-12-17 Tablet screenshots for Play
- Emulator resized with `wm size 2560x1600` and `wm density 280`; release v2.9.0 APK installed; seven screens captured and cropped to 2560x1490 into docs/play/graphics/tablet-*.png.
- Console state (read only): identity verified; contact phone number verification still pending, which blocks Create app. Needs the owner (SMS code).
- Undo: delete the tablet-*.png files; reset the emulator with `wm size reset` and `wm density reset` (done).

## 2026-12-17 v2.9.1: new application id
- applicationId changed from the 2017 project id to io.github.kxkomega_alt.chess (code namespace unchanged); version 2.9.1 / code 291. Chosen because the id is permanent on Play and the site is kxkomega-alt.github.io.
- Built the signed APK and AAB (scripts/release.sh, scripts/play-bundle.sh); aapt2 confirms the package id.
- Undo: revert the build.gradle.kts change before the first Play upload (after the first upload the id cannot change).

## 2026-12-17 Play Console: app created
- Created the app in Play Console (developer account KXK Omega): name "Chess: Play, Learn, Puzzles", package io.github.kxkomega_alt.chess, default language en-US, App, Free; declarations ticked (developer policies, Play App Signing terms, US export laws). Console app id 4976014232877430793.
- The "installer check" protection toggle was left at its default (on): the Play-distributed build prompts users who got it elsewhere to use Google Play. The GitHub APK is not affected.
- Nothing uploaded or submitted yet. Next: setup tasks, store listing, closed-test release (12 testers x 14 days before production).
- v2.9.1 APK published on GitHub and on the website (checksum verified).

## 2026-12-17 Play Console setup
- App content declarations completed, store settings and default listing filled (draft). Tablet screenshots re-captured at 2560x1440 (wm size 2560x1550, cropped 60 top/50 bottom) after Console flagged 2560x1490.
- Pending: AI asset declaration, closed-test release (upload Chess-v2.9.1.aab), 12 testers x 14 days, in-app privacy policy link (next version), language locales (next version, Ken).

## 2026-12-17 v2.9.2: in-app privacy policy link
- Settings > About: Privacy policy button (ACTION_VIEW to the policy URL, no INTERNET permission needed) plus a one-line privacy summary. Verified on the emulator: opens Chrome.
- Reason: Play Console requires the policy to be linked inside the app. Version 2.9.2 / code 292, signed APK and AAB built.
- Finding for the locales work: the app has no string resources; all UI text and content (lessons, great games, openings, themes, achievements) is hard-coded in Kotlin. Localizing means extracting them first.

## 2026-12-17 Closed test prepared
- Alpha track draft release 292 (2.9.2) uploaded, notes added, 178 countries selected. Not yet sent for review: waiting for the tester list.
- AI asset label applied to icon and feature graphic (Ken's decision).

## 2026-12-17 Localization, phase 1: string extraction (English unchanged)
- All user-visible text moved to resources: app UI via Str.t / Str.plural (app/.../Str.kt), engine content via Tr.t (engine/.../Tr.kt, key = Android resource name, tables rebuilt with Tr.localized). 836 strings + 17 plurals in app/src/main/res/values/strings_*.xml; engine defaults checked against the resources by tools/i18n_check.py (454 Tr.t calls, 438 keys).
- Added res/raw/keep.xml (resource shrinker must keep strings looked up by name), locales_config.xml (fr, de, es, it, pt-BR), Str.init in the view model.
- English verified on the emulator (menu, Learn, lesson, Great games, Piece guide, trainers, Trophies, New game). Next: translations (fr, de, es, it, pt-BR).
- Decisions: opening names, player names and SAN notation stay as they are; PGN export fields stay English.

## 2026-12-17 Localization, phase 2: translations and v2.10.0
- Translated all 836 strings and 17 plurals into fr, de, es, it, pt-BR (values-<lang>/), checked with tools/i18n_check.py (keys, placeholders, plurals, apostrophes). Translations are machine-assisted (Claude); a native-speaker pass is advisable before the listing goes wide.
- Fixes after review: German lesson used "Sd6+" (now Nd6+); the paused-game delete message no longer lowercases the level label (English text changed to "This game (Club) with 12 moves ...").
- Verified per language on the emulator (menu, Learn, lesson, Great games, Piece guide, trainers, Trophies, New game, Settings, game and puzzle screens): no clipped text found. Release build (R8 + resource shrinking) verified in German: lessons, great-game commentary and opening notes translate (keep.xml works).
- Play listing translations (title, short and full description) in docs/play/listing/*.md.
- Version 2.10.0 / code 300: signed APK and AAB built.
- Not localized (by decision): opening names, SAN piece letters in move lists, PGN export fields.

## 2026-12-17 Closed test submitted
- Google Group kxk-chess-testers@googlegroups.com created (searchable on the web, anyone can join, conversations/members visible to members only) and attached to the Alpha track; feedback channel = developer email.
- Alpha draft release replaced by 300 (2.10.0), release notes in six languages; 177 more countries added (178 total); store listing translations (fr-FR, de-DE, it-IT, pt-BR, es-ES) added; AI-asset label kept (icon, feature graphic).
- Publishing overview: 21 changes sent for review (reviews typically up to 7 days). Quick checks passed.
- Debug symbols not uploaded on purpose (native code only in AndroidX libraries); R8 mapping is embedded in the bundle.
- Next: when approved, copy the opt-in link; post in r/AndroidClosedTesting (docs/play/REDDIT_POST.md); recruit 12+ testers; keep them 14 days; then apply for production.

## 2026-12-18 Closed test approved
- Play Console: Alpha track active, release 300 (2.10.0) live in 178 countries; dashboard shows 0 of 12 testers opted in.
- Opt-in web link and Google Group link recorded in docs/play/TESTERS.md; Reddit post typed into the r/AndroidClosedTesting submit form, not posted (posted by the developer).
- Chrome restarted twice during the session; reopening with the Profile 11 flag restores the KXK window.

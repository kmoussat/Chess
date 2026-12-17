# Google Play listing (prepared, not submitted)

Nothing here has been entered in Play Console. Copy it in when the account is ready.

## Store listing

**App name** (27/30): Chess: Play, Learn, Puzzles

**Short description** (74/80): Play the computer, learn the rules and solve 900+ tactics puzzles. No ads.

**Full description** (1825/4000):

Chess for everyone: play, learn and train in one free app with no ads and no account.

PLAY
- Play the computer at five levels, from Beginner to Master, or play a friend on the same phone
- Clocks with increments, undo, hints, an evaluation bar and draw offers
- Full rules: castling, en passant, promotion, check, checkmate, stalemate and the official draw rules
- Review a finished game to see blunders, mistakes and inaccuracies, with a score graph
- Save games in the middle and continue later from the main menu, sorted by difficulty

LEARN
- 13 interactive lessons: how every piece moves, special rules, piece values, opening principles, basic mates and first tactics
- A piece guide with animated demos
- Watch 10 famous games move by move with commentary, from the Opera Game to Deep Blue against Kasparov
- Endgame trainer: practise the basic mates and key pawn endings against the computer
- Opening trainer: study and practise 15 popular opening lines

SOLVE PUZZLES
- 900+ real tactics puzzles in 18 themes: mate in 1, 2 and 3, forks, pins, skewers, back-rank mates, deflection and more
- Easy, Medium and Hard levels
- A new daily puzzle with a streak, and a home-screen widget that shows it

MAKE IT YOURS
- 12 board themes, including Classical, Old times, Minimalist, High tech, Christmas, Halloween, St Patrick's Day, Summer, Forest, Candy, Midnight and Ocean, or choose your own piece and square colours
- Drag and drop or tap to move, smooth animations, sounds and haptics (all optional)
- Light and dark mode, phone and tablet layouts
- Accessibility: colour-blind modes, large text sizes and a screen-reader description of the board

PRIVATE BY DESIGN
The app has no internet access at all. It collects no data, shows no ads and needs no sign-in.

Puzzles come from the open Lichess puzzle database (CC0).

**Category:** Games > Board
**Tags (suggested):** Board, Puzzle, Educational, Strategy
**Contact email:** use the developer account's public contact address
**Privacy policy URL:** https://kxkomega-alt.github.io/privacy/chess/ (published with the site)
**Website:** https://kxkomega-alt.github.io/apps/chess/

## Graphics (this folder: `graphics/`)

| Asset | File | Size |
|---|---|---|
| App icon | icon-512.png | 512 x 512 |
| Feature graphic | feature-1024x500.png | 1024 x 500 |
| Phone screenshots (8) | phone-01 ... phone-08 | 1080 x 2160 (status bar cropped so the ratio is within Play's 2:1 limit) |

Tablet screenshots (7 and 10 inch) are optional and have not been made yet. Capture them with the emulator
(`wm size 1600x2560`, `wm density 320`) if Play asks for them.

## App content answers (draft, verify in Console)

- **Ads:** none.
- **App access:** everything is open, no login.
- **Data safety:** no data collected, no data shared. The app declares no permissions, in particular no INTERNET
  permission. Games, settings and statistics stay on the phone. Sharing a game (PGN) happens only when the user
  taps Share and picks a target.
- **Content rating (IARC questionnaire):** no violence beyond abstract chess captures, no user-generated content,
  no purchases, no location, no chat. Expect an "Everyone" rating.
- **Target audience:** pick 13 and over unless Families Policy compliance is wanted; choosing an audience under 13
  triggers extra Families requirements. Decide before submitting.
- **Government / financial / health / news app:** no.
- **Account type:** the developer account is a personal, non-trader account. Revisit before any monetisation.

## Build to upload

- `scripts/play-bundle.sh` writes `releases/Chess-v<version>.aab` (signed with the upload key) and
  `releases/mapping-v<version>.txt` (R8 mapping, upload it with the bundle if Console does not pick it up).
- The AAB is not committed to git; `releases/` keeps the artifacts locally.
- Current candidate: version 2.9.0, versionCode 290, target SDK 36, min SDK 26.
- `versionCode` must increase with every upload.

## Release checklist

1. Personal developer accounts must run a closed test with at least 12 testers for 14 days before applying for production access.
2. Create the app in Play Console (default language, app or game, free), fill in the store listing from this file.
3. Complete App content (privacy policy, ads, app access, content rating, target audience, data safety).
4. Enable Play App Signing when prompted. The keystore used by `play-bundle.sh` then acts as the upload key and Google re-signs the app for users.
5. Create a closed testing release, upload the AAB, add testers (email list or Google Group), send the opt-in link.
6. After 14 days with 12 testers, apply for production access, then create the production release.
7. Note: a copy installed from the GitHub APK (signed with the upload key) cannot be updated by the Play version, and the other way round, because Play signs with a different key. Testers should uninstall the APK before installing from Play.


## Tablet screenshots (2026-12-17)
Seven landscape tablet screenshots (2560x1440, exactly 16:9; Console rejects 2560x1490) are in `docs/play/graphics/tablet-01..07-*.png`:
menu with paused games, game, puzzle, great-game player, Learn, Great games, Trophies. Captured on the emulator at 2560x1600 px / 280 dpi (about 10 inch),
with the status and navigation bars cropped. Use them for both the 7-inch and 10-inch tablet slots (Play accepts 2 to 8 per slot).

## Console status (2026-12-17)
- App created: package io.github.kxkomega_alt.chess, Console app id 4976014232877430793, Game > Board, free, en-US.
- App content: all 10 declarations done (privacy policy URL, no ads, no sign-in, IARC Everyone/PEGI 3, target age 13+, data safety: no data collected/shared, no advertising ID, not government, no financial, no health).
- Store settings: category and contact email/website saved. Default store listing: name, short and full description, icon, feature graphic, 8 phone screenshots, 7+7 tablet screenshots uploaded; saved as DRAFT. Open: AI asset declaration (Review step) and Publish step.
- Phone screenshots are 1080x2160 (2:1) and Console accepted them; tablet screenshots had to be exactly 16:9.
- The Privacy policy must also be linked inside the app (Console says so); not done yet: add to the next version.

## Closed test status (2026-12-17, later)
- AI asset declaration: icon and feature graphic labelled as AI-assisted (screenshots not labelled); listing saved.
- Closed testing - Alpha track: draft release 292 (2.9.2) uploaded from releases/Chess-v2.9.2.aab, release notes en-US, 178 countries/regions selected.
- Pending: tester email list (12+ opted in for 14 days), then Preview and confirm, Send to Google for review. Warning about missing native debug symbols is expected (only AndroidX native code).

## Submitted for review (2026-12-17)
Alpha release 300 (2.10.0), store listing in en-US + fr-FR, de-DE, es-ES, it-IT, pt-BR, 178 countries, testers via Google Group kxk-chess-testers@googlegroups.com. 21 changes sent for review.

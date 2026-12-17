# Translation brief (internal)

App: "Chess", a free Android chess app for beginners and improving players: play the computer, interactive lessons, 900+ tactics puzzles,
famous games with commentary, opening and endgame trainers, 12 board themes, accessibility options. Friendly, clear, concise tone; address the
user informally where the language allows it consistently (fr: tu, de: du, es: tú, it: tu, pt-BR: você). Keep UI labels short: they sit in buttons and chips
on phone screens; German and Portuguese run long, so prefer short natural words.

## Source and output
- English source: `app/src/main/res/values/strings.xml` and `strings_*.xml` (7 fragments: vm, game, menu, screens, lessons, greatgames, content).
- Output: for your language folder `app/src/main/res/values-<lang>/`, write ONE FILE PER SOURCE FILE with the same file name and the same entries in the same order (same names, same plural items). Languages: fr -> values-fr, de -> values-de, es -> values-es, it -> values-it, pt-BR -> values-pt-rBR.
- Translate `strings.xml` too: `app_name` (launcher label: Echecs-style short name, e.g. fr "Echecs" with accent "Échecs", de "Schach", es "Ajedrez", it "Scacchi", pt-BR "Xadrez") and `widget_description`.
- Every name must exist exactly once; no extra or missing keys. Run `python3 -I tools/i18n_check.py --lang <code>` (code: fr, de, es, it, pt-rBR) at the end and fix every PROBLEM it prints (it checks keys, placeholders, plurals, apostrophes).

## Technical rules (XML / Android)
- Keep placeholders exactly (`%1$s`, `%2$d`, `%%`, `\n`): they may be reordered inside the sentence but none may be dropped, added or changed.
- Escape: apostrophe as `\'` (very common in fr/it!), `&amp;`, `&lt;`, `\"`. Use real typographic characters where the English does. Do not wrap whole strings in quotes.
- Plurals: translate every `<item quantity="...">` the English has (one, other) and keep `other`. Do NOT add `many`.
- `formatted="false"` attributes in the source must be kept.
- Do not translate resource names, only text.

## Content rules
- Chess terminology: use the standard, widely used terms of your language (examples in fr: échec et mat, pat, roque, prise en passant, promotion, fourchette, clouage, enfilade, mat du couloir; de: Schachmatt, Patt, Rochade, en passant, Umwandlung, Gabel, Fesselung, Spieß, Grundreihenmatt; es: jaque mate, tablas por ahogado, enroque, captura al paso, coronación, horquilla, clavada, ataque a distancia, mate del pasillo; it: scacco matto, stallo, arrocco, presa en passant, promozione, forchetta, inchiodatura, infilata, matto di corridoio; pt-BR: xeque-mate, empate por afogamento, roque, en passant, promoção, garfo, cravada, raio-x, mate do corredor). Piece names: use the normal local names.
- Keep unchanged: proper names of people and places (Morphy, Fischer, Kasparov, Deep Blue, ...), opening names (Italian Game, Ruy Lopez, Sicilian Najdorf, ...), chess notation (e4, Nf3, O-O, Qxf7#, "1.e4", "...Nf6"), square names (e4, f7), the app/brand names "Lichess", and numbers. File/format words: PGN, FEN stay as they are.
- Algebraic notation inside sentences stays English style (K, Q, R, B, N) even in languages with other piece letters, because the app's move list uses it.
- Some strings are fragments inserted into sentences by the code (for example lowercase draw-rule names such as "threefold repetition", or labels used inside "(%1$s)"). When unsure how a key is used, grep the key name (`R.string.<name>` or the `Tr.t("<name>"` call) in `app/src/main/kotlin` and `engine/src/main/kotlin` and read the surrounding code, then translate to fit.
- Historical commentary: translate the meaning faithfully and keep it natural; do not add facts.
- Do not translate or alter the code, and do not edit any file outside `values-<lang>/` (plus running the checker).

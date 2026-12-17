# Localization: how text is extracted (internal guide)

Goal: move every user-visible string out of Kotlin code into Android string resources, so the app can be translated
(fr, de, es, it, pt-BR). English must look and behave exactly as before.

## Two mechanisms

### 1. App module (`app/src/main/kotlin/puech/moussat/netchess/**`): `Str`
- Add the English text to YOUR fragment file `app/src/main/res/values/strings_<group>.xml` and use `Str.t(R.string.some_key)`.
- With arguments: `Str.t(R.string.moves_n, count)` where the XML uses positional placeholders `%1$s`, `%2$d`, `%3$.1f` (always positional, never bare `%s`).
- Counts that read "1 move / 3 moves": `<plurals name="x_moves"><item quantity="one">%d move</item><item quantity="other">%d moves</item></plurals>` and `Str.plural(R.plurals.x_moves, n)`.
- `Str.t` works everywhere (composables, view model, enums, widget). Do NOT change any function signature or public property type: keep e.g. `val label: String` but compute it (`val label: String get() = Str.t(R.string.mode_two_players)`).
- Text that is built once and stored (top-level `val`, `object` fields, `enum` constructor arguments, `listOf(...)` constants) would freeze the language. Turn those into computed getters (`get() = ...`) or functions, or store a `@StringRes Int` and resolve it at the point of display.
- Import: `import puech.moussat.netchess.Str` (same package files need no import) and `import puech.moussat.netchess.R` where needed.

### 2. Engine module (`engine/src/main/kotlin/chess/engine/*.kt`): `Tr`
- The engine has no Android dependency. Wrap each user-visible text as `Tr.t("some_key", "English text")` (add `%1$s` style args after the default if needed).
- The key is also the Android resource name: put the same key and the identical English text in `app/src/main/res/values/strings_<group>.xml`.
- Content tables built once (`val all = listOf(...)`) must be rebuilt after a language change: write `val all by Tr.localized { build() }` or make it a getter / function. Tests only see English.

## What to extract
Everything a user reads: titles, labels, buttons, dialog text, notices/toasts, descriptions, lesson text, commentary, hints, accessibility descriptions (`contentDescription`, board descriptions read by screen readers), widget text, share/export titles.

## What NOT to extract (and do not alter)
- Logic keys used in comparisons or persisted data (`reason == "puzzle solved"`, prefs keys, ids, enum names, `Intent` actions, URLs, file names, log tags).
- Chess data: FEN strings, UCI moves, SAN move lists, move keys like `"3.Bc4"`, PGN tags, square names.
- Player names and proper names of people (Morphy, Fischer, Kasparov, Anderssen, ...), and standard opening names (Italian Game, Ruy Lopez, Najdorf): keep as they are.
- Pure symbols/numbers, single punctuation, `"\n"`, empty strings, debug text.
- If a literal is both shown and compared, split it: keep the key for logic, extract the display text only.

## Keys and files
- Key names: lowercase letters, digits, underscore; start with your group prefix; descriptive (`dlg_new_game_title`, `lesson_pawn_2_text`). Unique across the whole app.
- One fragment per group: `app/src/main/res/values/strings_<group>.xml`. Create it; do not touch other groups' fragments or `strings.xml`.
- XML escaping: apostrophe as `\'`, ampersand `&amp;`, `<` as `&lt;`, double quote as `\"`, leading/trailing spaces avoided; keep real Unicode (…, –, ·).
- Keep placeholders identical in meaning between code and XML.

## Rules for helpers
- Edit ONLY the files assigned to you. Do not run gradle (several helpers work in parallel and Gradle locks the build directory); the lead compiles afterwards.
- Do not reformat or reorder code you are not changing. Preserve behavior in English exactly (same wording, same spacing, same punctuation).
- At the end report: files changed, number of strings extracted, keys with plurals/format args, anything you chose not to extract and why, and any literal you were unsure about.

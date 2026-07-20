# TODO — Implémentation AsciiDraw

Étapes d'implémentation du programme de base (niveaux 1 à 4).
Références : [`docs/DAT.md`](docs/DAT.md), [ADR](docs/adr/0000-index.md), `énoncé (markdown).md`.

Ordre guidé par les dépendances : `model` → cœur pur (`parser` / `interpreter` / `render`) → coquille I/O → `Main`.
Rappel : itérer par **petites compilations** (`-Werror`, WartRemover, scalafmt). Cf. contraintes DAT §2.

---

## 0. Préparation du squelette

- [x] Créer l'arborescence de packages cible sous `src/main/scala/fr/esgi/al/funprog/` (`model/`, `parser/`, `interpreter/`, `render/`, `io/`) — cf. DAT §10.
- [x] Déplacer / recréer `Main.scala` dans le nouveau package (garder la classe `fr.esgi.al.funprog.Main` imposée par `build.sbt`).
- [x] Créer l'arborescence miroir des tests sous `src/test/scala/fr/esgi/al/funprog/`.
- [x] Vérifier `sbt compile` + `sbt test` sur le squelette vide.

## 1. Modèle (`model/`) — types algébriques immuables

- [x] `Command.scala` — ADT `sealed trait Command` : `Canvas`, `Point`, `Line`, `Rect`, `Fill`, `Clear`, `SetChar`, `Render`, `Quit` (DAT §5.1, ADR-0003).
- [x] `Canvas.scala` — `case class Canvas(width, height, cells: Vector[Vector[Char]])`, convention `cells(y)(x)` (DAT §5.2, ADR-0004).
- [x] `AppState.scala` — `case class AppState(canvas: Option[Canvas], penChar: Char)`.
- [x] `DrawError.scala` — hiérarchie `sealed trait DrawError` avec `message` : `NoCanvas`, `UnknownCommand`, `InvalidArgCount`, `OutOfBounds`, `InvalidDimensions`, `ParseError` (DAT §5.3, ADR-0005).

## 2. Parser (`parser/CommandParser.scala`) — `String → Either[DrawError, Command]`

- [x] Découpage manuel `split` + pattern matching, **sans regex** (ADR-0006).
- [x] Une branche par commande ; conversion des arguments numériques ; contrôle du nombre d'arguments.
- [x] Entrée inconnue → `UnknownCommand` ; mauvais compte/format → `InvalidArgCount` / `ParseError`.
- [x] **Tests** `CommandParserSuite` : chaque commande bien formée → bon `Command` ; malformées → bon `DrawError` (DAT §9).

## 3. Interpréteur (`interpreter/Interpreter.scala`) — `(AppState, Command) → Either[DrawError, AppState]`

- [x] `Canvas w h` : crée la grille remplie de `.` ; `w`/`h` ≤ 0 → `InvalidDimensions`.
- [x] Dessin avant `canvas` → `NoCanvas`.
- [x] `Point` : pose `penChar` en `(x,y)` ; hors bornes → `OutOfBounds`.
- [x] `Line` : horizontale / verticale (cf. cas énoncé) — tracé par reconstruction (Wart `Seq.updated` banni).
- [x] `Rect x y w h` : contour seul (colonnes `x..x+w-1`, lignes `y..y+h-1`).
- [x] `Fill x y char` : flood fill récursif terminal 4-connexe sur la zone de même caractère.
- [x] `SetChar c` : met à jour `penChar`.
- [x] `Clear` : réinitialise la grille vide (dimensions conservées).
- [x] `Render` / `Quit` : n'altèrent pas la grille (gérés par la coquille).
- [x] **Tests** `InterpreterSuite` : effet de chaque commande ; erreurs sémantiques ; flood fill (DAT §9).

## 4. Renderer (`render/Renderer.scala`) — `Canvas → String`

- [ ] Projection `Vector[Vector[Char]]` → chaîne (lignes jointes par `\n`).
- [ ] **Tests** `RendererSuite` : grille vide, tracés simples, exemple avancé de l'énoncé (DAT §9).

## 5. Coquille I/O (`io/`) — effets aux frontières

- [ ] `InputSource.scala` : source stdin **ou** fichier via better-files (ADR-0008).
- [ ] `Repl.scala` : boucle de lecture **récursive terminale** (pas de `while`), pliage d'état ligne par ligne (ADR-0007, DAT §7).
- [ ] Enchaînement `parse → interpret → AppState'` ; `render` imprime ; erreur d'une ligne affichée sans casser la session (état conservé).
- [ ] Terminaison sur `quit`/`exit`/EOF.

## 6. Point d'entrée (`Main.scala`)

- [ ] Sélection de la source (args → fichier, sinon stdin interactif).
- [ ] Erreur fatale (fichier introuvable) : message + `sys.exit` à la frontière — jamais de `throw` (DAT §8).

## 7. Intégration & finition

- [ ] **Test bout-en-bout** `EndToEndSuite` : liste de commandes → sortie ASCII attendue ; non-régression exemple avancé énoncé (DAT §9).
- [ ] Vérifier les cas minimaux exigés (table DAT §9).
- [ ] Passe finale : `sbt compile` (0 warning) + `sbt test` (tout vert).
- [ ] Relire les interdits (DAT §2.1) : `return`, `while`, `null`, regex, `var`, mutable, `throw`, `if`/`match` non exhaustifs.

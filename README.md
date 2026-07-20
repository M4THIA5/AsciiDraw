# AsciiDraw

Interpréteur d'un petit langage de dessin ASCII, en **Scala 3**. Le programme lit
une suite de commandes textuelles (`canvas`, `point`, `line`, `rect`, `fill`,
`clear`, `setchar`, `render`, `quit`), construit un état de dessin **immuable**,
et affiche une grille ASCII dans le terminal.

Projet de validation du cours de programmation fonctionnelle (ESGI, 4e année).
Le cahier des charges complet est dans [`énoncé (markdown).md`](./énoncé%20(markdown).md).

```txt
canvas 20 8
line 1 1 10 1
rect 5 2 6 3
point 2 3
render
```

produit :

```txt
....................
.##########.........
.....######.........
..#..#....#.........
.....######.........
....................
....................
....................
```

## Pré-requis

- le compilateur **Scala 3** (version dans [`build.sbt`](./build.sbt) : `3.8.4`) ;
- **`sbt`**, le build tool Scala — [installation](https://www.scala-sbt.org/download.html).
  Installer `sbt` installe aussi le compilateur.

## Lancer le programme

Depuis l'invite `sbt` interactive (le JVM reste chaud, plus rapide) ou en
préfixant chaque commande par `sbt` depuis le shell.

**Mode interactif** — les commandes sont lues sur l'entrée standard :

```sh
sbt run
```

```txt
canvas 10 5
point 1 1
render
..........
.#........
..........
..........
..........
quit
```

**Mode script** — un fichier de commandes passé en argument :

```sh
sbt "run drawings/house.txt"
```

ou redirigé sur l'entrée standard :

```sh
sbt run < drawings/house.txt
```

Des scripts d'exemple prêts à l'emploi sont dans [`drawings/`](./drawings/)
(maison, smiley, escalier, boîtes imbriquées…) — voir
[`drawings/README.md`](./drawings/README.md) pour le catalogue et les rendus.

## Langage de commandes

Une commande par ligne, arguments séparés par des espaces. Les coordonnées sont
**0-based**, origine **en haut à gauche** : `x` = colonne (horizontal),
`y` = ligne (vertical).

| Commande | Effet |
|---|---|
| `canvas w h` | crée une grille `w`×`h` remplie de `.` (dimensions ≤ 0 → erreur) |
| `point x y` | pose le crayon en `(x, y)` |
| `line x1 y1 x2 y2` | trace une ligne **horizontale ou verticale** |
| `rect x y w h` | trace le **contour** d'un rectangle (colonnes `x..x+w-1`, lignes `y..y+h-1`) |
| `fill x y c` | remplissage 4-connexe (*flood fill*) à partir de `(x, y)` avec `c` |
| `setchar c` | change le caractère de crayon courant (défaut `#`) |
| `clear` | vide la grille (dimensions conservées) |
| `render` | affiche la grille courante |
| `quit` / `exit` | termine (EOF termine aussi) |

Case vide = `.`. Une ligne inconnue, un mauvais nombre d'arguments ou des
coordonnées hors canevas produisent un message d'erreur **sans interrompre la
session** : l'état précédent est conservé et la lecture continue.

## Architecture

Architecture **cœur fonctionnel / coquille impérative** : toute la logique métier
est pure et déterministe, les entrées/sorties sont poussées aux frontières.

```txt
ligne ─► parse ─► interpret ─► AppState' ─► render (si demandé) ─► stdout
           │          │
           └─ Either ─┴─ DrawError ─► message (état inchangé)
```

| Package | Rôle | Pur ? |
|---|---|:---:|
| `model` | types algébriques : `Command`, `Canvas`, `AppState`, `DrawError` | ✅ |
| `parser` | `String → Either[DrawError, Command]` | ✅ |
| `interpreter` | `(AppState, Command) → Either[DrawError, AppState]` | ✅ |
| `render` | `Canvas → String` | ✅ |
| `io` | sources d'entrée (stdin/fichier), boucle de lecture, affichage | ❌ |

La conception détaillée est dans [`docs/DAT.md`](./docs/DAT.md) (composants,
modèle de données, convention de coordonnées, flux d'exécution) ; chaque décision
structurante est justifiée dans une [ADR](./docs/adr/0000-index.md).

## Tests

Framework **MUnit**. Le cœur étant pur, il se teste sans I/O.

```sh
sbt test                        # toute la suite
sbt "testOnly *EndToEndSuite"   # une suite
```

## Contraintes de qualité

Le [`build.sbt`](./build.sbt) durcit la compilation : `-Werror` (tout warning est
une erreur), `-Yexplicit-nulls`, **WartRemover `Warts.all` en erreurs**, et
scalafmt à la compilation. Le code source proscrit `return`, `while`, `null`,
les regex, `var` et les collections mutables, `throw` (les échecs sont des
valeurs `Either`, `exit` réservé à la frontière), et tout `if`/`match` non
exhaustif. Détails et justifications dans [`docs/DAT.md`](./docs/DAT.md) §2.

## Structure du projet

```txt
src/main/scala/fr/esgi/al/funprog/
├── Main.scala            # point d'entrée : choix de la source, exit fatal
├── model/                # Command, Canvas, AppState, DrawError
├── parser/               # CommandParser
├── interpreter/          # Interpreter (dont flood fill)
├── render/               # Renderer
└── io/                   # InputSource, Repl (boucle récursive terminale)

src/test/scala/fr/esgi/al/funprog/   # suites MUnit miroir + EndToEndSuite
docs/                                # DAT + ADR
drawings/                            # scripts de dessin d'exemple
```

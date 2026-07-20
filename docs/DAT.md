# Document d'Architecture Technique — AsciiDraw

> Générateur de dessins ASCII en Scala 3 — projet ESGI 4e année (programmation fonctionnelle).

| | |
|---|---|
| **Statut** | Validé (périmètre base, niveaux 1 à 4) |
| **Date** | 2026-07-20 |
| **Langage** | Scala 3.8.4 (JVM), build `sbt` |
| **Périmètre** | Commandes `canvas`, `point`, `line`, `rect`, `fill`, `clear`, `setchar`, `render`, `quit`. **Hors périmètre** : bonus historique / `undo`. |
| **Décisions** | Voir les [ADR](./adr/0000-index.md). Ce document donne la vue d'ensemble ; chaque décision structurante est justifiée dans une ADR dédiée. |

---

## 1. Contexte et objectif

FunProg souhaite un générateur de dessin utilisable **dans le terminal, sans interface graphique**. Le programme lit une suite de commandes textuelles, les analyse, les interprète pour construire un état de dessin immuable, puis affiche une grille ASCII.

Exemple :

```txt
canvas 20 8
point 2 3
line 1 1 10 1
rect 5 2 6 3
render
```

produit :

```txt
....................
.##########.........
.....######.........
..*..#....#.........
.....######.........
....................
....................
....................
```

Le caractère `.` représente une case vide ; les autres caractères représentent les éléments dessinés.

## 2. Contraintes

### 2.1 Contraintes de conception (note = 0 si non respectées)

Interdits dans le code source du programme de dessin :

- `return`, `while`, `null`, expressions régulières ;
- `var` et collections mutables (`scala.collection.mutable.*`, `ArrayBuffer`, …) ;
- `throw` — les échecs sont modélisés par `Try` / `Either`, `exit` réservé à la frontière du programme en cas d'erreur fatale ;
- `if` non exhaustif (tout `if` a un `else`) et `pattern matching` non exhaustif ;
- ajout de bibliothèques hors de `project/Dependencies.scala` ;
- modification des options de compilation de `build.sbt`.

### 2.2 Contraintes imposées par le build (échec de `compile`)

Le `build.sbt` durcit la compilation ; du code toléré ailleurs échoue ici :

- **`-Werror`** : tout warning devient une erreur (imports/locaux/paramètres inutilisés, `-Wnonunit-statement`, `-Wvalue-discard`).
- **`-Yexplicit-nulls`** : `Null` n'est pas sous-type des types référence ; renforce l'interdiction de `null`.
- **WartRemover `Warts.all` en erreurs** : bannit mécaniquement `var`, `null`, `throw`, `return`, matches non exhaustifs, inférence `Any`, etc.
- **scalafmt à la compilation** : la source est reformatée pendant `compile`.

**Conséquence d'architecture** : on itère par petites compilations, et le cœur est conçu *total* (pas d'exception, matches exhaustifs, valeurs jamais ignorées).

## 3. Vue macroscopique

Architecture **cœur fonctionnel / coquille impérative** (*functional core, imperative shell*, [ADR-0002](./adr/0002-functional-core-imperative-shell.md)) : toute la logique métier est pure et déterministe ; les entrées/sorties sont poussées aux frontières.

```mermaid
flowchart LR
    subgraph Shell["Coquille I/O (effets)"]
        IN["Entrée<br/>stdin | fichier"]
        OUT["Sortie<br/>stdout"]
    end
    subgraph Core["Cœur pur (sans effet)"]
        P["Parser<br/>String → Command"]
        I["Interpreter<br/>(State, Command) → State"]
        R["Renderer<br/>Canvas → String"]
    end
    IN -->|ligne| P -->|Either| I -->|State| R --> OUT
    I -.->|DrawError| OUT
```

- **Parser** : transforme une ligne de texte en `Command`, ou en `DrawError` si la syntaxe est invalide.
- **Interpreter** : applique une `Command` à l'`AppState` courant et renvoie le nouvel état (ou une `DrawError` sémantique).
- **Renderer** : projette un `Canvas` en `String` affichable.
- **Coquille** : lit les lignes, orchestre l'enchaînement, imprime résultats et erreurs, gère la fin de programme.

## 4. Découpage en composants

Chaque composant a une responsabilité unique, une interface claire et est testable isolément.

| Package | Rôle | Pur ? | Dépend de |
|---|---|:---:|---|
| `model` | Types algébriques : `Command`, `Canvas`, `AppState`, `DrawError` | ✅ | — |
| `parser` | `String → Either[DrawError, Command]` | ✅ | `model` |
| `interpreter` | `(AppState, Command) → Either[DrawError, AppState]` (dont flood fill) | ✅ | `model` |
| `render` | `Canvas → String` | ✅ | `model` |
| `io` | Sources d'entrée (stdin / fichier), boucle de lecture, affichage | ❌ | tout le cœur |
| *(racine)* | `Main` : point d'entrée, sélection de la source, `exit` fatal | ❌ | `io` |

Règle de dépendances : les flèches ne pointent **que** du shell vers le cœur, jamais l'inverse. Aucun package du cœur n'importe de code d'I/O.

## 5. Modèle de données

Types algébriques immuables ([ADR-0003](./adr/0003-commandes-adt.md), [ADR-0004](./adr/0004-canevas-vector.md)).

### 5.1 Commandes

```scala
sealed trait Command
object Command:
  case class Canvas(width: Int, height: Int)          extends Command
  case class Point(x: Int, y: Int)                     extends Command
  case class Line(x1: Int, y1: Int, x2: Int, y2: Int)  extends Command
  case class Rect(x: Int, y: Int, width: Int, height: Int) extends Command
  case class Fill(x: Int, y: Int, char: Char)          extends Command
  case object Clear                                    extends Command
  case class SetChar(char: Char)                       extends Command
  case object Render                                   extends Command
  case object Quit                                     extends Command
```

### 5.2 Canevas et état

```scala
case class Canvas(width: Int, height: Int, cells: Vector[Vector[Char]])
// cells(y)(x) : ligne y, colonne x

case class AppState(canvas: Option[Canvas], penChar: Char)
// canvas = None tant qu'aucun `canvas` n'a été créé ; penChar = caractère de tracé courant
```

`Canvas` porte une grille `Vector[Vector[Char]]` : accès indexé rapide et copie structurelle efficace via `updated` ([ADR-0004](./adr/0004-canevas-vector.md)). L'`AppState` encapsule le canevas optionnel et le caractère de crayon courant modifié par `setchar`.

### 5.3 Erreurs

```scala
sealed trait DrawError:
  def message: String
object DrawError:
  case object NoCanvas                       extends DrawError // dessin avant `canvas`
  case class  UnknownCommand(name: String)   extends DrawError
  case class  InvalidArgCount(cmd: String)   extends DrawError
  case class  OutOfBounds(x: Int, y: Int)     extends DrawError
  case class  InvalidDimensions(w: Int, h: Int) extends DrawError
  case class  ParseError(line: String)       extends DrawError
```

Hiérarchie propre au programme ([ADR-0005](./adr/0005-erreurs-either.md)), transportée par `Either[DrawError, A]`.

## 6. Convention de coordonnées

Déduite des exemples de l'énoncé (`canvas 10 5` + `point 1 1` place le caractère sur la 2e ligne, 2e colonne) :

- origine **en haut à gauche** ;
- **0-based** : les indices valides d'un canevas `w × h` vont de `0` à `w-1` (colonnes) et `0` à `h-1` (lignes) ;
- `x` = **colonne** (horizontal), `y` = **ligne** (vertical) ;
- `canvas w h` → `w` colonnes, `h` lignes ; `rect x y w h` → colonnes `x..x+w-1`, lignes `y..y+h-1` (contour seul) ;
- case vide = `.` ; caractère de tracé par défaut = `#`.

Vérifié sur l'exemple avancé de l'énoncé (`canvas 12 6` + `setchar`/`line`/`rect`/`fill`) — voir la table de tests §9.

## 7. Flux d'exécution

Deux modes, même cœur ([ADR-0007](./adr/0007-boucle-recursive.md), [ADR-0008](./adr/0008-entree-stdin-fichier.md)).

### 7.1 Mode interactif (REPL)

```txt
AsciiDraw> canvas 10 5
AsciiDraw> point 1 1
AsciiDraw> render
..........
.*........
..........
..........
..........
```

Lecture ligne à ligne depuis `stdin`, interprétation immédiate, affichage à chaque `render`. `quit`/`exit` (ou EOF) termine.

### 7.2 Mode script

Un bloc de commandes (piped sur `stdin` ou lu depuis un **fichier** via better-files) est consommé ligne par ligne ; `render` affiche le dessin courant.

### 7.3 Enchaînement de l'état

La boucle de lecture est une **fonction récursive terminale** (pas de `while`). L'état évolue par pliage :

```txt
lignes ──► parse ──► interpret ──► AppState' ──► (render si demandé)
             │           │
             └─ Either ──┴─ DrawError ─► message d'erreur, l'état reste inchangé
```

Une erreur sur une ligne est signalée sans interrompre la session : l'état précédent est conservé et la lecture continue.

```mermaid
sequenceDiagram
    participant U as Entrée
    participant L as Boucle (récursive)
    participant P as Parser
    participant I as Interpreter
    participant R as Renderer
    U->>L: ligne
    L->>P: parse(ligne)
    alt syntaxe valide
        P-->>I: Command
        I-->>L: Right(AppState')
        opt Command == Render
            L->>R: render(canvas)
            R-->>U: grille ASCII
        end
    else invalide
        P-->>L: Left(DrawError)
        L-->>U: message d'erreur (état inchangé)
    end
    L->>L: récursion avec l'état courant
```

## 8. Gestion des erreurs

- Le cœur ne lève **aucune** exception : tout échec attendu est une valeur `Left(DrawError)`.
- Les erreurs et effets de bord sont confinés **aux frontières** (parsing d'entrée, affichage), pas au cœur.
- Cas couverts (exigés par l'énoncé) : commande inconnue, nombre d'arguments incorrect, coordonnées hors canevas, dessin avant création du canevas, dimensions invalides.
- Chaque `DrawError` porte un `message` lisible, affiché sur la sortie :

```txt
AsciiDraw> point 2 3
Erreur: aucun canevas n'a été créé

AsciiDraw> rect 1 2
Erreur: nombre d'arguments invalide pour rect
```

- Erreur **fatale** (ex. fichier d'entrée introuvable) : gérée dans `Main`, message + `sys.exit(code)` à la frontière — jamais de `throw` remontant du cœur.

## 9. Stratégie de test

MUnit. Le cœur étant pur, il se teste sans I/O.

| Composant | Ce qu'on teste |
|---|---|
| `parser` | chaque commande bien formée → bon `Command` ; entrées malformées → bon `DrawError` |
| `interpreter` | effet de chaque commande sur l'état ; erreurs sémantiques (hors bornes, sans canevas, dimensions ≤ 0) ; flood fill |
| `render` | grille vide, tracés simples, exemple avancé complet de l'énoncé |
| bout-en-bout | une liste de commandes → sortie ASCII attendue |

Cas minimaux exigés :

| Entrée | Résultat attendu |
|---|---|
| `canvas 5 3` puis `render` | grille vide 5×3 |
| `canvas 5 3` puis `point 1 1` | caractère tracé en `(1,1)` |
| `line 1 1 4 1` | ligne horizontale |
| `line 2 0 2 2` | ligne verticale |
| `rect 1 1 3 2` | rectangle contour |
| `clear` | canevas vidé |

Cas de non-régression (exemple avancé de l'énoncé) :

```txt
canvas 12 6
setchar x
line 11 1 11 4
setchar #
rect 2 1 6 4
fill 3 2 o
render
```

doit produire :

```txt
............
..######...x
..#oooo#...x
..#oooo#...x
..######...x
............
```

## 10. Arborescence cible

Packages sous `fr.esgi.al.funprog` (la classe `Main` reste `fr.esgi.al.funprog.Main`, imposée par `build.sbt`) :

```txt
src/main/scala/fr/esgi/al/funprog/
├── Main.scala                 # point d'entrée, choix de la source, exit fatal
├── model/
│   ├── Command.scala          # ADT des commandes
│   ├── Canvas.scala           # grille immuable
│   ├── AppState.scala         # canevas optionnel + crayon courant
│   └── DrawError.scala        # hiérarchie d'erreurs
├── parser/
│   └── CommandParser.scala    # String → Either[DrawError, Command]
├── interpreter/
│   └── Interpreter.scala      # (AppState, Command) → Either[DrawError, AppState]
├── render/
│   └── Renderer.scala         # Canvas → String
└── io/
    ├── InputSource.scala      # stdin | fichier (better-files)
    └── Repl.scala             # boucle de lecture récursive terminale

src/test/scala/fr/esgi/al/funprog/
├── parser/CommandParserSuite.scala
├── interpreter/InterpreterSuite.scala
├── render/RendererSuite.scala
└── EndToEndSuite.scala
```

> Le template livre `src/main/scala/progfun/Main.scala` (dossier `progfun`, package `fr.esgi.al.funprog`). La réorganisation ci-dessus par package est la cible ; seul le nom de classe `Main` est contraint par `build.sbt`.

## 11. Journal des décisions (ADR)

Voir l'[index des ADR](./adr/0000-index.md). Toute évolution structurante (ex. ajout du bonus `undo`) fera l'objet d'une **nouvelle** ADR plutôt qu'une réécriture de l'existant.

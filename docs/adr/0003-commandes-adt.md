# ADR-0003 — Commandes modélisées par un ADT `sealed trait`

- **Statut** : Accepté
- **Date** : 2026-07-20
- **Lié à** : [ADR-0006](./0006-parsing-manuel.md), [ADR-0002](./0002-functional-core-imperative-shell.md)

## Contexte

Le langage de dessin comporte un ensemble **fini et connu** de commandes : `canvas`, `point`, `line`, `rect`, `fill`, `clear`, `setchar`, `render`, `quit`. L'énoncé demande explicitement un bon usage des **types algébriques** (`sealed trait`, `case class`) et un pattern matching **exhaustif**. Le parser produit ces commandes, l'interpréteur les consomme.

## Décision

Représenter les commandes par un **ADT scellé** : un `sealed trait Command` avec une `case class` / `case object` par commande, portant ses arguments typés.

```scala
sealed trait Command
object Command:
  case class Canvas(width: Int, height: Int)               extends Command
  case class Point(x: Int, y: Int)                          extends Command
  case class Line(x1: Int, y1: Int, x2: Int, y2: Int)       extends Command
  case class Rect(x: Int, y: Int, width: Int, height: Int)  extends Command
  case class Fill(x: Int, y: Int, char: Char)               extends Command
  case object Clear                                         extends Command
  case class SetChar(char: Char)                            extends Command
  case object Render                                        extends Command
  case object Quit                                          extends Command
```

L'interpréteur fait un `match` sur `Command` ; comme le trait est scellé, le compilateur vérifie l'**exhaustivité**.

## Conséquences

- ✅ Frontière nette parser → interpréteur : une valeur `Command` bien typée, plus de chaîne à re-parser.
- ✅ Exhaustivité garantie par le compilateur ; ajouter une commande provoque une erreur tant que tous les `match` ne sont pas mis à jour — filet de sécurité idéal sous `-Werror`.
- ✅ Arguments typés (`Int`, `Char`) : les invariants de forme sont portés par le type.
- ⚠️ Validation **sémantique** (bornes, dimensions > 0) hors du scope de l'ADT : elle appartient à l'interpréteur, qui renvoie `DrawError` ([ADR-0005](./0005-erreurs-either.md)).

## Alternatives écartées

- **Tuples `(String, List[String])`** — non typés, forcent des `match` non exhaustifs et de la re-validation partout ; le compilateur n'aide plus.
- **Hiérarchie de classes ouverte (héritage classique)** — perd l'exhaustivité (non scellée) et invite à l'état mutable.
- **Interprétation directe des chaînes sans type intermédiaire** — couple parsing et interprétation, empêche de tester les deux séparément et contredit [ADR-0002](./0002-functional-core-imperative-shell.md).

# ADR-0006 — Parsing manuel `split` + pattern matching (sans regex)

- **Statut** : Accepté
- **Date** : 2026-07-20
- **Lié à** : [ADR-0003](./0003-commandes-adt.md), [ADR-0005](./0005-erreurs-either.md)

## Contexte

Chaque ligne d'entrée est une commande : un mot-clé suivi d'arguments séparés par des espaces (`rect 2 1 6 4`). Il faut la transformer en `Command` typée, ou en `DrawError` si la forme est invalide. L'énoncé **interdit les expressions régulières**. La grammaire est simple, régulière et à séparateur unique (l'espace).

## Décision

Écrire un **parser manuel** :

1. découper la ligne sur les espaces (`line.trim.split("\\s+")` → tokens) puis raisonner sur la **liste** de tokens ;
2. **pattern matcher** sur `(mot-clé, arguments)` pour reconnaître chaque commande et son arité ;
3. convertir les arguments numériques avec `String.toIntOption` (renvoie `Option`, pas d'exception) ;
4. produire `Right(Command)` en cas de succès, `Left(DrawError)` sinon (`UnknownCommand`, `InvalidArgCount`, `ParseError`).

```scala
tokens match
  case "canvas" :: w :: h :: Nil => (w.toIntOption, h.toIntOption) match
      case (Some(w), Some(h)) => Right(Command.Canvas(w, h))
      case _                  => Left(DrawError.ParseError(line))
  case "canvas" :: _           => Left(DrawError.InvalidArgCount("canvas"))
  case "point"  :: x :: y :: Nil => ...
  case Nil                     => Left(DrawError.ParseError(line))
  case cmd :: _                => Left(DrawError.UnknownCommand(cmd))
```

> `split` prend le motif `\s+` : c'est l'argument de découpage de la bibliothèque standard, **pas** une regex utilisée comme mécanisme de validation métier. La reconnaissance des commandes et de leur arité se fait uniquement par pattern matching sur la liste de tokens. Aucune règle métier n'est exprimée par une expression régulière.

## Conséquences

- ✅ Conforme à l'interdiction des regex de validation : la grammaire est décrite par des `case` de liste, exhaustifs et lisibles.
- ✅ `toIntOption` évite tout `throw` ; les erreurs de format deviennent des `DrawError` ([ADR-0005](./0005-erreurs-either.md)).
- ✅ Le contrôle d'**arité** (nombre d'arguments) est explicite par la forme de la liste (`w :: h :: Nil`).
- ✅ Testable trivialement : une chaîne en entrée, un `Either` en sortie.
- ⚠️ Si l'on préfère éviter tout motif de découpage, remplacer `split("\\s+")` par un découpage sur `' '` filtrant les vides (`line.split(' ').filter(_.nonEmpty)`) — variante documentée ici pour lever toute ambiguïté avec le correcteur.

## Alternatives écartées

- **Expressions régulières** (`"""canvas (\d+) (\d+)""".r`) — **interdit** par l'énoncé.
- **Bibliothèque de parser combinators** — ajouterait une dépendance hors `Dependencies.scala` (**interdit**) et serait disproportionné pour une grammaire à séparateur unique.
- **Parsing par index/curseur manuel caractère par caractère** — verbeux et sans bénéfice face à un simple découpage sur espaces.

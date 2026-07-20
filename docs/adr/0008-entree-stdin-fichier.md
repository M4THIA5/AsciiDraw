# ADR-0008 — Entrée depuis stdin **et** fichier (better-files)

- **Statut** : Accepté
- **Date** : 2026-07-20
- **Lié à** : [ADR-0002](./0002-functional-core-imperative-shell.md), [ADR-0007](./0007-boucle-recursive.md)

## Contexte

L'énoncé prévoit un mode interactif (saisie au terminal) **et** un mode script (bloc de commandes puis `render`). Le livrable doit fournir des exemples d'exécution. Le template fournit déjà `better-files` dans `project/Dependencies.scala` et configure `run / connectInput := true` (stdin branché sur le JVM forké). Aucune dépendance supplémentaire n'est autorisée.

## Décision

Supporter **deux sources d'entrée**, sélectionnées par les **arguments de ligne de commande** de `Main`, derrière une abstraction commune qui fournit les lignes au cœur :

- **sans argument** → lecture depuis **`stdin`** (mode interactif REPL, ou script piped `cat script.txt | sbt run`) ;
- **avec un chemin de fichier en argument** → lecture du **fichier** via `better-files` (`File(path).lines.toList`), puis traitement en mode script.

```scala
// Main : frontière, choix de la source
args.toList match
  case Nil         => Repl.fromStdin(AppState.initial)          // interactif / stdin
  case path :: Nil => InputSource.fromFile(path) match
      case Right(lines) => Repl.fromLines(lines, AppState.initial)
      case Left(err)    => Console.err.println(err.message); sys.exit(1)  // erreur fatale
  case _           => Console.err.println("usage: [fichier]"); sys.exit(2)
```

La lecture de fichier renvoie un `Either[DrawError, List[String]]` (fichier absent / illisible = erreur **fatale** traitée dans `Main`, sans `throw` — cf. [ADR-0005](./0005-erreurs-either.md)). Dans les deux cas, les lignes alimentent la **même** logique de progression d'état ([ADR-0007](./0007-boucle-recursive.md)).

## Conséquences

- ✅ Couvre les deux modes demandés avec un seul cœur ; seule la coquille d'entrée change.
- ✅ Le mode fichier facilite les **exemples d'exécution** reproductibles exigés au livrable (scripts versionnés).
- ✅ Utilise `better-files`, **déjà** disponible ; aucune dépendance ajoutée.
- ✅ Les échecs d'I/O deviennent des valeurs (`Either`) et l'`exit` reste cantonné à `Main`.
- ⚠️ Un léger aiguillage d'arguments dans `Main` (usage à documenter dans le `README`).

## Alternatives écartées

- **stdin uniquement** — simple, mais oblige à piper pour rejouer un script et complique la fourniture d'exemples ; on renonce à la source fichier native alors que la lib est fournie.
- **Fichier uniquement** — supprime le mode interactif REPL explicitement décrit par l'énoncé.
- **Lire le fichier soi-même via `scala.io.Source`** — possible, mais `better-files` est fourni pour cela, avec une API plus sûre et déjà au classpath.

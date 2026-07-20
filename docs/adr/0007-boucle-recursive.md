# ADR-0007 — Boucle de lecture récursive terminale + pliage d'état

- **Statut** : Accepté
- **Date** : 2026-07-20
- **Lié à** : [ADR-0002](./0002-functional-core-imperative-shell.md), [ADR-0005](./0005-erreurs-either.md)

## Contexte

Le programme consomme une séquence de lignes et fait **évoluer un état** (`AppState`) au fil des commandes. L'énoncé **interdit `while`, `var` et `return`**, et met en avant **récursivité**, **immutabilité** et **fonctions d'ordre supérieur**. Deux modes coexistent : interactif (lignes lues au fil de l'eau) et script (bloc de lignes déjà disponible).

## Décision

Piloter la progression **sans boucle impérative ni état mutable** :

- **Mode script** (lignes déjà connues) : replier la liste avec `foldLeft`, en partant de l'état initial, chaque étape appliquant `parse` puis `interpret` :

  ```scala
  lines.foldLeft(AppState.initial) { (state, line) =>
    step(state, line) // parse >=> interpret ; affiche erreur ou render, renvoie l'état suivant
  }
  ```

- **Mode interactif** (lignes lues une à une depuis `stdin`) : une **fonction récursive terminale** (`@tailrec`) qui lit une ligne, calcule l'état suivant, s'imprime si besoin, puis se rappelle avec ce nouvel état ; l'arrêt survient sur `quit`/`exit` ou EOF (`None`).

  ```scala
  @tailrec def loop(state: AppState): Unit =
    readLine() match
      case None            => ()                 // EOF
      case Some(line)      => decide(state, line) match
          case Stop          => ()                // quit/exit
          case Continue(s2)  => loop(s2)          // récursion terminale
  ```

L'état n'est **jamais muté** : chaque itération produit un nouvel `AppState` transmis en argument. La récursion terminale garantit l'absence de débordement de pile en session longue.

## Conséquences

- ✅ Aucun `while`/`var`/`return` : conforme à l'énoncé et à WartRemover.
- ✅ `@tailrec` documente et **force** la récursion terminale (erreur de compilation sinon) → pas de risque de pile.
- ✅ Même cœur `step` pour les deux modes ; seule la source des lignes diffère ([ADR-0008](./0008-entree-stdin-fichier.md)).
- ✅ L'état est explicite et immuable : raisonnement et test facilités (rejouer une liste de commandes = un `foldLeft`).
- ⚠️ Les effets (lecture ligne, affichage) vivent dans la fonction de boucle, côté coquille — délibéré ([ADR-0002](./0002-functional-core-imperative-shell.md)) ; le calcul de l'état suivant, lui, reste pur.

## Alternatives écartées

- **`while` + `var state`** — **interdit** (énoncé, WartRemover).
- **Récursion non terminale** — risque de `StackOverflow` sur une longue session interactive.
- **`Iterator`/`LazyList` avec effets dans un `foreach`** — masque l'état, tente d'utiliser des variables capturées mutables ; moins clair qu'un `foldLeft`/`@tailrec` explicite.

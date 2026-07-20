# ADR-0004 — Canevas en `Vector[Vector[Char]]`

- **Statut** : Accepté
- **Date** : 2026-07-20
- **Lié à** : [ADR-0003](./0003-commandes-adt.md)

## Contexte

Le canevas est une grille rectangulaire `width × height` de caractères. Les commandes le modifient case par case (`point`, `line`, `rect`, `fill`) puis on l'affiche en entier (`render`). Contraintes : **immutabilité** stricte (pas de `var`, pas de collection mutable), accès et mise à jour par coordonnées `(x, y)`, rendu ligne par ligne. `fill` fait un parcours de zone connexe qui teste et écrit de nombreuses cases.

## Décision

Représenter la grille par un **`Vector[Vector[Char]]`**, indexé `cells(y)(x)` (ligne puis colonne) :

```scala
case class Canvas(width: Int, height: Int, cells: Vector[Vector[Char]])
```

- création : `Vector.fill(height)(Vector.fill(width)('.'))` ;
- écriture d'une case : `cells.updated(y, cells(y).updated(x, c))` — renvoie un **nouveau** `Canvas`, l'ancien est intact ;
- rendu : `cells.map(_.mkString).mkString("\n")`.

## Conséquences

- ✅ Accès indexé et `updated` en temps quasi constant (`Vector` = trie 32-aire) — adapté aux nombreux tests/écritures de `fill` et au rendu.
- ✅ Immutabilité native : chaque modification produit une nouvelle valeur, cohérent avec le pliage d'état ([ADR-0007](./0007-boucle-recursive.md)).
- ✅ Ordre des lignes préservé → rendu direct, sans tri.
- ⚠️ `updated` recopie le chemin vers la feuille (log₃₂) : négligeable aux tailles de canevas visées.
- ⚠️ La validation des bornes reste à la charge de l'interpréteur avant tout `updated` (sinon `IndexOutOfBounds`) — traité via [ADR-0005](./0005-erreurs-either.md).

## Alternatives écartées

- **`Map[(Int, Int), Char]`** — élégant pour les cases « allumées », mais oblige à gérer un défaut pour les cases vides, complique le rendu (itérer toutes les positions dans l'ordre) et n'apporte rien puisque la grille est dense.
- **`List[List[Char]]`** — accès et `updated` en O(n) (parcours linéaire) ; pénalisant pour `fill` et l'indexation aléatoire.
- **`Array[Array[Char]]`** — mutable : **interdit** (WartRemover) et contraire à l'immutabilité exigée.
- **`String` unique + arithmétique d'index** — compact mais illisible, et chaque écriture reconstruit toute la chaîne.

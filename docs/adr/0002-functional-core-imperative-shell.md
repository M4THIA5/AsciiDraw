# ADR-0002 — Cœur fonctionnel / coquille impérative

- **Statut** : Accepté
- **Date** : 2026-07-20
- **Lié à** : [ADR-0005](./0005-erreurs-either.md), [ADR-0007](./0007-boucle-recursive.md)

## Contexte

Le programme doit lire des commandes (effet : `stdin`/fichier), les interpréter (logique métier) et afficher un dessin (effet : `stdout`). L'énoncé exige explicitement la **séparation entre logique pure et entrées/sorties** et de *« limiter les effets de bord et la gestion d'erreur aux frontières du programme »*. Le build (`-Werror`, WartRemover) sanctionne toute impureté cachée (valeur ignorée, statement non-unit).

## Décision

Adopter le patron **functional core, imperative shell** :

- un **cœur pur** sans effet, déterministe et total, réparti en trois transformations :
  - `parser` : `String → Either[DrawError, Command]` ;
  - `interpreter` : `(AppState, Command) → Either[DrawError, AppState]` ;
  - `render` : `Canvas → String` ;
- une **coquille** mince (`io`, `Main`) qui porte **tous** les effets : lecture des lignes, boucle, affichage, `exit` fatal.

Les dépendances ne vont que de la coquille vers le cœur. Aucun package du cœur n'importe de code d'I/O.

## Conséquences

- ✅ Le cœur se teste sans I/O : entrée = valeur, sortie = valeur.
- ✅ Effets et erreurs confinés aux frontières, comme demandé par l'énoncé.
- ✅ Facilite les deux modes (interactif, script) : même cœur, coquilles d'entrée différentes.
- ✅ Compatible avec les contraintes du build : le cœur n'a ni effet caché ni exception.
- ⚠️ Impose de faire remonter l'état explicitement (pas de mutation en place) — voir [ADR-0007](./0007-boucle-recursive.md).

## Alternatives écartées

- **Logique mêlée aux I/O** (lecture + dessin + affichage entrelacés) — viole l'exigence de séparation, rend le cœur intestable et multiplie les effets de bord.
- **Effets typés / `State` monad / tagless-final** — apporterait une gestion d'effets plus riche mais inutile ici (aucun effet concurrent ni ressource à gérer) ; surcoût de complexité contraire au YAGNI et au barème « clarté ».

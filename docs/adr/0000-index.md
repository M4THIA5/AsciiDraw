# Journal des décisions d'architecture (ADR)

Chaque décision structurante d'AsciiDraw est consignée dans un fichier au format **MADR allégé** ([ADR-0001](./0001-format-des-adr.md)) : *Contexte · Décision · Conséquences · Alternatives écartées*.

| N° | Titre | Statut |
|---|---|---|
| [0001](./0001-format-des-adr.md) | Format et usage des ADR | Accepté |
| [0002](./0002-functional-core-imperative-shell.md) | Cœur fonctionnel / coquille impérative | Accepté |
| [0003](./0003-commandes-adt.md) | Commandes modélisées par un ADT `sealed trait` | Accepté |
| [0004](./0004-canevas-vector.md) | Canevas en `Vector[Vector[Char]]` | Accepté |
| [0005](./0005-erreurs-either.md) | Erreurs par `Either` + hiérarchie `DrawError` | Accepté |
| [0006](./0006-parsing-manuel.md) | Parsing manuel `split` + pattern matching (sans regex) | Accepté |
| [0007](./0007-boucle-recursive.md) | Boucle de lecture récursive terminale + pliage d'état | Accepté |
| [0008](./0008-entree-stdin-fichier.md) | Entrée depuis stdin **et** fichier (better-files) | Accepté |

## Comment ajouter une ADR

1. Copier la structure d'une ADR existante ; numéroter à la suite (`NNNN-titre-court.md`).
2. Renseigner Contexte / Décision / Conséquences / Alternatives.
3. Ajouter la ligne correspondante dans ce tableau.
4. Ne **jamais** réécrire une décision passée : une décision qui change est *remplacée* par une nouvelle ADR qui référence l'ancienne (statut de l'ancienne → « Remplacé par ADR-XXXX »).

> Périmètre courant : programme de base (niveaux 1 à 4). Le bonus (`undo`, historique d'états) n'est pas couvert ; s'il est ajouté, il donnera lieu à une nouvelle ADR.

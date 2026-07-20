# ADR-0005 — Erreurs par `Either` + hiérarchie `DrawError`

- **Statut** : Accepté
- **Date** : 2026-07-20
- **Lié à** : [ADR-0002](./0002-functional-core-imperative-shell.md), [ADR-0007](./0007-boucle-recursive.md)

## Contexte

Le programme doit gérer proprement plusieurs erreurs : commande inconnue, nombre d'arguments incorrect, coordonnées hors canevas, dessin avant création du canevas, dimensions invalides. L'énoncé **interdit `throw`** (privilégier `Try`/`Either`, `exit` seulement en erreur fatale) et **recommande une hiérarchie d'erreurs propre**. WartRemover interdit aussi `null` et les matches non exhaustifs.

## Décision

Modéliser les échecs attendus par une **hiérarchie scellée `DrawError`** transportée par **`Either[DrawError, A]`** dans tout le cœur.

```scala
sealed trait DrawError:
  def message: String
object DrawError:
  case object NoCanvas                          extends DrawError
  case class  UnknownCommand(name: String)      extends DrawError
  case class  InvalidArgCount(cmd: String)      extends DrawError
  case class  OutOfBounds(x: Int, y: Int)        extends DrawError
  case class  InvalidDimensions(w: Int, h: Int)  extends DrawError
  case class  ParseError(line: String)          extends DrawError
```

- `parser` renvoie `Either[DrawError, Command]` ; `interpreter` renvoie `Either[DrawError, AppState]` ;
- l'enchaînement des étapes utilise `flatMap` / `for`-comprehension (court-circuit sur `Left`) ;
- chaque `DrawError` expose un `message` lisible ; la **coquille** l'affiche (`Erreur: …`) sans interrompre la session ;
- une erreur **fatale** (ex. fichier introuvable) est traitée dans `Main` : message + `sys.exit(code)` à la frontière, jamais de `throw` propagé.

## Conséquences

- ✅ Zéro `throw` dans le cœur ; conforme à l'énoncé et à WartRemover.
- ✅ Les erreurs sont des **valeurs** typées : le compilateur force à les traiter, le `match` sur `DrawError` est exhaustif.
- ✅ Sur une ligne erronée, l'état précédent est conservé et la boucle continue — robustesse en mode interactif.
- ✅ Messages centralisés (un `message` par cas), faciles à tester et à localiser.
- ⚠️ Le style `Either`/`for` impose de propager explicitement les erreurs plutôt que de les laisser remonter ; c'est le prix de la totalité.

## Alternatives écartées

- **Exceptions + `throw`/`try`** — **interdit** par l'énoncé et WartRemover ; masque les chemins d'erreur au compilateur.
- **`Try[A]`** — enveloppe des `Throwable`, moins précis qu'un ADT métier fermé ; on perd l'exhaustivité et la richesse des cas.
- **`Option[A]`** — signale l'échec mais **efface la cause** ; impossible d'afficher un message d'erreur ciblé.
- **Codes de retour entiers / sentinelles** — non typés, `null`-esques, contraires à l'esprit fonctionnel.

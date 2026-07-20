# ADR-0001 — Format et usage des ADR

- **Statut** : Accepté
- **Date** : 2026-07-20

## Contexte

Le projet est évalué en partie sur la **qualité de modélisation** et la **clarté**. Les choix de conception (représentation de l'état, gestion d'erreurs, style d'architecture) doivent être traçables et justifiés, sans alourdir le code. Il faut un format léger, versionné avec le code, lisible par un correcteur.

## Décision

Consigner chaque décision structurante dans un fichier Markdown sous `docs/adr/`, au format **MADR allégé** avec les rubriques :

- **Contexte** — le problème et les forces en présence ;
- **Décision** — le choix retenu, formulé à l'actif ;
- **Conséquences** — effets positifs et négatifs, dettes acceptées ;
- **Alternatives écartées** — options considérées et pourquoi elles perdent.

Conventions :

- nommage `NNNN-titre-court.md`, numérotation incrémentale à partir de `0001` ;
- un statut par ADR : `Proposé` → `Accepté` → éventuellement `Remplacé par ADR-XXXX` ;
- les ADR sont **immuables** une fois acceptées ; un changement de cap crée une nouvelle ADR qui référence l'ancienne ;
- `0000-index.md` maintient la table des ADR.

## Conséquences

- ✅ Les décisions sont justifiées et datées, indépendamment de l'historique git.
- ✅ Le [DAT](../DAT.md) reste synthétique et délègue les justifications aux ADR.
- ✅ Format connu (MADR), sans outillage ni dépendance.
- ⚠️ Discipline requise : toute décision structurante doit être écrite avant d'être codée, et l'index tenu à jour.

## Alternatives écartées

- **Tout justifier dans le DAT** — le DAT deviendrait long et mélangerait vue d'ensemble et débats ponctuels ; les décisions perdraient leur date et leur contexte propre.
- **Commentaires dans le code** — dispersés, non transversaux, illisibles pour qui découvre l'architecture.
- **MADR complet (toutes rubriques, options notées)** — trop cérémonieux pour la taille du projet ; l'énergie doit aller au code.

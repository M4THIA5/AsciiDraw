# Dessins d'exemple — AsciiDraw

Scripts de commandes AsciiDraw (un ordre par ligne, terminé par `render`).
Chaque fichier est un exemple d'exécution du programme (cf. énoncé §NB).

## Lancer un dessin

Mode script — passer le fichier en argument :

```sh
sbt "run drawings/house.txt"
```

Mode interactif — rediriger le fichier sur l'entrée standard :

```sh
sbt run < drawings/house.txt
```

Seules les commandes du programme sont acceptées (`canvas`, `point`, `line`,
`rect`, `fill`, `clear`, `setchar`, `render`, `quit`) : pas de lignes de
commentaire dans les scripts (une ligne inconnue afficherait une erreur).
`line` est limité aux tracés horizontaux et verticaux.

## Catalogue

| Fichier | Rendu |
|---|---|
| `advanced.txt` | exemple avancé de l'énoncé (canevas 12×6 : rectangle rempli + colonne `x`) |
| `house.txt` | maison : toit débordant, deux fenêtres, une porte |
| `smiley.txt` | visage : yeux `o` et sourire |
| `nested_boxes.txt` | rectangles concentriques avec cœur rempli |
| `staircase.txt` | escalier en lignes horizontales/verticales |
| `initials_al.txt` | initiales « AL » en lettres bloc |

### advanced.txt

```txt
............
..######...x
..#oooo#...x
..#oooo#...x
..######...x
............
```

### house.txt

```txt
................
................
################
..############..
..#oo.....oo.#..
..#oo.####oo.#..
..#...#..#...#..
..#...#..#...#..
..############..
................
```

### smiley.txt

```txt
###########
#.........#
#..o...o..#
#.........#
#.#.....#.#
#..#####..#
###########
```

### nested_boxes.txt

```txt
#############
#...........#
#.+++++++++.#
#.+.......+.#
#.+.#####.+.#
#.+.#ooo#.+.#
#.+.#ooo#.+.#
#.+.#ooo#.+.#
#.+.#####.+.#
#.+.......+.#
#.+++++++++.#
#...........#
#############
```

### staircase.txt

```txt
............
......######
......#.....
....###.....
....#.......
..###.......
..#.........
###.........
```

### initials_al.txt

```txt
###.#..
#.#.#..
###.#..
#.#.#..
#.#.###
```

package fr.esgi.al.funprog

import java.io.ByteArrayOutputStream

import fr.esgi.al.funprog.io.InputSource
import fr.esgi.al.funprog.io.Repl
import fr.esgi.al.funprog.model.AppState

/**
 * Tests bout-en-bout : une liste de commandes textuelles est pliée par
 * `Repl.fromLines`, la sortie standard capturée est comparée à la grille ASCII
 * attendue (DAT §9). Couvre les cas minimaux exigés et la non-régression de
 * l'exemple avancé de l'énoncé — le chemin complet `parse → interpret →
 * render`.
 */
class EndToEndSuite extends munit.FunSuite:

  /** Exécute les commandes et renvoie tout ce qui a été écrit sur `stdout`. */
  private def run(commands: String*): String =
    val out = new ByteArrayOutputStream()
    Console.withOut(out):
      Repl.fromLines(commands.toList, AppState.initial)
    out.toString

  /**
   * Charge un script depuis un fichier (comme `Main` en mode script) et renvoie
   * sa sortie standard ; un fichier illisible échoue le test.
   */
  private def runFile(path: String): String =
    InputSource.fromFile(path) match
      case Left(message) => fail(message)
      case Right(lines)  => run(lines*)

  /**
   * Grille attendue : lignes jointes par `\n`, avec le `\n` final de `println`.
   */
  private def grid(lines: String*): String =
    lines.mkString("", "\n", "\n")

  // --- cas minimaux exigés (table DAT §9) ---

  test("canvas 5 3 puis render : grille vide 5×3"):
    assertEquals(
      run("canvas 5 3", "render"),
      grid(".....", ".....", ".....")
    )

  test("point 1 1 : caractère tracé en (1, 1)"):
    assertEquals(
      run("canvas 5 3", "point 1 1", "render"),
      grid(".....", ".#...", ".....")
    )

  test("line 1 1 4 1 : ligne horizontale"):
    assertEquals(
      run("canvas 5 3", "line 1 1 4 1", "render"),
      grid(".....", ".####", ".....")
    )

  test("line 2 0 2 2 : ligne verticale"):
    assertEquals(
      run("canvas 5 3", "line 2 0 2 2", "render"),
      grid("..#..", "..#..", "..#..")
    )

  test("rect 1 1 3 2 : rectangle contour"):
    assertEquals(
      run("canvas 5 3", "rect 1 1 3 2", "render"),
      grid(".....", ".###.", ".###.")
    )

  test("clear : canevas vidé, dimensions conservées"):
    assertEquals(
      run("canvas 5 3", "point 1 1", "clear", "render"),
      grid(".....", ".....", ".....")
    )

  // --- non-régression : exemple avancé de l'énoncé (DAT §9) ---

  test("exemple avancé : line + setchar + rect + fill"):
    val output = run(
      "canvas 12 6",
      "setchar x",
      "line 11 1 11 4",
      "setchar #",
      "rect 2 1 6 4",
      "fill 3 2 o",
      "render"
    )
    assertEquals(
      output,
      grid(
        "............",
        "..######...x",
        "..#oooo#...x",
        "..#oooo#...x",
        "..######...x",
        "............"
      )
    )

  // --- exécution d'un fichier de dessin livré (mode script) ---

  test("fichier drawings/house.txt : rendu de la maison"):
    assertEquals(
      runFile("drawings/house.txt"),
      grid(
        "................",
        "................",
        "################",
        "..############..",
        "..#oo.....oo.#..",
        "..#oo.####oo.#..",
        "..#...#..#...#..",
        "..#...#..#...#..",
        "..############..",
        "................"
      )
    )

  // --- terminaison : quit arrête, les lignes suivantes sont ignorées ---

  test("quit arrête le pliage : render ultérieur ignoré"):
    assertEquals(
      run("canvas 2 2", "render", "quit", "point 0 0", "render"),
      grid("..", "..")
    )

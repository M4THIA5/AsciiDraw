package fr.esgi.al.funprog.io

import java.io.ByteArrayOutputStream

import fr.esgi.al.funprog.model.AppState
import fr.esgi.al.funprog.model.Canvas
import fr.esgi.al.funprog.model.DrawError

class ReplSuite extends munit.FunSuite:

  /** Grille vide `w × h` remplie de points. */
  private def blank(width: Int, height: Int): Canvas =
    Canvas(width, height, Vector.fill(height)(Vector.fill(width)('.')))

  private def withCanvas(canvas: Canvas): AppState =
    AppState(Some(canvas), '#')

  // --- step : transition pure (état suivant + sorties + arrêt) ---

  test("ligne vide : aucune sortie, état inchangé, on continue"):
    val result = Repl.step(AppState.initial, "   ")
    assertEquals(result.next, AppState.initial)
    assertEquals(result.stdout, None)
    assertEquals(result.stderr, None)
    assertEquals(result.stop, false)

  test("quit : demande l'arrêt sans sortie"):
    val result = Repl.step(withCanvas(blank(2, 2)), "quit")
    assertEquals(result.stop, true)
    assertEquals(result.stdout, None)
    assertEquals(result.stderr, None)

  test("ligne mal formée : message d'erreur sur stderr, état conservé"):
    val state = withCanvas(blank(2, 2))
    val result = Repl.step(state, "wat")
    assertEquals(result.next, state)
    assertEquals(result.stderr, Some(DrawError.UnknownCommand("wat").message))
    assertEquals(result.stdout, None)
    assertEquals(result.stop, false)

  test("erreur sémantique : point hors canevas → stderr, état conservé"):
    val state = withCanvas(blank(2, 2))
    val result = Repl.step(state, "point 5 5")
    assertEquals(result.next, state)
    assertEquals(result.stderr, Some(DrawError.OutOfBounds(5, 5).message))
    assertEquals(result.stdout, None)

  test("commande de dessin : état mis à jour, aucune sortie"):
    val result = Repl.step(withCanvas(blank(3, 1)), "point 0 0")
    assertEquals(result.stdout, None)
    assertEquals(result.stderr, None)
    assertEquals(result.stop, false)
    assertEquals(
      result.next.canvas.map(_.cells),
      Some(Vector(Vector('#', '.', '.')))
    )

  test("render : grille projetée sur stdout"):
    val result = Repl.step(withCanvas(blank(2, 2)), "render")
    assertEquals(result.stdout, Some("..\n.."))
    assertEquals(result.stderr, None)
    assertEquals(result.stop, false)

  test("render sans canevas : erreur NoCanvas sur stderr"):
    val result = Repl.step(AppState.initial, "render")
    assertEquals(result.stdout, None)
    assertEquals(result.stderr, Some(DrawError.NoCanvas.message))

  // --- fromLines : pliage d'état + terminaison sur quit (DAT §7.3) ---

  test("fromLines : enchaîne l'état et s'arrête sur quit"):
    val out = new ByteArrayOutputStream()
    Console.withOut(out):
      Repl.fromLines(
        List("canvas 2 2", "point 0 0", "render", "quit", "render"),
        AppState.initial
      )
    assertEquals(out.toString, "#.\n..\n")

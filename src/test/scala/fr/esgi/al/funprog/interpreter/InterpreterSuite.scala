package fr.esgi.al.funprog.interpreter

import fr.esgi.al.funprog.model.AppState
import fr.esgi.al.funprog.model.Canvas
import fr.esgi.al.funprog.model.Command
import fr.esgi.al.funprog.model.DrawError

class InterpreterSuite extends munit.FunSuite:

  private val initial: AppState = AppState(None, '#')

  /** Plie l'interprétation d'une liste de commandes sur l'état initial. */
  private def run(commands: List[Command]): Either[DrawError, AppState] =
    commands.foldLeft[Either[DrawError, AppState]](
      Right[DrawError, AppState](initial)
    )((acc, command) =>
      acc.flatMap(state => Interpreter.interpret(state, command))
    )

  /** Construit une grille `cells(y)(x)` à partir de lignes textuelles. */
  private def grid(rows: String*): Vector[Vector[Char]] =
    rows.toVector.map(_.toVector)

  private def state(
      penChar: Char,
      rows: String*
  ): Either[DrawError, AppState] =
    val cells = grid(rows*)
    val width = rows.headOption.map(_.length).getOrElse(0)
    Right[DrawError, AppState](
      AppState(Some(Canvas(width, cells.length, cells)), penChar)
    )

  private def err(error: DrawError): Either[DrawError, AppState] =
    Left[DrawError, AppState](error)

  // --- canvas : création et dimensions (DAT §9) ---

  test("canvas crée une grille vide remplie de points"):
    assertEquals(
      run(List(Command.Canvas(3, 2))),
      state('#', "...", "...")
    )

  test("canvas largeur nulle → InvalidDimensions"):
    assertEquals(
      run(List(Command.Canvas(0, 2))),
      err(DrawError.InvalidDimensions(0, 2))
    )

  test("canvas hauteur négative → InvalidDimensions"):
    assertEquals(
      run(List(Command.Canvas(3, -1))),
      err(DrawError.InvalidDimensions(3, -1))
    )

  // --- dessin avant canvas → NoCanvas ---

  test("point avant canvas → NoCanvas"):
    assertEquals(run(List(Command.Point(0, 0))), err(DrawError.NoCanvas))

  test("clear avant canvas → NoCanvas"):
    assertEquals(run(List(Command.Clear)), err(DrawError.NoCanvas))

  // --- point ---

  test("point pose le crayon en (x, y)"):
    assertEquals(
      run(List(Command.Canvas(3, 3), Command.Point(1, 1))),
      state('#', "...", ".#.", "...")
    )

  test("point hors bornes → OutOfBounds"):
    assertEquals(
      run(List(Command.Canvas(3, 3), Command.Point(3, 0))),
      err(DrawError.OutOfBounds(3, 0))
    )

  // --- line horizontale / verticale ---

  test("line horizontale"):
    assertEquals(
      run(List(Command.Canvas(5, 1), Command.Line(1, 0, 3, 0))),
      state('#', ".###.")
    )

  test("line verticale"):
    assertEquals(
      run(List(Command.Canvas(3, 3), Command.Line(2, 0, 2, 2))),
      state('#', "..#", "..#", "..#")
    )

  test("line hors bornes → OutOfBounds"):
    // signale la première case du tracé qui sort du canevas.
    assertEquals(
      run(List(Command.Canvas(3, 3), Command.Line(0, 0, 0, 5))),
      err(DrawError.OutOfBounds(0, 3))
    )

  // --- rect (contour) ---

  test("rect dessine le contour seul"):
    assertEquals(
      run(List(Command.Canvas(5, 5), Command.Rect(1, 1, 3, 3))),
      state('#', ".....", ".###.", ".#.#.", ".###.", ".....")
    )

  test("rect hors bornes → OutOfBounds"):
    // le contour déborde ; la première case hors canevas est signalée.
    assertEquals(
      run(List(Command.Canvas(3, 3), Command.Rect(1, 1, 5, 2))),
      err(DrawError.OutOfBounds(3, 1))
    )

  test("rect dimensions non positives → InvalidDimensions"):
    assertEquals(
      run(List(Command.Canvas(3, 3), Command.Rect(0, 0, 0, 2))),
      err(DrawError.InvalidDimensions(0, 2))
    )

  // --- fill (flood fill 4-connexe) ---

  test("fill remplit la zone connexe de même caractère"):
    assertEquals(
      run(List(Command.Canvas(3, 3), Command.Fill(0, 0, 'o'))),
      state('#', "ooo", "ooo", "ooo")
    )

  test("fill s'arrête aux frontières d'un autre caractère"):
    // rect creuse un contour ; le fill de l'intérieur ne déborde pas.
    assertEquals(
      run(
        List(
          Command.Canvas(4, 4),
          Command.Rect(0, 0, 4, 4),
          Command.Fill(1, 1, 'o')
        )
      ),
      state('#', "####", "#oo#", "#oo#", "####")
    )

  test("fill est un no-op si le caractère cible est déjà celui demandé"):
    assertEquals(
      run(List(Command.Canvas(2, 2), Command.Fill(0, 0, '.'))),
      state('#', "..", "..")
    )

  test("fill hors bornes → OutOfBounds"):
    assertEquals(
      run(List(Command.Canvas(2, 2), Command.Fill(2, 0, 'o'))),
      err(DrawError.OutOfBounds(2, 0))
    )

  // --- setchar / clear ---

  test("setchar change le crayon pour les tracés suivants"):
    assertEquals(
      run(
        List(Command.Canvas(3, 1), Command.SetChar('x'), Command.Point(0, 0))
      ),
      state('x', "x..")
    )

  test("clear vide la grille en conservant les dimensions"):
    assertEquals(
      run(
        List(Command.Canvas(3, 2), Command.Point(0, 0), Command.Clear)
      ),
      state('#', "...", "...")
    )

  // --- render / quit : état inchangé ---

  test("render laisse l'état inchangé"):
    assertEquals(
      run(List(Command.Canvas(2, 1), Command.Render)),
      state('#', "..")
    )

  test("quit laisse l'état inchangé"):
    assertEquals(
      run(List(Command.Canvas(2, 1), Command.Quit)),
      state('#', "..")
    )

  // --- exemple avancé de l'énoncé (non-régression, DAT §9) ---

  test("exemple avancé : line + rect + fill"):
    assertEquals(
      run(
        List(
          Command.Canvas(12, 6),
          Command.SetChar('x'),
          Command.Line(11, 1, 11, 4),
          Command.SetChar('#'),
          Command.Rect(2, 1, 6, 4),
          Command.Fill(3, 2, 'o')
        )
      ),
      state(
        '#',
        "............",
        "..######...x",
        "..#oooo#...x",
        "..#oooo#...x",
        "..######...x",
        "............"
      )
    )

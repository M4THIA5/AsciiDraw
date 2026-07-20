package fr.esgi.al.funprog.interpreter

import scala.annotation.tailrec

import org.scalactic.TripleEquals.*

import fr.esgi.al.funprog.model.AppState
import fr.esgi.al.funprog.model.Canvas
import fr.esgi.al.funprog.model.Command
import fr.esgi.al.funprog.model.DrawError

/**
 * Cœur pur : applique une `Command` à l'`AppState` courant et renvoie le nouvel
 * état, ou une `DrawError` sémantique (DAT §5, §7, §8). Aucune exception, aucun
 * effet de bord — tout échec est une valeur `Left`.
 */
object Interpreter:

  /** Caractère d'une case vide (DAT §6). */
  private val Empty: Char = '.'

  def interpret(
      state: AppState,
      command: Command
  ): Either[DrawError, AppState] =
    command match
      case Command.Canvas(w, h)         => canvas(state, w, h)
      case Command.Point(x, y)          => point(state, x, y)
      case Command.Line(x1, y1, x2, y2) => line(state, x1, y1, x2, y2)
      case Command.Rect(x, y, w, h)     => rect(state, x, y, w, h)
      case Command.Fill(x, y, ch)       => fill(state, x, y, ch)
      case Command.SetChar(ch)          => setChar(state, ch)
      case Command.Clear                => clear(state)
      case Command.Render               => Right[DrawError, AppState](state)
      case Command.Quit                 => Right[DrawError, AppState](state)

  // --- commandes de création / configuration ---

  private def canvas(
      state: AppState,
      width: Int,
      height: Int
  ): Either[DrawError, AppState] =
    if width > 0 && height > 0 then
      Right[DrawError, AppState](
        state.copy(canvas = Some(empty(width, height)))
      )
    else Left[DrawError, AppState](DrawError.InvalidDimensions(width, height))

  private def setChar(state: AppState, ch: Char): Either[DrawError, AppState] =
    Right[DrawError, AppState](state.copy(penChar = ch))

  private def clear(state: AppState): Either[DrawError, AppState] =
    withCanvas(state)(cv =>
      Right[DrawError, Canvas](empty(cv.width, cv.height))
    )

  // --- commandes de dessin (canevas requis) ---

  private def point(
      state: AppState,
      x: Int,
      y: Int
  ): Either[DrawError, AppState] =
    withCanvas(state)(cv =>
      if inBounds(cv, x, y) then
        Right[DrawError, Canvas](set(cv, x, y, state.penChar))
      else Left[DrawError, Canvas](DrawError.OutOfBounds(x, y))
    )

  private def line(
      state: AppState,
      x1: Int,
      y1: Int,
      x2: Int,
      y2: Int
  ): Either[DrawError, AppState] =
    withCanvas(state)(cv =>
      lineCells(x1, y1, x2, y2) match
        case Left(error) => Left[DrawError, Canvas](error)
        case Right(cells) =>
          firstOutOfBounds(cv, cells) match
            case Some(oob) =>
              Left[DrawError, Canvas](DrawError.OutOfBounds(oob._1, oob._2))
            case None =>
              Right[DrawError, Canvas](draw(cv, cells, state.penChar))
    )

  private def rect(
      state: AppState,
      x: Int,
      y: Int,
      width: Int,
      height: Int
  ): Either[DrawError, AppState] =
    withCanvas(state)(cv =>
      if width <= 0 || height <= 0 then
        Left[DrawError, Canvas](DrawError.InvalidDimensions(width, height))
      else
        val cells = rectCells(x, y, width, height)
        firstOutOfBounds(cv, cells) match
          case Some(oob) =>
            Left[DrawError, Canvas](DrawError.OutOfBounds(oob._1, oob._2))
          case None => Right[DrawError, Canvas](draw(cv, cells, state.penChar))
    )

  private def fill(
      state: AppState,
      x: Int,
      y: Int,
      ch: Char
  ): Either[DrawError, AppState] =
    withCanvas(state)(cv =>
      if inBounds(cv, x, y) then Right[DrawError, Canvas](flood(cv, x, y, ch))
      else Left[DrawError, Canvas](DrawError.OutOfBounds(x, y))
    )

  // --- géométrie (listes de coordonnées à peindre) ---

  /**
   * Coordonnées d'une ligne horizontale ou verticale (périmètre de base, cf.
   * énoncé niveau 2). Une ligne diagonale est hors périmètre : elle est rejetée
   * par une `ParseError` décrivant la commande.
   */
  private def lineCells(
      x1: Int,
      y1: Int,
      x2: Int,
      y2: Int
  ): Either[DrawError, List[(Int, Int)]] =
    if x1 === x2 then
      Right[DrawError, List[(Int, Int)]](range(y1, y2).map(y => (x1, y)))
    else if y1 === y2 then
      Right[DrawError, List[(Int, Int)]](range(x1, x2).map(x => (x, y1)))
    else
      Left[DrawError, List[(Int, Int)]](
        DrawError.ParseError(
          "line " + x1.toString + " " + y1.toString + " " +
            x2.toString + " " + y2.toString
        )
      )

  /** Contour d'un rectangle (les quatre côtés, sans l'intérieur). */
  private def rectCells(
      x: Int,
      y: Int,
      width: Int,
      height: Int
  ): List[(Int, Int)] =
    val xs = range(x, x + width - 1)
    val ys = range(y, y + height - 1)
    val top = xs.map(cx => (cx, y))
    val bottom = xs.map(cx => (cx, y + height - 1))
    val left = ys.map(cy => (x, cy))
    val right = ys.map(cy => (x + width - 1, cy))
    (top ++ bottom ++ left ++ right).distinct

  /**
   * Plage inclusive croissante entre deux bornes, dans n'importe quel ordre.
   */
  private def range(a: Int, b: Int): List[Int] =
    if a <= b then (a to b).toList else (b to a).toList

  // --- flood fill 4-connexe, récursion terminale ---

  private def flood(cv: Canvas, x: Int, y: Int, ch: Char): Canvas =
    at(cv, x, y) match
      case None => cv
      case Some(target) =>
        if target === ch then cv
        else floodLoop(cv, List((x, y)), Set.empty[(Int, Int)], target, ch)

  @tailrec
  private def floodLoop(
      cv: Canvas,
      frontier: List[(Int, Int)],
      seen: Set[(Int, Int)],
      target: Char,
      ch: Char
  ): Canvas =
    frontier match
      case Nil => cv
      case (x, y) :: rest =>
        val skip = seen.contains((x, y)) ||
          !inBounds(cv, x, y) ||
          at(cv, x, y).exists(c => !(c === target))
        if skip then floodLoop(cv, rest, seen, target, ch)
        else
          val neighbours =
            List((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1))
          floodLoop(
            set(cv, x, y, ch),
            neighbours ++ rest,
            seen + ((x, y)),
            target,
            ch
          )

  // --- primitives sur le canevas ---

  private def empty(width: Int, height: Int): Canvas =
    Canvas(width, height, Vector.fill(height)(Vector.fill(width)(Empty)))

  private def inBounds(cv: Canvas, x: Int, y: Int): Boolean =
    x >= 0 && x < cv.width && y >= 0 && y < cv.height

  private def firstOutOfBounds(
      cv: Canvas,
      cells: List[(Int, Int)]
  ): Option[(Int, Int)] =
    cells.find(cell => !inBounds(cv, cell._1, cell._2))

  /** Lecture indexée sûre : `None` hors bornes (pas de `Seq.apply` partiel). */
  private def at(cv: Canvas, x: Int, y: Int): Option[Char] =
    cv.cells.lift(y).flatMap(row => row.lift(x))

  /**
   * Pose `ch` en `(x, y)` en reconstruisant la ligne et la grille (immuable,
   * sans `Seq.updated`, banni par WartRemover).
   */
  private def set(cv: Canvas, x: Int, y: Int, ch: Char): Canvas =
    val cells = cv.cells.zipWithIndex.map { case (row, ry) =>
      if ry === y then setInRow(row, x, ch) else row
    }
    cv.copy(cells = cells)

  private def setInRow(row: Vector[Char], x: Int, ch: Char): Vector[Char] =
    row.zipWithIndex.map { case (c, cx) =>
      if cx === x then ch else c
    }

  private def draw(cv: Canvas, cells: List[(Int, Int)], ch: Char): Canvas =
    cells.foldLeft(cv)((acc, cell) => set(acc, cell._1, cell._2, ch))

  /**
   * Applique `f` au canevas courant, ou échoue en `NoCanvas` s'il est absent.
   */
  private def withCanvas(state: AppState)(
      f: Canvas => Either[DrawError, Canvas]
  ): Either[DrawError, AppState] =
    state.canvas match
      case None     => Left[DrawError, AppState](DrawError.NoCanvas)
      case Some(cv) => f(cv).map(c => state.copy(canvas = Some(c)))

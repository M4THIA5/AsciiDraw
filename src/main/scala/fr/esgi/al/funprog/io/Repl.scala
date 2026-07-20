package fr.esgi.al.funprog.io

import scala.annotation.tailrec
import scala.io.StdIn

import fr.esgi.al.funprog.interpreter.Interpreter
import fr.esgi.al.funprog.model.AppState
import fr.esgi.al.funprog.model.Command
import fr.esgi.al.funprog.model.DrawError
import fr.esgi.al.funprog.parser.CommandParser
import fr.esgi.al.funprog.render.Renderer

/**
 * Coquille I/O : lit les lignes, enchaîne `parse → interpret`, imprime les
 * rendus et les erreurs, termine sur `quit`/`exit`/EOF (DAT §7, ADR-0007,
 * ADR-0008). Le calcul de l'état suivant est isolé dans `step`, fonction pure
 * et testable ; seuls les pilotes `fromStdin`/`fromLines` portent les effets.
 */
object Repl:

  /**
   * Résultat pur d'une ligne : état suivant, ligne éventuelle à écrire sur la
   * sortie standard (rendu) et/ou l'erreur standard (message), et demande
   * d'arrêt (`quit`/`exit`).
   */
  final case class StepResult(
      next: AppState,
      stdout: Option[String],
      stderr: Option[String],
      stop: Boolean
  )

  /**
   * Transition pure d'une ligne : aucune I/O, seulement des données. Une ligne
   * vide est un no-op ; une erreur (syntaxe ou sémantique) conserve l'état et
   * décrit un message ; `render` décrit la grille à afficher ; `quit`/`exit`
   * demande l'arrêt.
   */
  def step(state: AppState, line: String): StepResult =
    if line.trim.isEmpty then StepResult(state, None, None, stop = false)
    else
      CommandParser.parse(line) match
        case Left(error) =>
          StepResult(state, None, Some(error.message), stop = false)
        case Right(Command.Quit) =>
          StepResult(state, None, None, stop = true)
        case Right(command) =>
          Interpreter.interpret(state, command) match
            case Left(error) =>
              StepResult(state, None, Some(error.message), stop = false)
            case Right(next) => rendered(command, next)

  /** Sortie d'une commande réussie : la grille pour `render`, rien sinon. */
  private def rendered(command: Command, next: AppState): StepResult =
    command match
      case Command.Render =>
        next.canvas match
          case Some(canvas) =>
            StepResult(next, Some(Renderer.render(canvas)), None, stop = false)
          case None =>
            StepResult(
              next,
              None,
              Some(DrawError.NoCanvas.message),
              stop = false
            )
      case _ => StepResult(next, None, None, stop = false)

  /** Écrit les sorties d'un `StepResult` (effet de bord, côté coquille). */
  private def emit(result: StepResult): Unit =
    result.stdout.foreach(text => Console.out.println(text))
    result.stderr.foreach(text => Console.err.println(text))

  /**
   * Mode interactif : lecture récursive terminale de `stdin` jusqu'à EOF/quit.
   */
  @tailrec
  def fromStdin(state: AppState): Unit =
    Option(StdIn.readLine()) match
      case None => ()
      case Some(line) =>
        val result = step(state, line)
        emit(result)
        if result.stop then () else fromStdin(result.next)

  /** Mode script : plie les lignes déjà connues, arrêt sur `quit`. */
  @tailrec
  def fromLines(lines: List[String], state: AppState): Unit =
    lines match
      case Nil => ()
      case line :: rest =>
        val result = step(state, line)
        emit(result)
        if result.stop then () else fromLines(rest, result.next)

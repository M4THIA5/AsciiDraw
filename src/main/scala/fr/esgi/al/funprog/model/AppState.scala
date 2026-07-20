package fr.esgi.al.funprog.model

/**
 * État courant du programme : canevas optionnel (absent tant qu'aucun `canvas`
 * n'a été créé) et caractère de crayon courant modifié par `setchar` (DAT
 * §5.2).
 */
final case class AppState(canvas: Option[Canvas], penChar: Char)

object AppState:
  /** État de départ : aucun canevas, crayon `#` par défaut (DAT §6). */
  val initial: AppState = AppState(None, '#')

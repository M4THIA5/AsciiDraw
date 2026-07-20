package fr.esgi.al.funprog.model

/**
 * État courant du programme : canevas optionnel (absent tant qu'aucun `canvas`
 * n'a été créé) et caractère de crayon courant modifié par `setchar` (DAT
 * §5.2).
 */
final case class AppState(canvas: Option[Canvas], penChar: Char)

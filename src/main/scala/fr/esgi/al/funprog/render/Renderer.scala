package fr.esgi.al.funprog.render

import fr.esgi.al.funprog.model.Canvas

/**
 * Cœur pur : projette un `Canvas` en chaîne affichable (DAT §4, §5.2). Chaque
 * ligne `cells(y)` devient une chaîne de caractères ; les lignes sont jointes
 * par un retour à la ligne, sans retour final (ajouté par la coquille I/O).
 */
object Renderer:

  def render(canvas: Canvas): String =
    canvas.cells.map(row => row.mkString).mkString("\n")

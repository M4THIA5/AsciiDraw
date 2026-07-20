package fr.esgi.al.funprog.model

/**
 * Grille immuable de caractères. Convention d'accès : `cells(y)(x)` — ligne
 * `y`, colonne `x` (DAT §5.2, §6, ADR-0004).
 */
final case class Canvas(width: Int, height: Int, cells: Vector[Vector[Char]])

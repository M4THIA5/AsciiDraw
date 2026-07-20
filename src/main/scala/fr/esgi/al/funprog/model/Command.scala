package fr.esgi.al.funprog.model

/** Commande de dessin issue de l'analyse d'une ligne d'entrée (DAT §5.1). */
sealed trait Command

object Command:
  final case class Canvas(width: Int, height: Int) extends Command
  final case class Point(x: Int, y: Int) extends Command
  final case class Line(x1: Int, y1: Int, x2: Int, y2: Int) extends Command
  final case class Rect(x: Int, y: Int, width: Int, height: Int) extends Command
  final case class Fill(x: Int, y: Int, char: Char) extends Command
  case object Clear extends Command
  final case class SetChar(char: Char) extends Command
  case object Render extends Command
  case object Quit extends Command

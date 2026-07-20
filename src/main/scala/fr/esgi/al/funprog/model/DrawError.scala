package fr.esgi.al.funprog.model

/**
 * Hiérarchie scellée des échecs attendus, transportée par `Either[DrawError,
 * A]` dans tout le cœur pur (DAT §5.3, §8, ADR-0005). Chaque cas porte un
 * `message` lisible affiché par la coquille sans interrompre la session.
 */
sealed trait DrawError:
  def message: String

object DrawError:
  case object NoCanvas extends DrawError:
    override val message: String = "aucun canevas n'a été créé"

  final case class UnknownCommand(name: String) extends DrawError:
    override def message: String = "commande inconnue : " + name

  final case class InvalidArgCount(cmd: String) extends DrawError:
    override def message: String = "nombre d'arguments invalide pour " + cmd

  final case class OutOfBounds(x: Int, y: Int) extends DrawError:
    override def message: String =
      "coordonnées hors du canevas : (" + x.toString + ", " + y.toString + ")"

  final case class InvalidDimensions(w: Int, h: Int) extends DrawError:
    override def message: String =
      "dimensions invalides : " + w.toString + "x" + h.toString

  final case class ParseError(line: String) extends DrawError:
    override def message: String = "ligne invalide : " + line

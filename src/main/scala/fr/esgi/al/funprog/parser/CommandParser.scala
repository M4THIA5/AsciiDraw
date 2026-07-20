package fr.esgi.al.funprog.parser

import fr.esgi.al.funprog.model.Command
import fr.esgi.al.funprog.model.DrawError

/**
 * Analyse une ligne d'entrée en `Command` typée, ou en `DrawError` si la forme
 * est invalide (DAT §5.1, §5.3, ADR-0006). Parser total : aucune exception,
 * découpage manuel sur les espaces puis pattern matching sur la liste de tokens
 * (pas de regex de validation).
 */
object CommandParser:

  def parse(line: String): Either[DrawError, Command] =
    tokenize(line) match
      case Nil             => fail(DrawError.ParseError(line))
      case keyword :: args => parseCommand(line, keyword, args)

  /** Découpe sur l'espace en filtrant les vides — pas de regex (ADR-0006). */
  private def tokenize(line: String): List[String] =
    line.trim.split(' ').toList.filterNot(_.isEmpty)

  private def parseCommand(
      line: String,
      keyword: String,
      args: List[String]
  ): Either[DrawError, Command] =
    keyword match
      case "canvas"  => parseCanvas(line, args)
      case "point"   => parsePoint(line, args)
      case "line"    => parseLine(line, args)
      case "rect"    => parseRect(line, args)
      case "fill"    => parseFill(line, args)
      case "setchar" => parseSetChar(line, args)
      case "clear"   => parseNoArg(keyword, args, Command.Clear)
      case "render"  => parseNoArg(keyword, args, Command.Render)
      case "quit"    => parseNoArg(keyword, args, Command.Quit)
      case "exit"    => parseNoArg(keyword, args, Command.Quit)
      case other     => fail(DrawError.UnknownCommand(other))

  private def parseCanvas(
      line: String,
      args: List[String]
  ): Either[DrawError, Command] =
    args match
      case w :: h :: Nil =>
        for
          wi <- toInt(line, w)
          hi <- toInt(line, h)
        yield Command.Canvas(wi, hi)
      case _ => fail(DrawError.InvalidArgCount("canvas"))

  private def parsePoint(
      line: String,
      args: List[String]
  ): Either[DrawError, Command] =
    args match
      case x :: y :: Nil =>
        for
          xi <- toInt(line, x)
          yi <- toInt(line, y)
        yield Command.Point(xi, yi)
      case _ => fail(DrawError.InvalidArgCount("point"))

  private def parseLine(
      line: String,
      args: List[String]
  ): Either[DrawError, Command] =
    args match
      case x1 :: y1 :: x2 :: y2 :: Nil =>
        for
          a <- toInt(line, x1)
          b <- toInt(line, y1)
          c <- toInt(line, x2)
          d <- toInt(line, y2)
        yield Command.Line(a, b, c, d)
      case _ => fail(DrawError.InvalidArgCount("line"))

  private def parseRect(
      line: String,
      args: List[String]
  ): Either[DrawError, Command] =
    args match
      case x :: y :: w :: h :: Nil =>
        for
          xi <- toInt(line, x)
          yi <- toInt(line, y)
          wi <- toInt(line, w)
          hi <- toInt(line, h)
        yield Command.Rect(xi, yi, wi, hi)
      case _ => fail(DrawError.InvalidArgCount("rect"))

  private def parseFill(
      line: String,
      args: List[String]
  ): Either[DrawError, Command] =
    args match
      case x :: y :: c :: Nil =>
        for
          xi <- toInt(line, x)
          yi <- toInt(line, y)
          ch <- singleChar(line, c)
        yield Command.Fill(xi, yi, ch)
      case _ => fail(DrawError.InvalidArgCount("fill"))

  private def parseSetChar(
      line: String,
      args: List[String]
  ): Either[DrawError, Command] =
    args match
      case c :: Nil => singleChar(line, c).map(ch => Command.SetChar(ch))
      case _        => fail(DrawError.InvalidArgCount("setchar"))

  private def parseNoArg(
      keyword: String,
      args: List[String],
      command: Command
  ): Either[DrawError, Command] =
    args match
      case Nil => Right[DrawError, Command](command)
      case _   => fail(DrawError.InvalidArgCount(keyword))

  /** Conversion numérique sans exception : format invalide → `ParseError`. */
  private def toInt(line: String, token: String): Either[DrawError, Int] =
    token.toIntOption.toRight(DrawError.ParseError(line))

  /** Un argument caractère doit tenir en un seul caractère. */
  private def singleChar(line: String, token: String): Either[DrawError, Char] =
    token.length match
      case 1 => Right[DrawError, Char](token.charAt(0))
      case _ => Left[DrawError, Char](DrawError.ParseError(line))

  /** Construit un `Left` typé — évite l'inférence `Nothing` (WartRemover). */
  private def fail(error: DrawError): Either[DrawError, Command] =
    Left[DrawError, Command](error)

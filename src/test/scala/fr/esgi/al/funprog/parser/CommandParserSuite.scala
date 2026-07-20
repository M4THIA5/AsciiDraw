package fr.esgi.al.funprog.parser

import fr.esgi.al.funprog.model.Command
import fr.esgi.al.funprog.model.DrawError

class CommandParserSuite extends munit.FunSuite:

  private def ok(command: Command): Either[DrawError, Command] =
    Right[DrawError, Command](command)

  private def err(error: DrawError): Either[DrawError, Command] =
    Left[DrawError, Command](error)

  // --- Commandes bien formées → bon Command (DAT §9) ---

  test("canvas bien formé"):
    assertEquals(CommandParser.parse("canvas 20 8"), ok(Command.Canvas(20, 8)))

  test("point bien formé"):
    assertEquals(CommandParser.parse("point 2 3"), ok(Command.Point(2, 3)))

  test("line bien formée"):
    assertEquals(
      CommandParser.parse("line 1 1 10 1"),
      ok(Command.Line(1, 1, 10, 1))
    )

  test("rect bien formé"):
    assertEquals(
      CommandParser.parse("rect 5 2 6 3"),
      ok(Command.Rect(5, 2, 6, 3))
    )

  test("fill bien formé"):
    assertEquals(CommandParser.parse("fill 3 2 o"), ok(Command.Fill(3, 2, 'o')))

  test("clear bien formé"):
    assertEquals(CommandParser.parse("clear"), ok(Command.Clear))

  test("setchar bien formé"):
    assertEquals(CommandParser.parse("setchar x"), ok(Command.SetChar('x')))

  test("render bien formé"):
    assertEquals(CommandParser.parse("render"), ok(Command.Render))

  test("quit bien formé"):
    assertEquals(CommandParser.parse("quit"), ok(Command.Quit))

  test("exit est un alias de quit"):
    assertEquals(CommandParser.parse("exit"), ok(Command.Quit))

  test("nombres négatifs acceptés (validation sémantique ailleurs)"):
    assertEquals(
      CommandParser.parse("canvas -1 -2"),
      ok(Command.Canvas(-1, -2))
    )

  test("espaces superflus tolérés (trim + découpage)"):
    assertEquals(
      CommandParser.parse("   point    2   3   "),
      ok(Command.Point(2, 3))
    )

  // --- Entrées malformées → bon DrawError (DAT §9) ---

  test("ligne vide → ParseError"):
    assertEquals(CommandParser.parse("   "), err(DrawError.ParseError("   ")))

  test("mot-clé inconnu → UnknownCommand"):
    assertEquals(
      CommandParser.parse("foobar 1 2"),
      err(DrawError.UnknownCommand("foobar"))
    )

  test("canvas trop peu d'arguments → InvalidArgCount"):
    assertEquals(
      CommandParser.parse("canvas 1"),
      err(DrawError.InvalidArgCount("canvas"))
    )

  test("point trop d'arguments → InvalidArgCount"):
    assertEquals(
      CommandParser.parse("point 1 2 3"),
      err(DrawError.InvalidArgCount("point"))
    )

  test("canvas arguments non numériques → ParseError"):
    assertEquals(
      CommandParser.parse("canvas a b"),
      err(DrawError.ParseError("canvas a b"))
    )

  test("point second argument non numérique → ParseError"):
    assertEquals(
      CommandParser.parse("point 1 x"),
      err(DrawError.ParseError("point 1 x"))
    )

  test("line arité incorrecte → InvalidArgCount"):
    assertEquals(
      CommandParser.parse("line 1 1 1"),
      err(DrawError.InvalidArgCount("line"))
    )

  test("rect argument non numérique → ParseError"):
    assertEquals(
      CommandParser.parse("rect 1 1 3 y"),
      err(DrawError.ParseError("rect 1 1 3 y"))
    )

  test("fill arité incorrecte → InvalidArgCount"):
    assertEquals(
      CommandParser.parse("fill 1 2"),
      err(DrawError.InvalidArgCount("fill"))
    )

  test("fill caractère multi-lettres → ParseError"):
    assertEquals(
      CommandParser.parse("fill 1 2 oo"),
      err(DrawError.ParseError("fill 1 2 oo"))
    )

  test("fill coordonnée non numérique → ParseError"):
    assertEquals(
      CommandParser.parse("fill x 2 o"),
      err(DrawError.ParseError("fill x 2 o"))
    )

  test("setchar sans argument → InvalidArgCount"):
    assertEquals(
      CommandParser.parse("setchar"),
      err(DrawError.InvalidArgCount("setchar"))
    )

  test("setchar caractère multi-lettres → ParseError"):
    assertEquals(
      CommandParser.parse("setchar ab"),
      err(DrawError.ParseError("setchar ab"))
    )

  test("render avec argument superflu → InvalidArgCount"):
    assertEquals(
      CommandParser.parse("render now"),
      err(DrawError.InvalidArgCount("render"))
    )

  test("clear avec argument superflu → InvalidArgCount"):
    assertEquals(
      CommandParser.parse("clear all"),
      err(DrawError.InvalidArgCount("clear"))
    )

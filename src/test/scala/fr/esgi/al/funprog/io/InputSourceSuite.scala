package fr.esgi.al.funprog.io

import better.files.File

class InputSourceSuite extends munit.FunSuite:

  test("fromFile : lit les lignes d'un fichier existant (retour final ignoré)"):
    val file = File.newTemporaryFile("asciidraw", ".txt")
    val _ = file.write("canvas 2 2\nrender\n")
    val result = InputSource.fromFile(file.pathAsString)
    val _ = file.delete(swallowIOExceptions = true)
    val expected: Either[String, List[String]] =
      Right[String, List[String]](List("canvas 2 2", "render"))
    assertEquals(result, expected)

  test("fromFile : chemin inexistant → Left(message)"):
    val result = InputSource.fromFile("/nope/does-not-exist-4b1c9.txt")
    assert(result.isLeft)

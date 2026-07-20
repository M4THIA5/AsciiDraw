package fr.esgi.al.funprog.render

import fr.esgi.al.funprog.model.Canvas

class RendererSuite extends munit.FunSuite:

  /** Construit un `Canvas` `cells(y)(x)` à partir de lignes textuelles. */
  private def canvas(rows: String*): Canvas =
    val cells = rows.toVector.map(_.toVector)
    val width = rows.headOption.map(_.length).getOrElse(0)
    Canvas(width, cells.length, cells)

  test("grille vide : lignes de points jointes par retour ligne"):
    assertEquals(
      Renderer.render(canvas(".....", ".....", ".....")),
      ".....\n.....\n....."
    )

  test("tracé simple : un point posé"):
    assertEquals(
      Renderer.render(canvas("..........", ".*........", "..........")),
      "..........\n.*........\n.........."
    )

  test("grille d'une seule ligne : aucun retour ligne"):
    assertEquals(Renderer.render(canvas(".#.")), ".#.")

  test("exemple avancé de l'énoncé (non-régression, DAT §9)"):
    assertEquals(
      Renderer.render(
        canvas(
          "............",
          "..######...x",
          "..#oooo#...x",
          "..#oooo#...x",
          "..######...x",
          "............"
        )
      ),
      "............\n" +
        "..######...x\n" +
        "..#oooo#...x\n" +
        "..#oooo#...x\n" +
        "..######...x\n" +
        "............"
    )

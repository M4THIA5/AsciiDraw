package fr.esgi.al.funprog.io

import scala.util.Try

import better.files.File

/**
 * Source d'entrée en mode script : lit les lignes d'un fichier via better-files
 * (ADR-0008). Effet confiné à la coquille — un fichier absent ou illisible
 * devient une valeur `Left(message)` (pas de `throw`), traitée en erreur fatale
 * par `Main` (DAT §8). La lecture de `stdin` reste dans [[Repl.fromStdin]].
 */
object InputSource:

  def fromFile(path: String): Either[String, List[String]] =
    Try(read(File(path))).toEither.left.map(_ =>
      "fichier introuvable ou illisible : " + path
    )

  /**
   * Contenu du fichier découpé en lignes ; un unique retour final est ignoré.
   */
  private def read(file: File): List[String] =
    val content = file.contentAsString
    val body = if content.endsWith("\n") then content.dropRight(1) else content
    body.split('\n').toList

package fr.esgi.al.funprog

import fr.esgi.al.funprog.io.InputSource
import fr.esgi.al.funprog.io.Repl
import fr.esgi.al.funprog.model.AppState

/**
 * Point d'entrée : choisit la source d'entrée puis lance la boucle de lecture
 * (DAT §7, ADR-0008). Un chemin passé en argument déclenche le mode script
 * (lecture du fichier via better-files) ; sans argument, le mode interactif lit
 * `stdin`. Un échec fatal (fichier introuvable/illisible) est signalé sur la
 * sortie d'erreur et provoque un `sys.exit(1)` à la frontière — jamais de
 * `throw` remontant du cœur (DAT §8).
 */
@main
def Main(args: String*): Unit =
  args.headOption match
    case None => Repl.fromStdin(AppState.initial)
    case Some(path) =>
      InputSource.fromFile(path) match
        case Left(message) =>
          Console.err.println("Erreur: " + message)
          sys.exit(1)
        case Right(lines) => Repl.fromLines(lines, AppState.initial)

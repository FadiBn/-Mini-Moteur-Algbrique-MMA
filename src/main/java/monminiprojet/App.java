package monminiprojet;

/**
 * Classe principale du Mini Moteur Algébrique.
 */
public class App {
  /**
   * Point d'entrée de l'application.
   *
   * @param args arguments de ligne de commande
   */
  public static void main(String[] args) {
    System.out.println("Mini Moteur Algébrique");

    if (args.length == 0) {
      System.out.println("Usage: java -jar app.jar <fichier>");
      return;
    }

    System.out.println("Fichier: " + args[0]);
  }
}
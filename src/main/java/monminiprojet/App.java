package monminiprojet;

import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import monminiprojet.executor.QueryExecutor;
import monminiprojet.model.Table;
import monminiprojet.parser.AlgParser;
import monminiprojet.parser.CsvParser;
import monminiprojet.parser.JsonParser;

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
    if (args.length == 0) {
      System.out.println("Usage: java -jar app.jar <fichier.json|fichier.alg>");
      System.exit(1);
    }

    String filename = args[0];

    try {
      if (filename.endsWith(".json")) {
        executeJsonQuery(filename);
      } else if (filename.endsWith(".alg")) {
        translateAlgToJson(filename);
      } else {
        System.out.println("Format de fichier non supporté: " + filename);
        System.exit(1);
      }
    } catch (Exception e) {
      System.err.println("Erreur: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
    }
  }

  /**
   * Exécute une requête JSON.
   *
   * @param jsonFilename nom du fichier JSON
   * @throws IOException si erreur de lecture/écriture
   */
  private static void executeJsonQuery(String jsonFilename) throws IOException {
    // 1. Lire le fichier JSON
    JsonObject json = JsonParser.readJson(jsonFilename);

    // 2. Extraire les tables et le plan
    Map<String, String> tableFiles = JsonParser.parseTables(json);
    JsonObject plan = JsonParser.parsePlan(json);

    // 3. Charger toutes les tables CSV en mémoire
    Map<String, Table> loadedTables = new HashMap<>();
    for (Map.Entry<String, String> entry : tableFiles.entrySet()) {
      String tableName = entry.getKey();
      String csvFile = entry.getValue();
      Table table = CsvParser.readCsv(csvFile);
      loadedTables.put(tableName, table);
    }

    // 4. Créer l'exécuteur et exécuter le plan
    QueryExecutor executor = new QueryExecutor(loadedTables);
    Table result = executor.execute(plan);

    // 5. Créer le répertoire results s'il n'existe pas
    File resultsDir = new File("results");
    if (!resultsDir.exists()) {
      resultsDir.mkdir();
    }

    // 6. Écrire le résultat dans results/output.csv
    String outputFile = "results/output.csv";
    CsvParser.writeCsv(outputFile, result);

    System.out.println("Résultat écrit dans " + outputFile);
  }

  /**
   * Traduit un fichier .alg en .json.
   *
   * @param algFilename nom du fichier .alg
   * @throws IOException si erreur de lecture/écriture
   */
  private static void translateAlgToJson(String algFilename) throws IOException {
    String jsonFilename = AlgParser.translateToJson(algFilename);
    System.out.println("Traduction en " + jsonFilename);
  }
}
package monminiprojet.parser;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Parser pour lire les requêtes JSON.
 */
public class JsonParser {

  /**
   * Lit un fichier JSON et retourne un JsonObject.
   *
   * @param filename chemin du fichier JSON
   * @return JsonObject contenant la requête
   * @throws IOException si erreur de lecture
   */
  public static JsonObject readJson(String filename) throws IOException {
    Gson gson = new Gson();
    try (FileReader reader = new FileReader(filename)) {
      return gson.fromJson(reader, JsonObject.class);
    }
  }

  /**
   * Extrait les tables du JSON.
   *
   * @param json objet JSON de la requête
   * @return Map associant nom de table → fichier CSV
   */
  public static Map<String, String> parseTables(JsonObject json) {
    Map<String, String> tables = new HashMap<>();
    
    if (!json.has("tables")) {
      throw new IllegalArgumentException("Clé 'tables' absente du JSON");
    }
    
    JsonObject tablesObj = json.getAsJsonObject("tables");
    
    for (String tableName : tablesObj.keySet()) {
      String csvFile = tablesObj.get(tableName).getAsString();
      tables.put(tableName, csvFile);
    }
    
    return tables;
  }

  /**
   * Extrait le plan d'exécution du JSON.
   *
   * @param json objet JSON de la requête
   * @return JsonObject représentant le plan
   */
  public static JsonObject parsePlan(JsonObject json) {
    if (!json.has("plan")) {
      throw new IllegalArgumentException("Clé 'plan' absente du JSON");
    }
    
    return json.getAsJsonObject("plan");
  }
}
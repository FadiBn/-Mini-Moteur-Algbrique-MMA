package monminiprojet.parser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parser pour traduire les fichiers .alg en JSON.
 */
public class AlgParser {

  /**
   * Traduit un fichier .alg en fichier .json.
   *
   * @param algFilename nom du fichier .alg
   * @return nom du fichier JSON créé
   * @throws IOException si erreur de lecture/écriture
   */
  public static String translateToJson(String algFilename) throws IOException {
    // Lire le fichier .alg
    List<String> lines = readAlgFile(algFilename);

    // Parser les tables et les opérations
    Map<String, String> tables = new HashMap<>();
    List<String> operations = new ArrayList<>();
    String lastVariable = null;

    for (String line : lines) {
      line = line.trim();
      if (line.isEmpty()) {
        continue;
      }

      if (line.contains(":") && !line.contains("=")) {
        // Déclaration de table : users: users.csv
        String[] parts = line.split(":");
        tables.put(parts[0].trim(), parts[1].trim());
      } else if (line.contains("=")) {
        // Opération : R1 = SELECT users age < 25
        operations.add(line);
        String[] parts = line.split("=", 2);
        lastVariable = parts[0].trim();
      }
    }

    // Construire l'arbre d'exécution
    Map<String, JsonObject> variables = new HashMap<>();
    JsonObject finalPlan = null;

    for (String operation : operations) {
      String[] parts = operation.split("=", 2);
      String variable = parts[0].trim();
      String expression = parts[1].trim();

      JsonObject plan = parseExpression(expression, variables, tables);
      variables.put(variable, plan);

      if (variable.equals(lastVariable)) {
        finalPlan = plan;
      }
    }

    // Créer le JSON final
    JsonObject result = new JsonObject();

    // Ajouter les tables
    JsonObject tablesObj = new JsonObject();
    for (Map.Entry<String, String> entry : tables.entrySet()) {
      tablesObj.addProperty(entry.getKey(), entry.getValue());
    }
    result.add("tables", tablesObj);

    // Ajouter le plan
    result.add("plan", finalPlan);

    // Écrire le fichier JSON
    String jsonFilename = algFilename.replace(".alg", ".json");
    writeJsonFile(jsonFilename, result);

    return jsonFilename;
  }

  /**
   * Lit un fichier .alg et retourne les lignes.
   *
   * @param filename nom du fichier
   * @return liste des lignes
   * @throws IOException si erreur de lecture
   */
  private static List<String> readAlgFile(String filename) throws IOException {
    List<String> lines = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
      String line;
      while ((line = br.readLine()) != null) {
        lines.add(line);
      }
    }
    return lines;
  }

  /**
   * Parse une expression algébrique.
   *
   * @param expression expression à parser
   * @param variables variables déjà définies
   * @param tables tables disponibles
   * @return JsonObject représentant l'expression
   */
  private static JsonObject parseExpression(String expression, 
      Map<String, JsonObject> variables, Map<String, String> tables) {
    String[] tokens = expression.split("\\s+");
    String operator = tokens[0];

    JsonObject plan = new JsonObject();

    switch (operator) {
      case "SCAN" -> {
        plan.addProperty("type", "SCAN");
        plan.addProperty("table", tokens[1]);
      }
      case "SELECT" -> {
        plan.addProperty("type", "SELECT");
        // Construire le prédicat : age < 25
        StringBuilder predicate = new StringBuilder();
        for (int i = 2; i < tokens.length; i++) {
          if (i > 2) {
            predicate.append(" ");
          }
          // Retirer les guillemets simples ET doubles
          String token = tokens[i].replace("'", "").replace("\"", "");
          predicate.append(token);
        }
        plan.addProperty("predicate", predicate.toString());
        
        // Input : soit une variable, soit une table
        String inputName = tokens[1];
        if (variables.containsKey(inputName)) {
          plan.add("input", variables.get(inputName));
        } else if (tables.containsKey(inputName)) {
          JsonObject scanInput = new JsonObject();
          scanInput.addProperty("type", "SCAN");
          scanInput.addProperty("table", inputName);
          plan.add("input", scanInput);
        }
      }
      case "PROJ" -> {
        plan.addProperty("type", "PROJECT");
        
        // Input : variable ou table
        String inputName = tokens[1];
        
        // Colonnes : tout ce qui suit
        JsonArray columns = new JsonArray();
        for (int i = 2; i < tokens.length; i++) {
          columns.add(tokens[i]);
        }
        plan.add("columns", columns);
        
        if (variables.containsKey(inputName)) {
          plan.add("input", variables.get(inputName));
        } else if (tables.containsKey(inputName)) {
          JsonObject scanInput = new JsonObject();
          scanInput.addProperty("type", "SCAN");
          scanInput.addProperty("table", inputName);
          plan.add("input", scanInput);
        }
      }
      case "JOIN" -> {
        plan.addProperty("type", "JOIN");
        
        // JOIN R1 orders id user_id
        final String leftName = tokens[1];
        final String rightName = tokens[2];
        final String onLeft = tokens[3];
        final String onRight = tokens[4];
        
        // Left input
        if (variables.containsKey(leftName)) {
          plan.add("left", variables.get(leftName));
        } else if (tables.containsKey(leftName)) {
          JsonObject scanLeft = new JsonObject();
          scanLeft.addProperty("type", "SCAN");
          scanLeft.addProperty("table", leftName);
          plan.add("left", scanLeft);
        }
        
        // Right input
        if (variables.containsKey(rightName)) {
          plan.add("right", variables.get(rightName));
        } else if (tables.containsKey(rightName)) {
          JsonObject scanRight = new JsonObject();
          scanRight.addProperty("type", "SCAN");
          scanRight.addProperty("table", rightName);
          plan.add("right", scanRight);
        }
        
        plan.addProperty("onLeft", onLeft);
        plan.addProperty("onRight", onRight);
      }
      default -> throw new IllegalArgumentException("Opérateur inconnu: " + operator);
    }

    return plan;
  }

  /**
   * Écrit un JsonObject dans un fichier.
   *
   * @param filename nom du fichier
   * @param json objet JSON à écrire
   * @throws IOException si erreur d'écriture
   */
  private static void writeJsonFile(String filename, JsonObject json) throws IOException {
    Gson gson = new GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .create();
    try (FileWriter writer = new FileWriter(filename)) {
      gson.toJson(json, writer);
    }
  }
}
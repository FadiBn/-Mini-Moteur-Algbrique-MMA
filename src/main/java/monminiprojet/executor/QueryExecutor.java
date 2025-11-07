package monminiprojet.executor;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import monminiprojet.model.Table;
import monminiprojet.operators.JoinOperator;
import monminiprojet.operators.ProjectOperator;
import monminiprojet.operators.SelectOperator;

/**
 * Exécuteur de requêtes algébriques.
 */
public class QueryExecutor {

  private final Map<String, Table> loadedTables;

  /**
   * Constructeur.
   *
   * @param tables map des tables chargées (nom → Table)
   */
  public QueryExecutor(Map<String, Table> tables) {
    this.loadedTables = tables;
  }

  /**
   * Évalue récursivement un plan d'exécution.
   *
   * @param planNode nœud du plan (JsonObject)
   * @return Table résultante
   */
  public Table execute(JsonObject planNode) {
    if (!planNode.has("type")) {
      throw new IllegalArgumentException("Nœud sans type dans le plan");
    }
    
    String type = planNode.get("type").getAsString();
    
    return switch (type) {
      case "SCAN" -> executeScan(planNode);
      case "SELECT" -> executeSelect(planNode);
      case "PROJECT" -> executeProject(planNode);
      case "JOIN" -> executeJoin(planNode);
      default -> throw new IllegalArgumentException("Type d'opérateur inconnu: " + type);
    };
  }

  /**
   * Exécute un opérateur SCAN.
   *
   * @param node nœud SCAN
   * @return Table chargée
   */
  private Table executeScan(JsonObject node) {
    if (!node.has("table")) {
      throw new IllegalArgumentException("SCAN sans attribut 'table'");
    }
    
    String tableName = node.get("table").getAsString();
    
    if (!loadedTables.containsKey(tableName)) {
      throw new IllegalArgumentException("Table inconnue: " + tableName);
    }
    
    return loadedTables.get(tableName);
  }

  /**
   * Exécute un opérateur SELECT.
   *
   * @param node nœud SELECT
   * @return Table filtrée
   */
  private Table executeSelect(JsonObject node) {
    if (!node.has("predicate") || !node.has("input")) {
      throw new IllegalArgumentException("SELECT mal formé");
    }
    
    String predicate = node.get("predicate").getAsString();
    JsonObject inputNode = node.getAsJsonObject("input");
    
    Table inputTable = execute(inputNode);
    return SelectOperator.apply(inputTable, predicate);
  }

  /**
   * Exécute un opérateur PROJECT.
   *
   * @param node nœud PROJECT
   * @return Table projetée
   */
  private Table executeProject(JsonObject node) {
    if (!node.has("columns") || !node.has("input")) {
      throw new IllegalArgumentException("PROJECT mal formé");
    }
    
    JsonArray columnsArray = node.getAsJsonArray("columns");
    List<String> columns = new ArrayList<>();
    columnsArray.forEach(col -> columns.add(col.getAsString()));
    
    JsonObject inputNode = node.getAsJsonObject("input");
    
    Table inputTable = execute(inputNode);
    return ProjectOperator.apply(inputTable, columns);
  }

  /**
   * Exécute un opérateur JOIN.
   *
   * @param node nœud JOIN
   * @return Table jointe
   */
  private Table executeJoin(JsonObject node) {
    if (!node.has("left") || !node.has("right") 
        || !node.has("onLeft") || !node.has("onRight")) {
      throw new IllegalArgumentException("JOIN mal formé");
    }
    
    JsonObject leftNode = node.getAsJsonObject("left");
    JsonObject rightNode = node.getAsJsonObject("right");
    String onLeft = node.get("onLeft").getAsString();
    String onRight = node.get("onRight").getAsString();
    
    Table leftTable = execute(leftNode);
    Table rightTable = execute(rightNode);
    
    return JoinOperator.apply(leftTable, rightTable, onLeft, onRight);
  }
}
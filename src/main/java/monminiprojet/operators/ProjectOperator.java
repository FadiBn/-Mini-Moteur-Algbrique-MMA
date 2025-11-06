package monminiprojet.operators;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import monminiprojet.model.Table;

/**
 * Opérateur PROJECT pour sélectionner des colonnes d'une table.
 */
public class ProjectOperator {

  /**
   * Applique une projection sur une table.
   *
   * @param table table d'entrée
   * @param columns colonnes à garder
   * @return nouvelle table avec uniquement les colonnes demandées
   */
  public static Table apply(Table table, List<String> columns) {
    // Vérifier que toutes les colonnes existent
    for (String col : columns) {
      if (!table.getColumns().contains(col)) {
        throw new IllegalArgumentException("Colonne inexistante: " + col);
      }
    }
    
    // Projeter les lignes
    List<Map<String, String>> projectedRows = table.getRows().stream()
        .map(row -> projectRow(row, columns))
        .toList();
    
    return new Table(columns, projectedRows);
  }

  /**
   * Projette une ligne sur les colonnes demandées.
   *
   * @param row ligne originale
   * @param columns colonnes à garder
   * @return nouvelle ligne avec uniquement les colonnes demandées
   */
  private static Map<String, String> projectRow(Map<String, String> row, List<String> columns) {
    Map<String, String> projectedRow = new HashMap<>();
    
    for (String column : columns) {
      projectedRow.put(column, row.get(column));
    }
    
    return projectedRow;
  }
}
package monminiprojet.operators;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import monminiprojet.model.Table;

/**
 * Opérateur SELECT pour filtrer les lignes d'une table.
 */
public class SelectOperator {

  /**
   * Applique un prédicat de sélection sur une table.
   *
   * @param table table d'entrée
   * @param predicate prédicat sous forme de string (ex: "age < 25")
   * @return nouvelle table filtrée
   */
  public static Table apply(Table table, String predicate) {
    Predicate<Map<String, String>> filter = parsePredicate(predicate);
    
    List<Map<String, String>> filteredRows = table.getRows().stream()
        .filter(filter)
        .toList();
    
    return new Table(table.getColumns(), filteredRows);
  }

  /**
   * Parse un prédicat string en Predicate Java.
   *
   * @param predicate string du prédicat (ex: "age < 25")
   * @return Predicate fonctionnel
   */
  private static Predicate<Map<String, String>> parsePredicate(String predicate) {
    String[] parts = predicate.trim().split("\\s+");
    
    if (parts.length != 3) {
      throw new IllegalArgumentException("Prédicat invalide: " + predicate);
    }
    
    String column = parts[0];
    String operator = parts[1];
    String value = parts[2].replace("'", ""); // Enlever les quotes
    
    return row -> {
      String cellValue = row.get(column);
      if (cellValue == null) {
        return false;
      }
      
      return switch (operator) {
        case "=" -> cellValue.equals(value);
        case "<" -> compareValues(cellValue, value) < 0;
        case ">" -> compareValues(cellValue, value) > 0;
        default -> throw new IllegalArgumentException("Opérateur inconnu: " + operator);
      };
    };
  }

  /**
   * Compare deux valeurs (nombres ou chaînes ASCII).
   *
   * @param value1 première valeur
   * @param value2 deuxième valeur
   * @return résultat de la comparaison
   */
  private static int compareValues(String value1, String value2) {
    // Essayer d'abord comme nombres
    try {
      double num1 = Double.parseDouble(value1);
      double num2 = Double.parseDouble(value2);
      return Double.compare(num1, num2);
    } catch (NumberFormatException e) {
      // Si ce ne sont pas des nombres, comparer comme chaînes (ordre ASCII)
      return value1.compareTo(value2);
    }
  }
}
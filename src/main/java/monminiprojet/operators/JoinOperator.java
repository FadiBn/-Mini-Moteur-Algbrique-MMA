package monminiprojet.operators;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import monminiprojet.model.Table;

/**
 * Opérateur JOIN pour joindre deux tables.
 */
public class JoinOperator {

  /**
   * Applique une équi-jointure entre deux tables.
   *
   * @param left table de gauche
   * @param right table de droite
   * @param onLeft colonne de jointure dans la table de gauche
   * @param onRight colonne de jointure dans la table de droite
   * @return nouvelle table résultant de la jointure
   */
  public static Table apply(Table left, Table right, String onLeft, String onRight) {
    // Vérifier que les colonnes de jointure existent
    if (!left.getColumns().contains(onLeft)) {
      throw new IllegalArgumentException("Colonne inexistante dans left: " + onLeft);
    }
    if (!right.getColumns().contains(onRight)) {
      throw new IllegalArgumentException("Colonne inexistante dans right: " + onRight);
    }
    
    // Créer les colonnes résultantes (union des colonnes)
    List<String> resultColumns = new ArrayList<>(left.getColumns());
    for (String col : right.getColumns()) {
      if (!resultColumns.contains(col)) {
        resultColumns.add(col);
      }
    }
    
    // Effectuer la jointure
    List<Map<String, String>> resultRows = left.getRows().stream()
        .flatMap(leftRow -> right.getRows().stream()
            .filter(rightRow -> matchJoinCondition(leftRow, rightRow, onLeft, onRight))
            .map(rightRow -> mergeRows(leftRow, rightRow)))
        .toList();
    
    return new Table(resultColumns, resultRows);
  }

  /**
   * Vérifie si deux lignes correspondent selon la condition de jointure.
   *
   * @param leftRow ligne de gauche
   * @param rightRow ligne de droite
   * @param onLeft colonne de jointure à gauche
   * @param onRight colonne de jointure à droite
   * @return true si les valeurs correspondent
   */
  private static boolean matchJoinCondition(Map<String, String> leftRow, 
      Map<String, String> rightRow, String onLeft, String onRight) {
    String leftValue = leftRow.get(onLeft);
    String rightValue = rightRow.get(onRight);
    return leftValue != null && leftValue.equals(rightValue);
  }

  /**
   * Fusionne deux lignes en une seule.
   *
   * @param leftRow ligne de gauche
   * @param rightRow ligne de droite
   * @return ligne fusionnée
   */
  private static Map<String, String> mergeRows(Map<String, String> leftRow, 
      Map<String, String> rightRow) {
    Map<String, String> mergedRow = new HashMap<>(leftRow);
    mergedRow.putAll(rightRow);
    return mergedRow;
  }
}
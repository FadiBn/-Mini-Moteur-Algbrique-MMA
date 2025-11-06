package monminiprojet.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Représente une table relationnelle avec des colonnes et des lignes.
 */
public class Table {
  private final List<String> columns;
  private final List<Map<String, String>> rows;

  /**
   * Constructeur de Table.
   *
   * @param columns liste des noms de colonnes
   * @param rows liste des lignes (chaque ligne est une Map colonne -> valeur)
   */
  public Table(List<String> columns, List<Map<String, String>> rows) {
    this.columns = new ArrayList<>(columns);
    this.rows = new ArrayList<>(rows);
  }

  /**
   * Retourne les colonnes de la table.
   *
   * @return liste des noms de colonnes
   */
  public List<String> getColumns() {
    return new ArrayList<>(columns);
  }

  /**
   * Retourne les lignes de la table.
   *
   * @return liste des lignes
   */
  public List<Map<String, String>> getRows() {
    return new ArrayList<>(rows);
  }

  /**
   * Retourne le nombre de lignes.
   *
   * @return nombre de lignes
   */
  public int getRowCount() {
    return rows.size();
  }

  /**
   * Retourne le nombre de colonnes.
   *
   * @return nombre de colonnes
   */
  public int getColumnCount() {
    return columns.size();
  }

  /**
   * Vérifie si la table est vide.
   *
   * @return true si la table n'a aucune ligne
   */
  public boolean isEmpty() {
    return rows.isEmpty();
  }

  /**
   * Représentation textuelle de la table.
   *
   * @return string représentant la table
   */
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("Table[");
    sb.append(columns.size()).append(" colonnes, ");
    sb.append(rows.size()).append(" lignes]\n");
    sb.append("Colonnes: ").append(columns).append("\n");
    
    if (!rows.isEmpty()) {
      sb.append("Première ligne: ").append(rows.get(0));
    }
    
    return sb.toString();
  }
}
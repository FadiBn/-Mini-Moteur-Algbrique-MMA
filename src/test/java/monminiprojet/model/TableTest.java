package monminiprojet.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires pour la classe Table.
 */
class TableTest {

  /**
   * Teste la création d'une table vide.
   */
  @Test
  void testTableVide() {
    List<String> columns = Arrays.asList("id", "name");
    List<Map<String, String>> rows = Arrays.asList();
    
    Table table = new Table(columns, rows);
    
    assertEquals(2, table.getColumnCount());
    assertEquals(0, table.getRowCount());
    assertTrue(table.isEmpty());
  }

  /**
   * Teste la création d'une table avec des données.
   */
  @Test
  void testTableAvecDonnees() {
    List<String> columns = Arrays.asList("id", "name", "age");
    
    Map<String, String> row1 = new HashMap<>();
    row1.put("id", "1");
    row1.put("name", "Alice");
    row1.put("age", "22");
    
    Map<String, String> row2 = new HashMap<>();
    row2.put("id", "2");
    row2.put("name", "Bob");
    row2.put("age", "30");
    
    List<Map<String, String>> rows = Arrays.asList(row1, row2);
    
    Table table = new Table(columns, rows);
    
    assertEquals(3, table.getColumnCount());
    assertEquals(2, table.getRowCount());
    assertFalse(table.isEmpty());
    assertEquals(columns, table.getColumns());
  }

  /**
   * Teste que les colonnes sont immutables.
   */
  @Test
  void testImmutabiliteColonnes() {
    List<String> columns = Arrays.asList("id", "name");
    List<Map<String, String>> rows = Arrays.asList();
    
    Table table = new Table(columns, rows);
    List<String> retrievedColumns = table.getColumns();
    
    assertEquals(2, retrievedColumns.size());
    
    // Modifier la liste retournée ne doit pas affecter la table
    retrievedColumns.add("age");
    
    assertEquals(2, table.getColumnCount());
  }
}
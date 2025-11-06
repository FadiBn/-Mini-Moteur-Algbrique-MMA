package monminiprojet.operators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import monminiprojet.model.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires pour les opérateurs SELECT, PROJECT et JOIN.
 */
class OperatorsTest {

  private Table usersTable;
  private Table ordersTable;

  /**
   * Prépare les tables de test.
   */
  @BeforeEach
  void setUp() {
    // Table users: id, name, age
    List<String> userColumns = Arrays.asList("id", "name", "age");
    
    Map<String, String> user1 = new HashMap<>();
    user1.put("id", "1");
    user1.put("name", "Alice");
    user1.put("age", "22");
    
    Map<String, String> user2 = new HashMap<>();
    user2.put("id", "2");
    user2.put("name", "Bob");
    user2.put("age", "30");
    
    Map<String, String> user3 = new HashMap<>();
    user3.put("id", "3");
    user3.put("name", "Charlie");
    user3.put("age", "27");
    
    usersTable = new Table(userColumns, Arrays.asList(user1, user2, user3));
    
    // Table orders: order_id, user_id, amount
    List<String> orderColumns = Arrays.asList("order_id", "user_id", "amount");
    
    Map<String, String> order1 = new HashMap<>();
    order1.put("order_id", "101");
    order1.put("user_id", "1");
    order1.put("amount", "50");
    
    Map<String, String> order2 = new HashMap<>();
    order2.put("order_id", "102");
    order2.put("user_id", "2");
    order2.put("amount", "75");
    
    ordersTable = new Table(orderColumns, Arrays.asList(order1, order2));
  }

  /**
   * Teste SELECT avec opérateur inférieur.
   */
  @Test
  void testSelectLessThan() {
    Table result = SelectOperator.apply(usersTable, "age < 25");
    
    assertEquals(3, result.getColumnCount());
    assertEquals(1, result.getRowCount());
    assertEquals("Alice", result.getRows().get(0).get("name"));
  }

  /**
   * Teste SELECT avec opérateur égal.
   */
  @Test
  void testSelectEquals() {
    Table result = SelectOperator.apply(usersTable, "name = Bob");
    
    assertEquals(1, result.getRowCount());
    assertEquals("Bob", result.getRows().get(0).get("name"));
  }

  /**
   * Teste SELECT avec opérateur supérieur.
   */
  @Test
  void testSelectGreaterThan() {
    Table result = SelectOperator.apply(usersTable, "age > 25");
    
    assertEquals(2, result.getRowCount());
  }

  /**
   * Teste PROJECT avec une colonne.
   */
  @Test
  void testProjectSingleColumn() {
    Table result = ProjectOperator.apply(usersTable, Arrays.asList("name"));
    
    assertEquals(1, result.getColumnCount());
    assertEquals(3, result.getRowCount());
    assertTrue(result.getColumns().contains("name"));
  }

  /**
   * Teste PROJECT avec plusieurs colonnes.
   */
  @Test
  void testProjectMultipleColumns() {
    Table result = ProjectOperator.apply(usersTable, Arrays.asList("id", "name"));
    
    assertEquals(2, result.getColumnCount());
    assertEquals(3, result.getRowCount());
    assertTrue(result.getColumns().contains("id"));
    assertTrue(result.getColumns().contains("name"));
  }

  /**
   * Teste JOIN entre deux tables.
   */
  @Test
  void testJoin() {
    Table result = JoinOperator.apply(usersTable, ordersTable, "id", "user_id");
    
    assertEquals(2, result.getRowCount());
    
    // Vérifier que les colonnes sont fusionnées
    assertTrue(result.getColumns().contains("id"));
    assertTrue(result.getColumns().contains("name"));
    assertTrue(result.getColumns().contains("order_id"));
    assertTrue(result.getColumns().contains("amount"));
  }

  /**
   * Teste la composition SELECT puis PROJECT.
   */
  @Test
  void testSelectThenProject() {
    Table selected = SelectOperator.apply(usersTable, "age < 30");
    Table projected = ProjectOperator.apply(selected, Arrays.asList("name"));
    
    assertEquals(1, projected.getColumnCount());
    assertEquals(2, projected.getRowCount());
  }

  /**
   * Teste la composition PROJECT puis JOIN.
   */
  @Test
  void testProjectThenJoin() {
    Table projected = ProjectOperator.apply(usersTable, Arrays.asList("id", "name"));
    Table joined = JoinOperator.apply(projected, ordersTable, "id", "user_id");
    
    assertEquals(2, joined.getRowCount());
    assertTrue(joined.getColumns().contains("name"));
    assertTrue(joined.getColumns().contains("amount"));
  }
}
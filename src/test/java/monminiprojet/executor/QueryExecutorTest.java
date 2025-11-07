package monminiprojet.executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import monminiprojet.model.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires pour QueryExecutor.
 */
class QueryExecutorTest {

  private Map<String, Table> tables;
  private QueryExecutor executor;

  /**
   * Prépare les données de test.
   */
  @BeforeEach
  void setUp() {
    // Créer la table users
    List<String> userColumns = Arrays.asList("id", "name", "age");
    
    Map<String, String> user1 = new HashMap<>();
    user1.put("id", "1");
    user1.put("name", "Alice");
    user1.put("age", "22");
    
    Map<String, String> user2 = new HashMap<>();
    user2.put("id", "2");
    user2.put("name", "Bob");
    user2.put("age", "30");
    
    Table usersTable = new Table(userColumns, Arrays.asList(user1, user2));
    
    tables = new HashMap<>();
    tables.put("users", usersTable);
    
    executor = new QueryExecutor(tables);
  }

  /**
   * Teste l'exécution d'un SCAN.
   */
  @Test
  void testExecuteScan() {
    String jsonStr = "{\"type\": \"SCAN\", \"table\": \"users\"}";
    JsonObject plan = JsonParser.parseString(jsonStr).getAsJsonObject();
    
    Table result = executor.execute(plan);
    
    assertNotNull(result);
    assertEquals(2, result.getRowCount());
    assertEquals(3, result.getColumnCount());
  }

  /**
   * Teste l'exécution d'un SELECT.
   */
  @Test
  void testExecuteSelect() {
    String jsonStr = "{"
        + "\"type\": \"SELECT\","
        + "\"predicate\": \"age < 25\","
        + "\"input\": {\"type\": \"SCAN\", \"table\": \"users\"}"
        + "}";
    JsonObject plan = JsonParser.parseString(jsonStr).getAsJsonObject();
    
    Table result = executor.execute(plan);
    
    assertEquals(1, result.getRowCount());
    assertEquals("Alice", result.getRows().get(0).get("name"));
  }

  /**
   * Teste l'exécution d'un PROJECT.
   */
  @Test
  void testExecuteProject() {
    String jsonStr = "{"
        + "\"type\": \"PROJECT\","
        + "\"columns\": [\"name\"],"
        + "\"input\": {\"type\": \"SCAN\", \"table\": \"users\"}"
        + "}";
    JsonObject plan = JsonParser.parseString(jsonStr).getAsJsonObject();
    
    Table result = executor.execute(plan);
    
    assertEquals(2, result.getRowCount());
    assertEquals(1, result.getColumnCount());
    assertEquals("name", result.getColumns().get(0));
  }

  /**
   * Teste l'exécution d'une requête composée.
   */
  @Test
  void testExecuteComposedQuery() {
    String jsonStr = "{"
        + "\"type\": \"PROJECT\","
        + "\"columns\": [\"name\"],"
        + "\"input\": {"
        + "  \"type\": \"SELECT\","
        + "  \"predicate\": \"age < 25\","
        + "  \"input\": {\"type\": \"SCAN\", \"table\": \"users\"}"
        + "}"
        + "}";
    JsonObject plan = JsonParser.parseString(jsonStr).getAsJsonObject();
    
    Table result = executor.execute(plan);
    
    assertEquals(1, result.getRowCount());
    assertEquals(1, result.getColumnCount());
    assertEquals("Alice", result.getRows().get(0).get("name"));
  }
}
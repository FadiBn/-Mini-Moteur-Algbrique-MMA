package monminiprojet.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests unitaires pour JsonParser.
 */
class JsonParserTest {

  @TempDir
  Path tempDir;

  private File testJsonFile;

  /**
   * Crée un fichier JSON de test.
   */
  @BeforeEach
  void setUp() throws IOException {
    testJsonFile = tempDir.resolve("test.json").toFile();
    
    try (PrintWriter writer = new PrintWriter(testJsonFile)) {
      writer.println("{");
      writer.println("  \"tables\": {");
      writer.println("    \"users\": \"users.csv\",");
      writer.println("    \"orders\": \"orders.csv\"");
      writer.println("  },");
      writer.println("  \"plan\": {");
      writer.println("    \"type\": \"SELECT\",");
      writer.println("    \"predicate\": \"age < 25\",");
      writer.println("    \"input\": {");
      writer.println("      \"type\": \"SCAN\",");
      writer.println("      \"table\": \"users\"");
      writer.println("    }");
      writer.println("  }");
      writer.println("}");
    }
  }

  /**
   * Teste la lecture d'un fichier JSON.
   */
  @Test
  void testReadJson() throws IOException {
    JsonObject json = JsonParser.readJson(testJsonFile.getAbsolutePath());
    
    assertNotNull(json);
    assertTrue(json.has("tables"));
    assertTrue(json.has("plan"));
  }

  /**
   * Teste l'extraction des tables.
   */
  @Test
  void testParseTables() throws IOException {
    JsonObject json = JsonParser.readJson(testJsonFile.getAbsolutePath());
    Map<String, String> tables = JsonParser.parseTables(json);
    
    assertEquals(2, tables.size());
    assertEquals("users.csv", tables.get("users"));
    assertEquals("orders.csv", tables.get("orders"));
  }

  /**
   * Teste l'extraction du plan.
   */
  @Test
  void testParsePlan() throws IOException {
    JsonObject json = JsonParser.readJson(testJsonFile.getAbsolutePath());
    JsonObject plan = JsonParser.parsePlan(json);
    
    assertNotNull(plan);
    assertEquals("SELECT", plan.get("type").getAsString());
    assertTrue(plan.has("predicate"));
    assertTrue(plan.has("input"));
  }
}
package monminiprojet.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests unitaires pour AlgParser.
 */
class AlgParserTest {

  @TempDir
  Path tempDir;

  /**
   * Teste la traduction d'un fichier .alg simple.
   */
  @Test
  void testTranslateSimpleAlg() throws IOException {
    // Créer un fichier .alg de test
    File algFile = tempDir.resolve("test.alg").toFile();
    try (PrintWriter writer = new PrintWriter(algFile)) {
      writer.println("users: users.csv");
      writer.println("");
      writer.println("R1 = SELECT users age < 25");
      writer.println("R = PROJ R1 name");
    }

    // Traduire
    String jsonFilename = AlgParser.translateToJson(algFile.getAbsolutePath());

    // Vérifier que le fichier JSON a été créé
    File jsonFile = new File(jsonFilename);
    assertTrue(jsonFile.exists());

    // Lire et vérifier le contenu
    JsonObject json = JsonParser.readJson(jsonFilename);
    assertNotNull(json);
    assertTrue(json.has("tables"));
    assertTrue(json.has("plan"));

    // Vérifier le plan
    JsonObject plan = json.getAsJsonObject("plan");
    assertEquals("PROJECT", plan.get("type").getAsString());
  }

  /**
   * Teste la traduction avec JOIN.
   */
  @Test
  void testTranslateWithJoin() throws IOException {
    File algFile = tempDir.resolve("testJoin.alg").toFile();
    try (PrintWriter writer = new PrintWriter(algFile)) {
      writer.println("users: users.csv");
      writer.println("orders: orders.csv");
      writer.println("");
      writer.println("R1 = PROJ users id name");
      writer.println("R2 = JOIN R1 orders id user_id");
      writer.println("R = PROJ R2 name amount");
    }

    String jsonFilename = AlgParser.translateToJson(algFile.getAbsolutePath());
    File jsonFile = new File(jsonFilename);
    assertTrue(jsonFile.exists());

    JsonObject json = JsonParser.readJson(jsonFilename);
    JsonObject plan = json.getAsJsonObject("plan");
    
    assertEquals("PROJECT", plan.get("type").getAsString());
    assertTrue(plan.has("input"));
  }

  /**
   * Teste que les tables sont correctement extraites.
   */
  @Test
  void testTablesExtraction() throws IOException {
    File algFile = tempDir.resolve("testTables.alg").toFile();
    try (PrintWriter writer = new PrintWriter(algFile)) {
      writer.println("users: users.csv");
      writer.println("orders: orders.csv");
      writer.println("");
      writer.println("R = PROJ users name");
    }

    String jsonFilename = AlgParser.translateToJson(algFile.getAbsolutePath());
    JsonObject json = JsonParser.readJson(jsonFilename);
    JsonObject tables = json.getAsJsonObject("tables");
    
    assertEquals(2, tables.size());
    assertEquals("users.csv", tables.get("users").getAsString());
    assertEquals("orders.csv", tables.get("orders").getAsString());
  }

  /**
   * Teste la traduction avec guillemets doubles.
   */
  @Test
  void testTranslateWithDoubleQuotes() throws IOException {
    File algFile = tempDir.resolve("testDoubleQuotes.alg").toFile();
    try (PrintWriter writer = new PrintWriter(algFile)) {
      writer.println("users: users.csv");
      writer.println("");
      writer.println("R1 = SELECT users name = \"Alice\"");
      writer.println("R = PROJ R1 name age");
    }

    String jsonFilename = AlgParser.translateToJson(algFile.getAbsolutePath());
    JsonObject json = JsonParser.readJson(jsonFilename);
    JsonObject plan = json.getAsJsonObject("plan");
    JsonObject input = plan.getAsJsonObject("input");
    
    // Vérifier que le prédicat ne contient pas de guillemets
    String predicate = input.get("predicate").getAsString();
    assertEquals("name = Alice", predicate);
  }

  /**
   * Teste la traduction avec guillemets simples.
   */
  @Test
  void testTranslateWithSingleQuotes() throws IOException {
    File algFile = tempDir.resolve("testSingleQuotes.alg").toFile();
    try (PrintWriter writer = new PrintWriter(algFile)) {
      writer.println("users: users.csv");
      writer.println("");
      writer.println("R1 = SELECT users name = 'Bob'");
      writer.println("R = PROJ R1 name age");
    }

    String jsonFilename = AlgParser.translateToJson(algFile.getAbsolutePath());
    JsonObject json = JsonParser.readJson(jsonFilename);
    JsonObject plan = json.getAsJsonObject("plan");
    JsonObject input = plan.getAsJsonObject("input");
    
    // Vérifier que le prédicat ne contient pas de guillemets
    String predicate = input.get("predicate").getAsString();
    assertEquals("name = Bob", predicate);
  }
}
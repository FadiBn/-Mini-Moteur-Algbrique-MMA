package monminiprojet.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import monminiprojet.model.Table;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests unitaires pour CsvParser.
 */
class CsvParserTest {

  @TempDir
  Path tempDir;

  private File testCsvFile;

  /**
   * Crée un fichier CSV de test avant chaque test.
   */
  @BeforeEach
  void setUp() throws IOException {
    testCsvFile = tempDir.resolve("test.csv").toFile();
    
    try (PrintWriter writer = new PrintWriter(testCsvFile)) {
      writer.println("id,name,age");
      writer.println("1,Alice,22");
      writer.println("2,Bob,30");
      writer.println("3,Charlie,27");
    }
  }

  /**
   * Teste la lecture d'un fichier CSV.
   */
  @Test
  void testReadCsv() throws IOException {
    Table table = CsvParser.readCsv(testCsvFile.getAbsolutePath());

    assertNotNull(table);
    assertEquals(3, table.getColumnCount());
    assertEquals(3, table.getRowCount());
    
    assertTrue(table.getColumns().contains("id"));
    assertTrue(table.getColumns().contains("name"));
    assertTrue(table.getColumns().contains("age"));
  }

  /**
   * Teste l'écriture d'une Table en CSV.
   */
  @Test
  void testWriteCsv() throws IOException {
    Table table = CsvParser.readCsv(testCsvFile.getAbsolutePath());
    
    File outputFile = tempDir.resolve("output.csv").toFile();
    CsvParser.writeCsv(outputFile.getAbsolutePath(), table);

    assertTrue(outputFile.exists());
    
    // Vérifier que le fichier contient les données
    String content = Files.readString(outputFile.toPath());
    assertTrue(content.contains("id,name,age"));
    assertTrue(content.contains("Alice"));
    assertTrue(content.contains("Bob"));
  }

  /**
   * Teste la lecture puis l'écriture (round-trip).
   */
  @Test
  void testReadWriteRoundTrip() throws IOException {
    Table originalTable = CsvParser.readCsv(testCsvFile.getAbsolutePath());
    
    File outputFile = tempDir.resolve("roundtrip.csv").toFile();
    CsvParser.writeCsv(outputFile.getAbsolutePath(), originalTable);
    
    Table reloadedTable = CsvParser.readCsv(outputFile.getAbsolutePath());

    assertEquals(originalTable.getColumnCount(), reloadedTable.getColumnCount());
    assertEquals(originalTable.getRowCount(), reloadedTable.getRowCount());
  }
}
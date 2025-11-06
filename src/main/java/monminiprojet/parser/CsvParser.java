package monminiprojet.parser;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import monminiprojet.model.Table;

/**
 * Parser pour lire les fichiers CSV et créer des objets Table.
 */
public class CsvParser {

  /**
   * Lit un fichier CSV et retourne une Table.
   *
   * @param filename chemin du fichier CSV
   * @return Table contenant les données du CSV
   * @throws IOException si erreur de lecture
   */
  public static Table readCsv(String filename) throws IOException {
    List<String> columns = new ArrayList<>();
    List<Map<String, String>> rows = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
      // Lire la première ligne (en-têtes)
      String headerLine = br.readLine();
      if (headerLine == null) {
        throw new IOException("Fichier CSV vide: " + filename);
      }

      // Parser les colonnes (en retirant les espaces)
      columns = Arrays.stream(headerLine.split(","))
          .map(String::trim)
          .toList();

      // Lire les lignes de données
      String line;
      while ((line = br.readLine()) != null) {
        String[] values = line.split(",");
        Map<String, String> row = new HashMap<>();

        for (int i = 0; i < columns.size() && i < values.length; i++) {
          row.put(columns.get(i), values[i].trim());
        }

        rows.add(row);
      }
    }

    return new Table(columns, rows);
  }

  /**
   * Écrit une Table dans un fichier CSV.
   *
   * @param filename chemin du fichier de sortie
   * @param table Table à écrire
   * @throws IOException si erreur d'écriture
   */
  public static void writeCsv(String filename, Table table) throws IOException {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(
        new java.io.FileWriter(filename))) {
      
      // Écrire les en-têtes
      writer.println(String.join(",", table.getColumns()));

      // Écrire les lignes
      for (Map<String, String> row : table.getRows()) {
        List<String> values = table.getColumns().stream()
            .map(col -> row.getOrDefault(col, ""))
            .toList();
        writer.println(String.join(",", values));
      }
    }
  }
}
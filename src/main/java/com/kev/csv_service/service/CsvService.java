package com.kev.csv_service.service;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.kev.csv_service.exception.ColumnNotFoundException;
import com.kev.csv_service.exception.CsvNotFoundException;
import com.kev.csv_service.exception.CsvParsingException;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;

import jakarta.annotation.PostConstruct;

@Service
public class CsvService {

    @Value("${app.primary-input.path}")
    private Resource csvResource;

    @PostConstruct
    public void init() {
        if (!csvResource.exists()) {
            throw new CsvNotFoundException("CSV file not found",
                    csvResource.getFilename() != null ? csvResource.getFilename() : "unknown");
        }
    }

    private char detectedDelimiter = ','; // Default Trennzeichen

    // Getters und Setters
    public void setCsvResource(Resource csvResource) {
        this.csvResource = csvResource;
    }

    public char getDetectedDelimiter() {
        return this.detectedDelimiter;
    }

    /**
     * Liest die CSV-Datei ein und gibt eine Spaltenstruktur zurück
     * Funktioniert sowohl in JAR (Entwicklung) als auch in WAR (Deployment)
     */
    public Map<String, List<String>> readCsvFile() throws IOException {
        // Prüfen ob die Resource existiert
        if (!csvResource.exists()) {
            throw new CsvNotFoundException("CSV file not found",
                    csvResource.getFilename() != null ? csvResource.getFilename() : "unknown");
        }

        try {
            // Versuch 1: Als File lesen (funktioniert in Entwicklungsumgebung)
            File file = csvResource.getFile();
            return readCsvFromFile(file);
        } catch (CsvNotFoundException | IOException e) {
            // Versuch 2: Als InputStream lesen (funktioniert in WAR/JAR)
            try (InputStream is = csvResource.getInputStream()) {
                return readCsvFromStream(is);
            }
        }
    }

    /**
     * Liest eine bestimmte Spalte aus der CSV-Datei
     */
    public Map<String, List<String>> readSingleColumn(String columnName) throws IOException {
        Map<String, List<String>> content = readCsvFile();

        if (!content.containsKey(columnName)) {
            throw new ColumnNotFoundException("Column not found: " + columnName, columnName);
        }

        Map<String, List<String>> singleColumnMap = new LinkedHashMap<>();
        singleColumnMap.put(columnName, content.get(columnName));

        return singleColumnMap;
    }

    // ========== PRIVATE METHODEN ==========

    /**
     * Liest CSV aus einer Datei (funktioniert in Entwicklungsumgebung)
     */
    private Map<String, List<String>> readCsvFromFile(File file) throws IOException {
        // Trennzeichen erkennen
        detectDelimiterFromFile(file);

        try (Reader reader = new FileReader(file, StandardCharsets.UTF_8);
                CSVReader csvReader = new CSVReaderBuilder(reader)
                        .withCSVParser(new CSVParserBuilder()
                                .withSeparator(detectedDelimiter)
                                .build())
                        .build()) {

            List<String[]> rows = csvReader.readAll();
            validateCsvContent(rows);
            return transformToColumnBased(rows);

        } catch (CsvException e) {
            throw new CsvParsingException("Error parsing the CSV file: " + e.getMessage(), e);
        }
    }

    /**
     * Liest CSV aus einem InputStream (funktioniert in WAR/JAR)
     */
    private Map<String, List<String>> readCsvFromStream(InputStream is) throws IOException {
        // Lese den gesamten Inhalt in einen String (für kleine CSV-Dateien)
        String content;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            content = baos.toString(StandardCharsets.UTF_8.name());
        }

        // Trennzeichen erkennen
        detectDelimiterFromContent(content);

        // Mit OpenCSV parsen
        try (StringReader stringReader = new StringReader(content);
                CSVReader csvReader = new CSVReaderBuilder(stringReader)
                        .withCSVParser(new CSVParserBuilder()
                                .withSeparator(detectedDelimiter)
                                .build())
                        .build()) {

            List<String[]> rows = csvReader.readAll();
            validateCsvContent(rows);
            return transformToColumnBased(rows);

        } catch (CsvException e) {
            throw new CsvParsingException("Error parsing the CSV file: " + e.getMessage(), e);
        }
    }

    /**
     * Erkennt das Trennzeichen aus einer Datei
     */
    private void detectDelimiterFromFile(File file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String firstLine = reader.readLine();
            detectedDelimiter = detectDelimiterFromString(firstLine);
        }
    }

    /**
     * Erkennt das Trennzeichen aus einem String
     */
    private void detectDelimiterFromContent(String content) {
        String firstLine = content.split("\n")[0];
        detectedDelimiter = detectDelimiterFromString(firstLine);
    }

    /**
     * Hilfsmethode zur Erkennung des Trennzeichens
     * Wählt das am häufigsten vorkommende Trennzeichen aus
     */
    private char detectDelimiterFromString(String firstLine) {
        if (firstLine == null || firstLine.isEmpty()) {
            return ',';
        }

        // Zähle die Vorkommen jedes möglichen Trennzeichens
        int commaCount = countChar(firstLine, ',');
        int semicolonCount = countChar(firstLine, ';');
        int tabCount = countChar(firstLine, '\t');
        int pipeCount = countChar(firstLine, '|');

        // Bestimme das Maximum
        int maxCount = Math.max(
                Math.max(commaCount, semicolonCount),
                Math.max(tabCount, pipeCount));

        // Wenn es mehrere mit gleicher Häufigkeit gibt,
        // bevorzuge ';' vor ',' vor '\t' vor '|'
        if (maxCount == 0) {
            return ','; // Kein Trennzeichen gefunden
        }

        if (semicolonCount == maxCount) {
            return ';';
        }
        if (commaCount == maxCount) {
            return ',';
        }
        if (tabCount == maxCount) {
            return '\t';
        }
        if (pipeCount == maxCount) {
            return '|';
        }

        return ','; // Fallback
    }

    /**
     * Zählt Vorkommen eines Zeichens in einem String
     */
    private int countChar(String str, char c) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == c) {
                count++;
            }
        }
        return count;
    }

    /**
     * Validiert den CSV-Inhalt
     */
    private void validateCsvContent(List<String[]> rows) {
        if (rows == null || rows.isEmpty()) {
            throw new CsvParsingException("The CSV file is empty");
        }

        if (rows.get(0).length == 0) {
            throw new CsvParsingException("The CSV file does not contain any column headings");
        }
    }

    /**
     * Konvertiert CSV-Zeilen in ein spaltenbasiertes Format
     */
    private Map<String, List<String>> transformToColumnBased(List<String[]> rows) {
        String[] headers = rows.get(0);
        Map<String, List<String>> columnMap = new LinkedHashMap<>();

        // Initialisiere Listen für jede Spalte
        for (String header : headers) {
            columnMap.put(header.trim(), new ArrayList<>());
        }

        // Daten eintragen (ab Zeile 1)
        for (int r = 1; r < rows.size(); r++) {
            String[] values = rows.get(r);
            for (int i = 0; i < headers.length && i < values.length; i++) {
                String currentHeaderName = headers[i];
                String currentValue = values[i];
                if (currentHeaderName != null) {
                    columnMap.get(currentHeaderName.trim())
                            .add(currentValue == null ? "" : currentValue.trim());
                }
            }
        }

        return columnMap;
    }
}
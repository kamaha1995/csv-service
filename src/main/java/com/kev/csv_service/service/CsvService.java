package com.kev.csv_service.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

@Service
public class CsvService {
    // Auf die Eigenschaftskonfiguration über die Datei
    // "application.properties" mithilfe von @Value zugreifen
    @Value("${app.primary-input.path}")
    private Resource csvResource;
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
     */
    public Map<String, List<String>> readCsvFile() throws Exception {
        Path path = null;
        try {
            path = csvResource.getFile().toPath();
        } catch (IOException e) {
            throw new CsvNotFoundException("Error accessing the CSV file: " + e.getMessage(), csvResource.getFilename());
        }

        // Dateiüberprüfung
        validateResourceExists(path);

        // Erkennung des Trennzeichens.
        detectDelimiter(path);

        try (CSVReader csvReader = new CSVReaderBuilder(Files.newBufferedReader(path))
                .withCSVParser(new CSVParserBuilder()
                        .withSeparator(detectedDelimiter)
                        .build()).build()) {

            List<String[]> rows = csvReader.readAll();
            validateCsvContent(rows);

            // Umwandlung in Spaltenformat
            return transformToColumnBased(rows);
        } catch (CsvException e) {
            throw new CsvParsingException("Error parsing the CSV file: " + e.getMessage(), e);
        }
    }

    /**
     * Liest eine bestimmte Spalte aus der CSV-Datei
     */
    public Map<String, List<String>> readSingleColumn(String columnName) throws Exception {
        // Liest die Datei
        Map<String, List<String>> content = readCsvFile();

        if (!content.containsKey(columnName)) {
            throw new ColumnNotFoundException("Column not found: " + columnName, columnName);
        }

        Map<String, List<String>> singleColumnMap = new LinkedHashMap<>();
        singleColumnMap.put(columnName, content.get(columnName));

        return singleColumnMap;
    }

    // Helpers
    private void validateResourceExists(Path path) {
        if (path == null || !Files.exists(path)) {
            throw new CsvNotFoundException("CSV file not found", path != null ? path.toString() : "Unknown path");
        }
    }

    private void validateCsvContent(List<String[]> rows) {
        if (rows == null || rows.isEmpty()) {
            throw new CsvParsingException("The CSV file is empty");
        }

        if (rows.get(0).length == 0) {
            throw new CsvParsingException("The CSV file does not contain any column headings");
        }
    }

    private void detectDelimiter(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            // Header
            String firstLine = reader.readLine();
            if (firstLine != null) {
                if (firstLine.contains(";")) {
                    detectedDelimiter = ';';
                } else if (firstLine.contains("\t")) {
                    detectedDelimiter = '\t';
                } else if (firstLine.contains("|")) {
                    detectedDelimiter = '|';
                } else {
                    detectedDelimiter = ',';
                }
            }
        }
    }

    /**
     * Konvertierung des Inhalts einer CSV-Datei in ein spaltenbasiertes Format
     */
    private Map<String, List<String>> transformToColumnBased(List<String[]> rows) {
        String[] headers = rows.get(0);
        Map<String, List<String>> columnMap = new LinkedHashMap<>();

        // Liste init
        for (String header : headers) {
            columnMap.put(header.trim(), new ArrayList<>());
        }

        // Daten im Map eintragen (ab Zeile 1)
        for (int r = 1; r < rows.size(); r++) {
            String[] values = rows.get(r);
            for (int i = 0; i < values.length; i++) {
                String currentHeaderName = headers[i];
                String currentValue = values[i];
                if (currentHeaderName != null) {
                    columnMap.get(currentHeaderName.trim())
                            .add(currentValue.isEmpty() ? "" : currentValue.trim());
                }
            }
        }

        return columnMap;
    }

}

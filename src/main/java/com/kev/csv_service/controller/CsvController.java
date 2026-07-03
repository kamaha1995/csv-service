package com.kev.csv_service.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kev.csv_service.service.CsvService;

@RestController
@RequestMapping("/api/csv")
public class CsvController {
    @Autowired
    private CsvService csvService;

    /**
     * GET /api/csv - Gibt alle Spalten zurück
     */
    @GetMapping
    public ResponseEntity<Map<String, List<String>>> getAllColumns() throws Exception {
        Map<String, List<String>> response = csvService.readCsvFile();
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/csv/{column} - Gibt eine einzelne Spalte zurück
     */
    @GetMapping("/{column}")
    public ResponseEntity<Map<String, List<String>>> getSingleColumn(@PathVariable String column)
            throws Exception {
        Map<String, List<String>> response = csvService.readSingleColumn(column);
        return ResponseEntity.ok(response);
    }

}

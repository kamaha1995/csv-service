# Softwarearchitektur

## Überblick

Das Projekt ist nach einer schichtbasierten Architektur aufgebaut, die sich am **MVC-Muster (Model-View-Controller)** orientiert und für eine REST-API angepasst wurde. Diese Trennung der Verantwortlichkeiten gewährleistet die Wartbarkeit, Erweiterbarkeit und Testbarkeit der Anwendung.

## Komponenten

### 1. Controller-Ebene (`CsvController.java`)

**Aufgabe:**

- Empfang von HTTP-Anfragen
- Validierung der Eingabeparameter
- Aufruf des Dienstes
- Rückgabe von HTTP-Antworten

**Endpunkte:**

```java
@RestController
@RequestMapping("/api/csv")
public class CsvController {
    @GetMapping                    // GET /api/csv
    @GetMapping("/{column}")       // GET /api/csv/{column}
}
```

### 2. Service-Ebene (CsvService.java)

**Aufgabe:**

- Die CSV-Datei lesen und analysieren
- Das Trennzeichen automatisch erkennen
- In eine Spaltenstruktur umwandeln
- Geschäftliche Fehler behandeln

**Wichtigste Methoden:**

```text
public Map<String, List<String>> readCsvFile() throws IOException
public Map<String, List<String>> readSingleColumn(String columnName) throws IOException
private void detectDelimiter(Path path)
private Map<String, List<String>> transformToColumnBased(List<String[]> rows)
```

### 3. Modellschicht(`ErrorResponse.java`)

`ErrorResponse`: Aufbau der Fehlermeldungen

## Ausnahmebehandlung (`GlobalExceptionHandler.java`)

`@ControllerAdvice`: Zentralisierte Ausnahmebehandlung

| Exception               | HTTP Status | Beschreibung                     |
| :---------------------- | :---------- | :------------------------------- |
| CsvNotFoundException    | 404         | CSV-Datei nicht gefunden         |
| ColumnNotFoundException | 404         | Spalte nicht gefunden            |
| CsvParsingException     | 500         | Fehler beim Parsen der CSV-Datei |
| Exception               | 500         | Interner Fehler (allgemeine Fehlern)|

## Konfiguration

`application.properties:`

```text
app.primary-input.path=classpath:/data/primary-input.csv
```

## Datenverarbeitung

**Eingabe (CSV):**

```text
alpha,beta,gamma
violet,finden,noon
tomate,sechs,grass
wolf,soft,drive
```

**Ausgabe (JSON):**

```json
{
  "alpha": ["violet", "tomate", "wolf"],
  "beta": ["finden", "sechs", "soft"],
  "gamma": ["noon", "grass", "drive"]
}
```

## Verarbeitungsablauf

GET /api/csv

1. `Client` -> HTTP-GET-Anfrage an /api/csv
2. `Controller` -> Ruft csvService.readCsvFile() auf
3. `Service` -> Prüft, ob die Datei vorhanden ist
4. `Service` -> Erkennt das Trennzeichen
5. `Service` -> Parsiert die CSV-Datei mit OpenCSV
6. `Service` -> Wandelt sie in ein Map<Spalte, Werte> um
7. `Controller` -> Gibt eine ResponseEntity mit JSON zurück
8. `Client` -> Empfängt die Antwort

## Fehlerbehandlung

1. Ausnahme wird im Service oder Controller ausgelöst
2. Wird an den GlobalExceptionHandler weitergeleitet
3. Wird in eine ErrorResponse mit entsprechendem HTTP-Status umgewandelt
4. Wird im JSON-Format an den Client zurückgegeben

## Architekturentscheidungen

Warum `OpenCSV` ?

- Schlankes und spezialisiertes Bibliotheksmodul
- Automatische Handhabung von Trennzeichen
- Unterstützung von Escape-Zeichen
- Einfache und intuitive API

Warum ein `spaltenorientierter` Ansatz?

- Entspricht der Aufgabenstellung
- Erleichtert den Zugriff nach Spalten
- Intuitive JSON-Struktur

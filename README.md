# CSV Service - Spring Boot Microservice

## Beschreibung

Mit Spring Boot entwickelter Microservice zum Einlesen von CSV-Dateien und deren Bereitstellung über eine REST-API.

## Technologien

- Java 21
- Spring Boot 4.1.0
- OpenCSV 5.12.0
- Maven
- Azure App Service

## Funktionen

- Einlesen von CSV-Dateien
- Automatische Erkennung des Trennzeichens (`,`, `;`, `\t`, `|`)
- Bereitstellung der Daten im JSON-Format (Spalte -> Werte)
- Fehlerbehandlung (404, 500)
- Unit- und Integrationstests
- Bereitstellung auf Azure

## Projektstruktur

```text
src/
├── main/
│   ├── java/com/kev/csv_service/
│   │   ├── CsvServiceApplication.java
│   │   ├── controller/
│   │   │   └── CsvController.java
│   │   ├── service/
│   │   │   └── CsvService.java
│   │   ├── model/
│   │   │   └── ErrorResponse.java
│   │   ├── exception/
│   │   │   ├── CsvNotFoundException.java
│   │   │   ├── CsvParsingException.java
│   │   │   └── ColumnNotFoundException.java
│   │   └── handler/
│   │       └── GlobalExceptionHandler.java
│   └── resources/
│       ├── application.properties
│       ├── data
│       │   └── primary-input.csv
│       └── ...
│           
└── test/
    └── java/com/kev/csvservice/
        ├── unit/
        │   └── CsvServiceTest.java
        └── integration/
            └── CsvControllerIntegrationTest.java
```

## Installation

```bash
# Projekt klonen
git clone https://github.com/kamaha1995/csv-service.git

# Ins Root Verzeichnis gehen
cd csv-service

# Kompilieren
mvn clean package

# Ausführen
java -jar target/csv-service-*.jar
```

## API Endpoints

| Methode | Endpoint            | Beschreibung                  |
| :------ | :------------------ | :---------------------------- |
| **GET** | `/api/csv`          | Alle Spalten abrufen          |
| **GET** | `/api/csv/{column}` | Eine bestimmte Spalte abrufen |

## Anwendungsbeispiel

# Alle Spalten abrufen

```http
curl http://localhost:8080/api/csv
```

# Eine bestimmte Spalte abrufen

```http
curl http://localhost:8080/api/csv/alpha
```

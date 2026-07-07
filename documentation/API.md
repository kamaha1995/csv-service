# API-Dokumentation

## Basis-URL

1. Auf Lokal (Browser)

```http
http://localhost:8080/api/csv
```

2. Auf Azure

```http
https://kamaha.azurewebsites.net/api/csv
```

---

## 1. GET /api/csv

Ruft alle Spalten der CSV-Datei ab

### Anfrage

```text
GET /api/csv HTTP/1.1
Accept: application/json
```

Antwort – Erfolg (200 OK)

```json
{
  "alpha": ["violet", "tomate", "wolf"],
  "beta": ["finden", "sechs", "soft"],
  "gamma": ["noon", "grass", "drive"]
}
```

Antwort – Fehler (404 Not Found)

```json
{
  "error": "CSV-Datei nicht gefunden",
  "path": "./data/primary-input.csv",
  "status": 404
}
```

Antwort – Fehler (500 Internal Server Error)

```json
{
  "error": "Fehler beim Parsen der CSV-Datei",
  "status": 500
}
```

## 2. GET /api/csv/{column}

Ruft eine bestimmte Spalte aus der CSV-Datei ab

### Anfrage

```text
GET /api/csv/alpha HTTP/1.1
Accept: application/json
```

### Parameter

| Name   | Typ          | Beschreibung                 |
| :----- | :----------- | :--------------------------- |
| column | Pfadvariable | Name der abzurufenden Spalte |

1. Antwort – Erfolg (200 OK)

```json
{
  "alpha": ["violet", "tomate", "wolf"]
}
```

2. Antwort – Fehler (404 Not Found)

```json
{
  "error": "Spalte nicht gefunden",
  "path": "lambda",
  "status": 404
}
```

---

## Anwendungsbeispiele

### Browser

Öffnen Sie einen Webbrowser Ihrer Wahl und navigieren Sie zu den folgenden URLs, um die API-Endpunkte aufzurufen:

1. Gesamte CSV-Daten abrufen:

```http 
http://localhost:8080/api/csv
```

2. Bestimmte Spalte filtern (Z.B. alpha):
```http 
http://localhost:8080/api/csv/alpha
```


## Verwendete HTTP-Codes

| Code    | Beschreibung            | Szenario                  |
| :------ | :------------------     | :---------------------------- |
| **200** | `ok`                    | Anfrage erfolgreich          |
| **404** | `Not Found`             | Datei oder Spalte nicht vorhanden |
| **500** | `Internal Server Error` | Internal Server Error Parsing- oder I/O-Fehler |

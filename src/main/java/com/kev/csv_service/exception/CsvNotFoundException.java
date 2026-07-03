package com.kev.csv_service.exception;

public class CsvNotFoundException extends RuntimeException {
    private String path;

    public CsvNotFoundException(String message) {
        super(message);
    }

    public CsvNotFoundException(String message, String path) {
        super(message);
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}

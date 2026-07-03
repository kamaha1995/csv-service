package com.kev.csv_service.exception;

public class ColumnNotFoundException extends RuntimeException {
    private String columnName;

    public ColumnNotFoundException(String message, String columnName) {
        super(message);

        this.columnName = columnName;
    }

    public String getColumnName() {
        return this.columnName;
    }
}

package com.kev.csv_service.model;

public class ErrorResponse {
    private String error;
    private String path;
    private int status;

    public ErrorResponse(String error, int status) {
        this.error = error;
        this.status = status;
    }

    public ErrorResponse(String error, String path, int status) {
        this.error = error;
        this.path = path;
        this.status = status;
    }

    // Getters und Setters
    public void setError(String error) {
        this.error = error;
    }

    public String getError() {
        return this.error;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getPath() {
        return this.path;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}

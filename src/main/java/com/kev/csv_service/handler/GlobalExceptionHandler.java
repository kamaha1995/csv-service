package com.kev.csv_service.handler;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.kev.csv_service.exception.ColumnNotFoundException;
import  com.kev.csv_service.exception.CsvNotFoundException;
import  com.kev.csv_service.exception.CsvParsingException;
import com.kev.csv_service.model.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handler for ColumnNotFoundException, which can occur when a specific column is not found in the CSVO
    @ExceptionHandler(ColumnNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleColumnNotFound(ColumnNotFoundException e) {
        ErrorResponse error = new ErrorResponse(e.getMessage(), e.getColumnName(), HttpStatus.NOT_FOUND.value());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Handler for CsvNotFoundException, which can occur when the CSV file is not found
    @ExceptionHandler(CsvNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCsvNotFound(CsvNotFoundException e) {
        ErrorResponse error = new ErrorResponse(e.getMessage(), e.getPath(), HttpStatus.NOT_FOUND.value());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Handler for CsvParsingException, which can occur during CSV parsing
    @ExceptionHandler(CsvParsingException.class)
    public ResponseEntity<ErrorResponse> handleCsvParsing(CsvParsingException e) {
        ErrorResponse error = new ErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    // Handler for IOException, which can occur during file reading
    @ExceptionHandler(IOException.class)
    public ResponseEntity<ErrorResponse> handleIOException(IOException e) {
        ErrorResponse error = new ErrorResponse("Internal server error", e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    // Universal exception handler for any other exceptions not specifically handled
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception e) {
        ErrorResponse error = new ErrorResponse(
                e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
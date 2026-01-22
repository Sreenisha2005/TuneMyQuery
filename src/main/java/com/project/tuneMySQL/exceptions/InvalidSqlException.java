package com.project.tuneMySQL.exceptions;

public class InvalidSqlException extends RuntimeException {

    public InvalidSqlException(String message) {
        super(message);
    }
}
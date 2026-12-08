package ru.example.restaurant.infrastructure.jdbc;

public final class DataAccessException extends RuntimeException {
    private final String sqlState;

    public DataAccessException(String message, String sqlState, Throwable cause) {
        super(message, cause);
        this.sqlState = sqlState;
    }

    public String sqlState() { return sqlState; }
}

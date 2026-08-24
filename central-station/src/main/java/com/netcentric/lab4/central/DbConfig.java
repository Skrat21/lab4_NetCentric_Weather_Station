package com.netcentric.lab4.central;

public record DbConfig(String host, String port, String database, String user, String password) {
    public static DbConfig fromEnvironment() {
        return new DbConfig(required("DB_HOST"), required("DB_PORT"), required("DB_NAME"),
                required("DB_USER"), required("DB_PASSWORD"));
    }
    public String jdbcUrl() { return "jdbc:postgresql://" + host + ":" + port + "/" + database; }
    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException(name + " is required");
        return value;
    }
}
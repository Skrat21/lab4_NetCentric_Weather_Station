package com.netcentric.lab4.central;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DbMigrator {
    public void migrate(DbConfig config) throws SQLException {
        try (var connection = DriverManager.getConnection(config.jdbcUrl(), config.user(), config.password());
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS weather_readings (" +
                            "id BIGSERIAL PRIMARY KEY, " +
                            "station_id BIGINT NOT NULL, " +
                            "sequence_number BIGINT NOT NULL, " +
                            "battery_status VARCHAR(10) NOT NULL, " +
                            "timestamp BIGINT NOT NULL, " +
                            "humidity INT NOT NULL, " +
                            "temperature INT NOT NULL, " +
                            "wind_speed INT NOT NULL)"
            );
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_weather_readings_station ON weather_readings(station_id)");
        }
    }
}
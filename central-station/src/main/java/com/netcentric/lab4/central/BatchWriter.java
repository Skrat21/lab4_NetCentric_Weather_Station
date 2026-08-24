package com.netcentric.lab4.central;

import com.netcentric.lab4.common.WeatherReading;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BatchWriter implements AutoCloseable {
    private static final String INSERT = "INSERT INTO weather_readings (station_id, sequence_number, battery_status, timestamp, humidity, temperature, wind_speed) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private final Connection connection;
    private final PreparedStatement statement;
    private final List<WeatherReading> buffered = new ArrayList<>();

    public BatchWriter(DbConfig config) throws SQLException {
        connection = DriverManager.getConnection(config.jdbcUrl(), config.user(), config.password());
        connection.setAutoCommit(false);
        statement = connection.prepareStatement(INSERT);
    }

    public synchronized void add(WeatherReading reading) throws SQLException {
        statement.setLong(1, reading.getStationId());
        statement.setLong(2, reading.getSequenceNumber());
        statement.setString(3, reading.getBatteryStatus());
        statement.setLong(4, reading.getStatusTimestamp());
        statement.setInt(5, reading.getWeather().getHumidity());
        statement.setInt(6, reading.getWeather().getTemperature());
        statement.setInt(7, reading.getWeather().getWindSpeed());
        statement.addBatch();
        buffered.add(reading);
    }

    public synchronized int size() { return buffered.size(); }

    public synchronized int flush() throws SQLException {
        if (buffered.isEmpty()) return 0;
        int count = buffered.size();
        statement.executeBatch();
        statement.clearBatch();
        connection.commit();
        buffered.clear();
        return count;
    }

    @Override public synchronized void close() throws SQLException {
        flush();
        statement.close();
        connection.close();
    }
}
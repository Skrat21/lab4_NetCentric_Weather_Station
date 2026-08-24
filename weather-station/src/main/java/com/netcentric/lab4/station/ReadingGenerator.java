package com.netcentric.lab4.station;

import com.netcentric.lab4.common.WeatherPayload;
import com.netcentric.lab4.common.WeatherReading;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

public class ReadingGenerator {
    private final long stationId;
    private long sequenceNumber;

    public ReadingGenerator(long stationId) { this.stationId = stationId; }

    public synchronized WeatherReading next() {
        long sequence = ++sequenceNumber;
        int batteryRoll = ThreadLocalRandom.current().nextInt(100);
        String battery = batteryRoll < 30 ? "low" : batteryRoll < 70 ? "medium" : "high";
        WeatherPayload payload = new WeatherPayload(
                ThreadLocalRandom.current().nextInt(0, 101),
                ThreadLocalRandom.current().nextInt(20, 121),
                ThreadLocalRandom.current().nextInt(0, 61));
        return new WeatherReading(stationId, sequence, battery, Instant.now().getEpochSecond(), payload);
    }
}
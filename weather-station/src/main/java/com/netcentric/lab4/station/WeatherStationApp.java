package com.netcentric.lab4.station;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;

public final class WeatherStationApp {
    private WeatherStationApp() { }

    public static void main(String[] args) {
        long stationId = resolveStationId();
        String bootstrap = requiredEnv("KAFKA_BOOTSTRAP_SERVERS");
        ReadingGenerator generator = new ReadingGenerator(stationId);
        KafkaReadingProducer producer = new KafkaReadingProducer(bootstrap);
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> generateAndMaybeSend(generator, producer), 0, 1, TimeUnit.SECONDS);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> { scheduler.shutdownNow(); producer.close(); }));
        System.out.printf("Weather station %d started%n", stationId);
    }

    private static void generateAndMaybeSend(ReadingGenerator generator, KafkaReadingProducer producer) {
        try {
            var reading = generator.next();
            if (ThreadLocalRandom.current().nextInt(100) >= 10) producer.send(reading);
        } catch (JsonProcessingException exception) {
            System.err.println("Could not serialize weather reading: " + exception.getMessage());
        }
    }

    private static long resolveStationId() {
        String configured = System.getenv("STATION_ID");
        if (configured != null && !configured.isBlank()) return Long.parseLong(configured);
        String hostname = System.getenv().getOrDefault("HOSTNAME", "weather-station-0");
        int dash = hostname.lastIndexOf('-');
        return Long.parseLong(hostname.substring(dash + 1)) + 1;
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException(name + " is required");
        return value;
    }
}
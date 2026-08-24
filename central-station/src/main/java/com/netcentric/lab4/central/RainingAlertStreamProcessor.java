package com.netcentric.lab4.central;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.netcentric.lab4.common.WeatherReading;
import java.util.Properties;
import java.util.logging.Logger;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;

public class RainingAlertStreamProcessor implements Runnable, AutoCloseable {
    private static final Logger LOGGER = Logger.getLogger(RainingAlertStreamProcessor.class.getName());
    private final KafkaStreams streams;

    public RainingAlertStreamProcessor(String bootstrapServers) {
        Properties properties = new Properties();
        properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "raining-trigger-processor");
        properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        properties.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        ObjectMapper mapper = new ObjectMapper();
        StreamsBuilder builder = new StreamsBuilder();
        builder.stream("weather-readings", Consumed.with(Serdes.String(), Serdes.String()))
                .mapValues(value -> parse(value, mapper))
                .filter((key, reading) -> reading != null && reading.getWeather().getHumidity() > 70)
                .mapValues(reading -> alert(reading, mapper))
                .to("raining-alerts");
        streams = new KafkaStreams(builder.build(), properties);
        streams.setUncaughtExceptionHandler((thread, exception) -> LOGGER.warning("Streams error: " + exception.getMessage()));
    }

    private static WeatherReading parse(String value, ObjectMapper mapper) {
        try { return mapper.readValue(value, WeatherReading.class); }
        catch (Exception exception) { LOGGER.warning("Ignoring invalid weather reading: " + exception.getMessage()); return null; }
    }
    private static String alert(WeatherReading reading, ObjectMapper mapper) {
        try {
            var node = mapper.createObjectNode().put("station_id", reading.getStationId())
                    .put("humidity", reading.getWeather().getHumidity()).put("status_timestamp", reading.getStatusTimestamp()).put("message", "RAINING");
            return mapper.writeValueAsString(node);
        } catch (Exception exception) { throw new IllegalStateException("Could not create alert", exception); }
    }
    @Override public void run() { streams.start(); }
    @Override public void close() { streams.close(); }
}
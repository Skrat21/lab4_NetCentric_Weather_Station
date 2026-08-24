package com.netcentric.lab4.central;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.netcentric.lab4.common.WeatherReading;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

public class ReadingsConsumer implements Runnable, AutoCloseable {
    private static final Logger LOGGER = Logger.getLogger(ReadingsConsumer.class.getName());
    private final KafkaConsumer<String, String> consumer;
    private final BatchWriter writer;
    private final ObjectMapper mapper = new ObjectMapper();
    private volatile boolean running = true;
    private long lastFlushNanos = System.nanoTime();

    public ReadingsConsumer(String bootstrapServers, BatchWriter writer) {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "central-station-db-writer");
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumer = new KafkaConsumer<>(properties);
        this.writer = writer;
    }

    @Override public void run() {
        consumer.subscribe(Collections.singletonList("weather-readings"));
        try {
            while (running) {
                var records = consumer.poll(Duration.ofSeconds(1));
                for (var record : records) writer.add(mapper.readValue(record.value(), WeatherReading.class));
                if (writer.size() >= 5000 || elapsedSecondsSinceLastFlush() >= 10) {
                    flush();
                }
                consumer.commitSync();
            }
        } catch (Exception exception) {
            if (running) LOGGER.log(Level.SEVERE, "Readings consumer stopped", exception);
        } finally {
            flushQuietly();
            consumer.close();
        }
    }

    private long elapsedSecondsSinceLastFlush() {
        return TimeUnit.NANOSECONDS.toSeconds(System.nanoTime() - lastFlushNanos);
    }

    private void flush() throws java.sql.SQLException {
        int count = writer.flush();
        if (count > 0) {
            long elapsedSeconds = elapsedSecondsSinceLastFlush();
            LOGGER.info(() -> "Flushed " + count + " readings in " + elapsedSeconds + " seconds");
        }
        lastFlushNanos = System.nanoTime();
    }

    private void flushQuietly() {
        try {
            flush();
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Final database flush failed", exception);
        }
    }

    @Override public void close() {
        running = false;
        consumer.wakeup();
    }
}
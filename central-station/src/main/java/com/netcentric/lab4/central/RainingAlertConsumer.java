package com.netcentric.lab4.central;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.logging.Logger;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

public class RainingAlertConsumer implements Runnable, AutoCloseable {
    private static final Logger LOGGER = Logger.getLogger(RainingAlertConsumer.class.getName());
    private final KafkaConsumer<String, String> consumer;
    private volatile boolean running = true;
    public RainingAlertConsumer(String bootstrapServers) {
        Properties properties = new Properties(); properties.put("bootstrap.servers", bootstrapServers); properties.put("group.id", "central-station-alert-logger");
        properties.put("key.deserializer", StringDeserializer.class.getName()); properties.put("value.deserializer", StringDeserializer.class.getName());
        properties.put("auto.offset.reset", "earliest"); consumer = new KafkaConsumer<>(properties);
    }
    @Override public void run() { consumer.subscribe(Collections.singletonList("raining-alerts")); try { while (running) for (var record : consumer.poll(Duration.ofSeconds(1))) LOGGER.info("RAIN ALERT: " + record.value()); } finally { consumer.close(); } }
    @Override public void close() { running = false; consumer.wakeup(); }
}
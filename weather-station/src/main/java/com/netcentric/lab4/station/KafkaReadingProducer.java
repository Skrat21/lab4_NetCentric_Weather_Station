package com.netcentric.lab4.station;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netcentric.lab4.common.WeatherReading;
import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

public class KafkaReadingProducer implements AutoCloseable {
    private static final String TOPIC = "weather-readings";
    private final KafkaProducer<String, String> producer;
    private final ObjectMapper mapper = new ObjectMapper();

    public KafkaReadingProducer(String bootstrapServers) {
        Properties properties = new Properties();
        properties.put("bootstrap.servers", bootstrapServers);
        properties.put("key.serializer", StringSerializer.class.getName());
        properties.put("value.serializer", StringSerializer.class.getName());
        properties.put("acks", "all");
        producer = new KafkaProducer<>(properties);
    }

    public void send(WeatherReading reading) throws JsonProcessingException {
        producer.send(new ProducerRecord<>(TOPIC, Long.toString(reading.getStationId()), mapper.writeValueAsString(reading)));
    }

    @Override public void close() { producer.close(); }
}
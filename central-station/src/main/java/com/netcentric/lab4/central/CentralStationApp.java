package com.netcentric.lab4.central;

import java.util.logging.Logger;

public final class CentralStationApp {
    private static final Logger LOGGER = Logger.getLogger(CentralStationApp.class.getName());
    private CentralStationApp() { }
    public static void main(String[] args) throws Exception {
        String kafka = System.getenv("KAFKA_BOOTSTRAP_SERVERS");
        if (kafka == null || kafka.isBlank()) throw new IllegalStateException("KAFKA_BOOTSTRAP_SERVERS is required");
        DbConfig db = DbConfig.fromEnvironment();
        new DbMigrator().migrate(db);
        BatchWriter writer = new BatchWriter(db);
        ReadingsConsumer readings = new ReadingsConsumer(kafka, writer);
        RainingAlertStreamProcessor processor = new RainingAlertStreamProcessor(kafka);
        RainingAlertConsumer alerts = new RainingAlertConsumer(kafka);
        Thread readingsThread = new Thread(readings, "readings-consumer");
        Thread processorThread = new Thread(processor, "raining-streams");
        Thread alertsThread = new Thread(alerts, "alert-logger");
        readingsThread.start(); processorThread.start(); alertsThread.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> { readings.close(); processor.close(); alerts.close(); try { writer.close(); } catch (Exception exception) { LOGGER.warning(exception.getMessage()); } }));
        LOGGER.info("Central station started");
    }
}
package com.netcentric.lab4.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class WeatherReading {
    private long stationId;
    private long sequenceNumber;
    private String batteryStatus;
    private long statusTimestamp;
    private WeatherPayload weather;

    public WeatherReading() {
    }

    @JsonCreator
    public WeatherReading(@JsonProperty("station_id") long stationId,
                          @JsonProperty("s_no") long sequenceNumber,
                          @JsonProperty("battery_status") String batteryStatus,
                          @JsonProperty("status_timestamp") long statusTimestamp,
                          @JsonProperty("weather") WeatherPayload weather) {
        this.stationId = stationId;
        this.sequenceNumber = sequenceNumber;
        this.batteryStatus = batteryStatus;
        this.statusTimestamp = statusTimestamp;
        this.weather = weather;
    }

    @JsonProperty("station_id") public long getStationId() { return stationId; }
    @JsonProperty("station_id") public void setStationId(long value) { stationId = value; }
    @JsonProperty("s_no") public long getSequenceNumber() { return sequenceNumber; }
    @JsonProperty("s_no") public void setSequenceNumber(long value) { sequenceNumber = value; }
    @JsonProperty("battery_status") public String getBatteryStatus() { return batteryStatus; }
    @JsonProperty("battery_status") public void setBatteryStatus(String value) { batteryStatus = value; }
    @JsonProperty("status_timestamp") public long getStatusTimestamp() { return statusTimestamp; }
    @JsonProperty("status_timestamp") public void setStatusTimestamp(long value) { statusTimestamp = value; }
    @JsonProperty("weather") public WeatherPayload getWeather() { return weather; }
    @JsonProperty("weather") public void setWeather(WeatherPayload value) { weather = value; }
}
package com.netcentric.lab4.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class WeatherPayload {
    private int humidity;
    private int temperature;
    private int windSpeed;

    public WeatherPayload() {
    }

    @JsonCreator
    public WeatherPayload(@JsonProperty("humidity") int humidity,
                           @JsonProperty("temperature") int temperature,
                           @JsonProperty("wind_speed") int windSpeed) {
        this.humidity = humidity;
        this.temperature = temperature;
        this.windSpeed = windSpeed;
    }

    @JsonProperty("humidity")
    public int getHumidity() { return humidity; }

    @JsonProperty("humidity")
    public void setHumidity(int humidity) { this.humidity = humidity; }

    @JsonProperty("temperature")
    public int getTemperature() { return temperature; }

    @JsonProperty("temperature")
    public void setTemperature(int temperature) { this.temperature = temperature; }

    @JsonProperty("wind_speed")
    public int getWindSpeed() { return windSpeed; }

    @JsonProperty("wind_speed")
    public void setWindSpeed(int windSpeed) { this.windSpeed = windSpeed; }
}
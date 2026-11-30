package de.example.windandwheels.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class WeatherForecastEntityTest {
    @Test
    void shouldUpdateFetchedAtWhenWeatherIsUnchanged() {

        WeatherForecastEntity forecast = new WeatherForecastEntity(new LocationEntity(), LocalDateTime.now(), 22, 22, 22, 22, Instant.EPOCH);
        Instant originalFetchedAt = forecast.getFetchedAt();
        forecast.updateWeather(22, 22, 22, 22);
        assertNotEquals(forecast.getFetchedAt(), originalFetchedAt);
    }
}

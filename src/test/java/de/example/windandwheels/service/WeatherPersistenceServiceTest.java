package de.example.windandwheels.service;

import de.example.windandwheels.dto.WeatherForecast;
import de.example.windandwheels.entity.LocationEntity;
import de.example.windandwheels.entity.WeatherForecastEntity;
import de.example.windandwheels.repository.LocationRepository;
import de.example.windandwheels.repository.WeatherForecastRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@Import(WeatherPersistenceService.class)
public class WeatherPersistenceServiceTest {
    private final WeatherForecastRepository weatherForecastRepository;
    private final WeatherPersistenceService weatherPersistenceService;
    private final LocationRepository locationRepository;
    @MockitoBean
    private WeatherService weatherService;

    @Autowired
    public WeatherPersistenceServiceTest(WeatherForecastRepository weatherForecastRepository, WeatherPersistenceService weatherPersistenceService, LocationRepository locationRepository) {
        this.weatherForecastRepository = weatherForecastRepository;
        this.weatherPersistenceService = weatherPersistenceService;
        this.locationRepository = locationRepository;
    }

    private WeatherForecastEntity createFakeForecastEntity(LocationEntity location,int temperature, int hour){
        return new WeatherForecastEntity(
                location,
                LocalDateTime.of(2012,12,12,hour,12),
                temperature,
                12,
                12,
                12,
                Instant.EPOCH);
    }
    @Test
    void shouldCreateForecasts() {
        LocationEntity kiel = new LocationEntity(
                "Kiel",
                54,
                10);
        locationRepository.save(kiel);
        WeatherForecastEntity entity = createFakeForecastEntity(kiel,12,12);
        List<WeatherForecastEntity> entities = List.of(entity);
        List<WeatherForecast> forecasts = WeatherPersistenceService.createForecasts(entities);
        assertEquals(1, forecasts.size());
        assertEquals(12, forecasts.getFirst().temperature());
    }

    @Test
    void refreshKielForecastShouldFail(){
        LocationEntity kiel = new LocationEntity(
                "Kiel",
                54,
                10);
        WeatherForecastEntity savedFirst = createFakeForecastEntity(kiel,12,12);
        List<WeatherForecastEntity> entities = List.of(savedFirst);
        List<WeatherForecast> forecasts = WeatherPersistenceService.createForecasts(entities);
        assertThrows(
                IllegalStateException.class,
                () -> weatherPersistenceService.refreshKielForecast(forecasts)
        );

    }
    @Test
    void refreshKielForecastShouldAddForecast() {
        LocationEntity kiel = new LocationEntity(
                "Kiel",
                54,
                10);
        locationRepository.save(kiel);
        WeatherForecastEntity savedFirst = createFakeForecastEntity(kiel,12,12);
        WeatherForecastEntity savedSecond = createFakeForecastEntity(kiel,13,11);
        weatherForecastRepository.save(savedFirst);
        weatherForecastRepository.save(savedSecond);
        List<WeatherForecastEntity> entities = List.of(savedSecond);
        List<WeatherForecast> forecasts = WeatherPersistenceService.createForecasts(entities);
        weatherPersistenceService.refreshKielForecast(forecasts);
        List<WeatherForecastEntity> stored =
                weatherForecastRepository
                        .findByLocationOrderByForecastTimeAsc(kiel);

        assertEquals(2, stored.size());
        assertEquals(13,weatherForecastRepository.getReferenceById(savedSecond.getId()).getTemperature());
        assertEquals(12,weatherForecastRepository.getReferenceById(savedFirst.getId()).getTemperature());

    }

    @Test
    void refreshKielShouldUpdateExistingForecast(){
        LocationEntity kiel = new LocationEntity(
                "Kiel",
                54,
                10);
        locationRepository.save(kiel);

        WeatherForecastEntity savedFirst = createFakeForecastEntity(kiel,12,12);
        WeatherForecastEntity savedSecond = createFakeForecastEntity(kiel,13,12);
        List<WeatherForecastEntity> entities = List.of(savedFirst,savedSecond);
        List<WeatherForecast> forecasts = WeatherPersistenceService.createForecasts(entities);
        weatherPersistenceService.refreshKielForecast(forecasts);
        List<WeatherForecastEntity> stored =
                weatherForecastRepository
                        .findByLocationOrderByForecastTimeAsc(kiel);
        assertEquals(1,stored.size());
        assertEquals(13,stored.getFirst().getTemperature());
    }
    @Test
    void refreshKielShouldNotCreateDuplicates(){
        LocationEntity kiel = new LocationEntity(
                "Kiel",
                54,
                10);
        locationRepository.save(kiel);

        WeatherForecastEntity savedFirst = createFakeForecastEntity(kiel,13,12);
        WeatherForecastEntity savedSecond = createFakeForecastEntity(kiel,13,12);
        List<WeatherForecastEntity> entities = List.of(savedFirst,savedSecond);
        List<WeatherForecast> forecasts = WeatherPersistenceService.createForecasts(entities);
        weatherPersistenceService.refreshKielForecast(forecasts);
        List<WeatherForecastEntity> stored =
                weatherForecastRepository
                        .findByLocationOrderByForecastTimeAsc(kiel);
        assertEquals(1,stored.size());
        assertEquals(13,stored.getFirst().getTemperature());
    }
}

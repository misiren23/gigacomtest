package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.dto.Coordinates;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MockGeocodersTest {

    private final MockYandexGeocoder yandex = new MockYandexGeocoder();
    private final MockDadataGeocoder dadata = new MockDadataGeocoder();

    @Test
    void yandexMockIsDeterministic() {
        assertThat(yandex.geocode("Москва, Кремль"))
                .isEqualTo(yandex.geocode("Москва, Кремль"));
    }

    @Test
    void dadataMockIsDeterministic() {
        assertThat(dadata.geocode("Москва, Кремль"))
                .isEqualTo(dadata.geocode("Москва, Кремль"));
    }

    @Test
    void yandexAndDadataDifferForSameAddress() {
        Coordinates y = yandex.geocode("Москва, Кремль");
        Coordinates d = dadata.geocode("Москва, Кремль");
        assertThat(y).isNotEqualTo(d);
    }

    @Test
    void coordinatesAreInMoscowRegion() {
        Coordinates y = yandex.geocode("Москва, Кремль");
        assertThat(y.lat()).isBetween(55.0, 56.0);
        assertThat(y.lon()).isBetween(37.0, 38.0);
    }
}

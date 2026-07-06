package io.misiren.gigacom.task.service;

import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.dto.GeocodeComparisonResponse;
import io.misiren.gigacom.task.entity.GeocodeResult;
import io.misiren.gigacom.task.repository.GeocodeResultRepository;
import io.misiren.gigacom.task.service.geocoder.DadataGeocoder;
import io.misiren.gigacom.task.service.geocoder.YandexGeocoder;
import io.misiren.gigacom.task.service.impl.DistanceCalculatorImpl;
import io.misiren.gigacom.task.service.impl.GeocodingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeocodingServiceTest {

    @Mock
    private YandexGeocoder yandexGeocoder;
    @Mock
    private DadataGeocoder dadataGeocoder;
    @Mock
    private GeocodeResultRepository repository;

    private final DistanceCalculator distanceCalculator = new DistanceCalculatorImpl();

    private GeocodingService service;

    private GeocodingService buildService() {
        return new GeocodingServiceImpl(yandexGeocoder, dadataGeocoder, distanceCalculator, repository);
    }

    @Test
    void comparesCoordinatesAndPersistsResult() {
        Coordinates yandex = new Coordinates(55.752, 37.617);
        Coordinates dadata = new Coordinates(55.753, 37.618);
        when(yandexGeocoder.geocode("Москва, Кремль")).thenReturn(yandex);
        when(dadataGeocoder.geocode("Москва, Кремль")).thenReturn(dadata);
        service = buildService();

        GeocodeComparisonResponse response = service.compare("Москва, Кремль");

        assertThat(response.address()).isEqualTo("Москва, Кремль");
        assertThat(response.yandex()).isEqualTo(yandex);
        assertThat(response.dadata()).isEqualTo(dadata);
        assertThat(response.distanceMeters())
                .isEqualTo(distanceCalculator.getDistanceInMeters(yandex, dadata));

        ArgumentCaptor<GeocodeResult> captor = ArgumentCaptor.forClass(GeocodeResult.class);
        verify(repository).save(captor.capture());
        GeocodeResult saved = captor.getValue();
        assertThat(saved.getAddress()).isEqualTo("Москва, Кремль");
        assertThat(saved.getYandexLat()).isEqualTo(55.752);
        assertThat(saved.getDadataLon()).isEqualTo(37.618);
        assertThat(saved.getCreatedAt()).isNotNull();
    }
}

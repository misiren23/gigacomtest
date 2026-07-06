package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.dto.GeocodeComparisonResponse;
import io.misiren.gigacom.task.service.GeocodingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("mock")
@Transactional
class MockProfileWiringTest {

    @Autowired
    @Qualifier(YandexGeocoder.BEAN_NAME)
    private Geocoder yandexGeocoder;

    @Autowired
    @Qualifier(DadataGeocoder.BEAN_NAME)
    private Geocoder dadataGeocoder;

    @Autowired
    private GeocodingService geocodingService;

    @Test
    void mockBeansAreActiveUnderMockProfile() {
        assertThat(yandexGeocoder).isInstanceOf(MockYandexGeocoder.class);
        assertThat(dadataGeocoder).isInstanceOf(MockDadataGeocoder.class);
    }

    @Test
    void compareWorksWithoutNetwork() {
        GeocodeComparisonResponse response = geocodingService.compare("Москва, Кремль");
        assertThat(response.address()).isEqualTo("Москва, Кремль");
        assertThat(response.yandex()).isNotNull();
        assertThat(response.dadata()).isNotNull();
        assertThat(response.distanceMeters()).isGreaterThan(0.0);
        assertThat(response.yandex().lat()).isGreaterThanOrEqualTo(55.0).isLessThan(56.0);
        assertThat(response.yandex().lon()).isGreaterThanOrEqualTo(37.0).isLessThan(38.0);
    }
}

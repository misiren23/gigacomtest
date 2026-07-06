package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.dto.Coordinates;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component(YandexGeocoder.BEAN_NAME)
@Profile("mock")
public class MockYandexGeocoder implements Geocoder {

    private static final double YANDEX_OFFSET = 0.0;

    @Override
    public Coordinates geocode(String address) {
        return MockCoordinateFactory.fromAddress(address, YANDEX_OFFSET);
    }
}

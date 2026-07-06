package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.dto.Coordinates;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component(DadataGeocoder.BEAN_NAME)
@Profile("mock")
public class MockDadataGeocoder implements Geocoder {

    private static final double DADATA_OFFSET = 0.0003;

    @Override
    public Coordinates geocode(String address) {
        return MockCoordinateFactory.fromAddress(address, DADATA_OFFSET);
    }
}

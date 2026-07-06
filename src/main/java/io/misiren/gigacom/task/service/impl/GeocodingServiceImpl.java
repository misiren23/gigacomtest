package io.misiren.gigacom.task.service.impl;

import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.dto.GeocodeComparisonResponse;
import io.misiren.gigacom.task.entity.GeocodeResult;
import io.misiren.gigacom.task.repository.GeocodeResultRepository;
import io.misiren.gigacom.task.service.DistanceCalculator;
import io.misiren.gigacom.task.service.GeocodingService;
import io.misiren.gigacom.task.service.geocoder.DadataGeocoder;
import io.misiren.gigacom.task.service.geocoder.Geocoder;
import io.misiren.gigacom.task.service.geocoder.YandexGeocoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service(GeocodingServiceImpl.BEAN_NAME)
public class GeocodingServiceImpl implements GeocodingService {
    public static final String BEAN_NAME = "geocodingService";

    private final Geocoder yandexGeocoder;
    private final Geocoder dadataGeocoder;
    private final DistanceCalculator distanceCalculator;
    private final GeocodeResultRepository repository;

    @Autowired
    public GeocodingServiceImpl(
            @Qualifier(YandexGeocoder.BEAN_NAME) Geocoder yandexGeocoder,
            @Qualifier(DadataGeocoder.BEAN_NAME) Geocoder dadataGeocoder,
            DistanceCalculator distanceCalculator,
            GeocodeResultRepository repository) {
        this.yandexGeocoder = yandexGeocoder;
        this.dadataGeocoder = dadataGeocoder;
        this.distanceCalculator = distanceCalculator;
        this.repository = repository;
    }

    @Override
    public GeocodeComparisonResponse compare(String address) {
        Coordinates yandex = yandexGeocoder.geocode(address);
        Coordinates dadata = dadataGeocoder.geocode(address);
        double distance = distanceCalculator.getDistanceInMeters(yandex, dadata);

        GeocodeResult result = GeocodeResult.builder()
                .address(address)
                .yandexLat(yandex.lat())
                .yandexLon(yandex.lon())
                .dadataLat(dadata.lat())
                .dadataLon(dadata.lon())
                .distanceMeters(distance)
                .createdAt(Instant.now())
                .build();
        repository.save(result);

        return new GeocodeComparisonResponse(address, yandex, dadata, distance);
    }
}

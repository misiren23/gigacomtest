package io.misiren.gigacom.task.service.impl;

import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.service.DistanceCalculator;
import org.springframework.stereotype.Component;

@Component(DistanceCalculatorImpl.BEAN_NAME)
public class DistanceCalculatorImpl implements DistanceCalculator {
    public static final String BEAN_NAME = "distanceCalculator";

    private static final double EARTH_RADIUS_METERS = 6371000.0;

    // Расстояние по формуле гаверсинуса.
    @Override
    public double getDistanceInMeters(Coordinates a, Coordinates b) {
        double lat1 = Math.toRadians(a.lat());
        double lat2 = Math.toRadians(b.lat());
        double dLat = Math.toRadians(b.lat() - a.lat());
        double dLon = Math.toRadians(b.lon() - a.lon());

        double sinLat = Math.sin(dLat / 2);
        double sinLon = Math.sin(dLon / 2);
        double h = sinLat * sinLat + Math.cos(lat1) * Math.cos(lat2) * sinLon * sinLon;

        // min(1.0, ...) страхует asin от выхода за домен [-1, 1] при погрешности double.
        return 2 * EARTH_RADIUS_METERS * Math.asin(Math.min(1.0, Math.sqrt(h)));
    }
}

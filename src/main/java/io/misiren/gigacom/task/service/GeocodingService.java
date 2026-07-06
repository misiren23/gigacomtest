package io.misiren.gigacom.task.service;

import io.misiren.gigacom.task.dto.GeocodeComparisonResponse;

public interface GeocodingService {
    GeocodeComparisonResponse compare(String address);
}

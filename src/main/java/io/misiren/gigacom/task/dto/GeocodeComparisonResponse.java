package io.misiren.gigacom.task.dto;

public record GeocodeComparisonResponse(
        String address,
        Coordinates yandex,
        Coordinates dadata,
        double distanceMeters
) {
}

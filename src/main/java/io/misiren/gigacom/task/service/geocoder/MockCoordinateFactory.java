package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.dto.Coordinates;

/**
 * Детерминированно выводит координаты из адреса для mock-геокодеров.
 * Точка попадает в район Москвы; offset позволяет развести yandex/dadata,
 * чтобы distance был ненулевым и стабильным.
 */
final class MockCoordinateFactory {

    private MockCoordinateFactory() {
    }

    static Coordinates fromAddress(String address, double offset) {
        int hash = address.hashCode();
        double latFrac = Math.floorMod(hash, 1000) / 1000.0;
        // делим до mod, чтобы развести lon относительно lat (разные разряды hash)
        double lonFrac = Math.floorMod(hash / 31, 1000) / 1000.0;
        double lat = 55.0 + latFrac + offset;
        double lon = 37.0 + lonFrac + offset;
        return new Coordinates(lat, lon);
    }
}

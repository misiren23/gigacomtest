package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.dto.Coordinates;

public interface Geocoder {
    Coordinates geocode(String address);
}

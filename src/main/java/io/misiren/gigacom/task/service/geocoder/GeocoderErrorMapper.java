package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.exception.GeocoderAuthException;
import io.misiren.gigacom.task.exception.GeocoderResponseException;
import io.misiren.gigacom.task.exception.RetryableGeocoderException;
import org.springframework.http.HttpStatusCode;

public final class GeocoderErrorMapper {

    private GeocoderErrorMapper() {
    }

    public static RuntimeException fromStatus(String provider, HttpStatusCode status) {
        int code = status.value();
        if (code == 401 || code == 403) {
            return new GeocoderAuthException(provider, provider + ": authentication failed (HTTP " + code + ")");
        }
        if (code == 429 || status.is5xxServerError()) {
            return new RetryableGeocoderException(provider, provider + ": transient error (HTTP " + code + ")");
        }
        return new GeocoderResponseException(provider, provider + ": unexpected response (HTTP " + code + ")");
    }
}

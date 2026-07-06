package io.misiren.gigacom.task.exception;

public class RetryableGeocoderException extends GeocodingException {

    public RetryableGeocoderException(String provider, String message) {
        super(provider, message);
    }

    public RetryableGeocoderException(String provider, String message, Throwable cause) {
        super(provider, message, cause);
    }
}

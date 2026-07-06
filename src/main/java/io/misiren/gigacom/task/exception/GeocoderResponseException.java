package io.misiren.gigacom.task.exception;

public class GeocoderResponseException extends GeocodingException {

    public GeocoderResponseException(String provider, String message) {
        super(provider, message);
    }

    public GeocoderResponseException(String provider, String message, Throwable cause) {
        super(provider, message, cause);
    }
}

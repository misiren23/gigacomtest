package io.misiren.gigacom.task.exception;

public class GeocoderAuthException extends GeocodingException {

    public GeocoderAuthException(String provider, String message) {
        super(provider, message);
    }
}

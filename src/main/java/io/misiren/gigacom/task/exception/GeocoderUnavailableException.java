package io.misiren.gigacom.task.exception;

public class GeocoderUnavailableException extends GeocodingException {

    public GeocoderUnavailableException(String provider, String message) {
        super(provider, message);
    }
}

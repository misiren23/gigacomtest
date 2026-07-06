package io.misiren.gigacom.task.exception;

public class GeocodingException extends RuntimeException {

    private final String provider;

    public GeocodingException(String message) {
        this(null, message);
    }

    public GeocodingException(String message, Throwable cause) {
        this(null, message, cause);
    }

    public GeocodingException(String provider, String message) {
        super(message);
        this.provider = provider;
    }

    public GeocodingException(String provider, String message, Throwable cause) {
        super(message, cause);
        this.provider = provider;
    }

    public String getProvider() {
        return provider;
    }
}

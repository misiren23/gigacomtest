package io.misiren.gigacom.task.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(GeocodingException.class)
    public ResponseEntity<Map<String, String>> handleGeocoding(GeocodingException ex) {
        if (ex instanceof GeocoderNotFoundException) {
            return build(HttpStatus.UNPROCESSABLE_ENTITY, "AddressNotFound", ex.getMessage(), ex.getProvider());
        }
        if (ex instanceof GeocoderUnavailableException) {
            return build(HttpStatus.SERVICE_UNAVAILABLE, "GeocoderUnavailable", ex.getMessage(), ex.getProvider());
        }
        if (ex instanceof RetryableGeocoderException) {
            return build(HttpStatus.SERVICE_UNAVAILABLE, "GeocoderUnavailable", ex.getMessage(), ex.getProvider());
        }
        if (ex instanceof GeocoderAuthException) {
            log.error("Geocoder auth failure for provider {}: {}", ex.getProvider(), ex.getMessage());
            return build(HttpStatus.BAD_GATEWAY, "GeocoderAuthError",
                    "geocoder authentication failed", ex.getProvider());
        }
        if (ex instanceof GeocoderResponseException) {
            return build(HttpStatus.BAD_GATEWAY, "GeocoderResponseError", ex.getMessage(), ex.getProvider());
        }
        return build(HttpStatus.BAD_GATEWAY, "GeocodingException", ex.getMessage(), ex.getProvider());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse("Validation failed");
        return build(HttpStatus.BAD_REQUEST, "ValidationError", message, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneric(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "InternalError", ex.getMessage(), null);
    }

    private ResponseEntity<Map<String, String>> build(HttpStatus status, String error, String message, String provider) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("error", error);
        body.put("message", message);
        if (provider != null) {
            body.put("provider", provider);
        }
        String requestId = MDC.get("requestId");
        if (requestId != null) {
            body.put("requestId", requestId);
        }
        return ResponseEntity.status(status).body(body);
    }
}

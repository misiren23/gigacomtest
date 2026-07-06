package io.misiren.gigacom.task.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void retryableMapsTo503() {
        ResponseEntity<Map<String, String>> resp =
                handler.handleGeocoding(new RetryableGeocoderException("yandex", "unavailable"));

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(resp.getBody()).containsEntry("provider", "yandex");
    }

    @Test
    void unavailableCircuitOpenMapsTo503() {
        ResponseEntity<Map<String, String>> resp =
                handler.handleGeocoding(new GeocoderUnavailableException("yandex", "yandex: circuit open, provider temporarily unavailable"));

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(resp.getBody()).containsEntry("provider", "yandex");
        assertThat(resp.getBody().get("message")).contains("circuit open");
    }

    @Test
    void authMapsTo502WithGenericMessage() {
        ResponseEntity<Map<String, String>> resp =
                handler.handleGeocoding(new GeocoderAuthException("dadata", "secret key rejected"));

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(resp.getBody().get("message")).isEqualTo("geocoder authentication failed");
        assertThat(resp.getBody().get("message")).doesNotContain("secret key rejected");
    }

    @Test
    void notFoundMapsTo422() {
        ResponseEntity<Map<String, String>> resp =
                handler.handleGeocoding(new GeocoderNotFoundException("dadata", "dadata: no coordinates found for address: асдф"));

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(resp.getBody()).containsEntry("error", "AddressNotFound");
        assertThat(resp.getBody()).containsEntry("provider", "dadata");
    }

    @Test
    void responseMapsTo502WithMessage() {
        ResponseEntity<Map<String, String>> resp =
                handler.handleGeocoding(new GeocoderResponseException("yandex", "yandex: no coordinates found"));

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(resp.getBody().get("message")).contains("no coordinates");
    }

    @Test
    void baseGeocodingMapsTo502() {
        ResponseEntity<Map<String, String>> resp =
                handler.handleGeocoding(new GeocodingException("legacy"));

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
    }
}

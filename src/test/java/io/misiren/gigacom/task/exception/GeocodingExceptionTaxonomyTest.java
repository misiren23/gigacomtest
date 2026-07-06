package io.misiren.gigacom.task.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GeocodingExceptionTaxonomyTest {

    @Test
    void subtypesAreGeocodingExceptionsAndCarryProvider() {
        GeocodingException retryable = new RetryableGeocoderException("yandex", "boom");
        GeocodingException auth = new GeocoderAuthException("dadata", "bad key");
        GeocodingException response = new GeocoderResponseException("yandex", "no coords");
        GeocodingException notFound = new GeocoderNotFoundException("dadata", "not found");

        assertThat(retryable).isInstanceOf(GeocodingException.class);
        assertThat(auth).isInstanceOf(GeocodingException.class);
        assertThat(response).isInstanceOf(GeocodingException.class);
        assertThat(notFound).isInstanceOf(GeocodingException.class);

        assertThat(retryable.getProvider()).isEqualTo("yandex");
        assertThat(auth.getProvider()).isEqualTo("dadata");
        assertThat(response.getProvider()).isEqualTo("yandex");
        assertThat(notFound.getProvider()).isEqualTo("dadata");
    }

    @Test
    void legacyConstructorsStillWorkWithNullProvider() {
        GeocodingException legacy = new GeocodingException("legacy message");
        assertThat(legacy.getMessage()).isEqualTo("legacy message");
        assertThat(legacy.getProvider()).isNull();
    }

    @Test
    void retryableKeepsCause() {
        Throwable cause = new RuntimeException("io");
        RetryableGeocoderException ex = new RetryableGeocoderException("yandex", "wrap", cause);
        assertThat(ex.getCause()).isSameAs(cause);
    }
}

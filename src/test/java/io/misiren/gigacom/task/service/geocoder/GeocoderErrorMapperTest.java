package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.exception.GeocoderAuthException;
import io.misiren.gigacom.task.exception.GeocoderResponseException;
import io.misiren.gigacom.task.exception.RetryableGeocoderException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class GeocoderErrorMapperTest {

    @Test
    void mapsAuthStatuses() {
        assertThat(GeocoderErrorMapper.fromStatus("yandex", HttpStatus.UNAUTHORIZED))
                .isInstanceOf(GeocoderAuthException.class);
        assertThat(GeocoderErrorMapper.fromStatus("yandex", HttpStatus.FORBIDDEN))
                .isInstanceOf(GeocoderAuthException.class);
    }

    @Test
    void mapsTransientStatuses() {
        assertThat(GeocoderErrorMapper.fromStatus("dadata", HttpStatus.TOO_MANY_REQUESTS))
                .isInstanceOf(RetryableGeocoderException.class);
        assertThat(GeocoderErrorMapper.fromStatus("dadata", HttpStatus.INTERNAL_SERVER_ERROR))
                .isInstanceOf(RetryableGeocoderException.class);
        assertThat(GeocoderErrorMapper.fromStatus("dadata", HttpStatus.BAD_GATEWAY))
                .isInstanceOf(RetryableGeocoderException.class);
    }

    @Test
    void mapsOtherStatusesToResponseException() {
        assertThat(GeocoderErrorMapper.fromStatus("yandex", HttpStatus.BAD_REQUEST))
                .isInstanceOf(GeocoderResponseException.class);
    }

    @Test
    void includesProviderInMessage() {
        assertThat(GeocoderErrorMapper.fromStatus("yandex", HttpStatus.TOO_MANY_REQUESTS).getMessage())
                .contains("yandex");
    }
}

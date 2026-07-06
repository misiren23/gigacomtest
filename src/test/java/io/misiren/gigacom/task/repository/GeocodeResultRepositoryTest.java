package io.misiren.gigacom.task.repository;

import io.misiren.gigacom.task.entity.GeocodeResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class GeocodeResultRepositoryTest {

    @Autowired
    private GeocodeResultRepository repository;

    @Test
    void savesAndAssignsId() {
        GeocodeResult result = GeocodeResult.builder()
                .address("Москва, Кремль")
                .yandexLat(55.752)
                .yandexLon(37.617)
                .dadataLat(55.753)
                .dadataLon(37.618)
                .distanceMeters(123.4)
                .createdAt(Instant.parse("2026-07-01T10:00:00Z"))
                .build();

        GeocodeResult saved = repository.save(result);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent()
                .get()
                .satisfies(r -> assertThat(r.getDistanceMeters()).isEqualTo(123.4));
    }
}

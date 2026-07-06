package io.misiren.gigacom.task.service.impl;

import io.misiren.gigacom.task.dto.Coordinates;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class DistanceCalculatorImplTest {

    private final DistanceCalculatorImpl calculator = new DistanceCalculatorImpl();

    @Test
    void identicalPointsHaveZeroDistance() {
        Coordinates p = new Coordinates(55.7558, 37.6173);
        assertThat(calculator.getDistanceInMeters(p, p)).isEqualTo(0.0, within(0.001));
    }

    @Test
    void oneDegreeOfLongitudeAtEquatorIsAboutOneEleventhKm() {
        Coordinates a = new Coordinates(0.0, 0.0);
        Coordinates b = new Coordinates(0.0, 1.0);
        // 1 градус долготы на экваторе ≈ 111195 м при R = 6371000
        assertThat(calculator.getDistanceInMeters(a, b)).isEqualTo(111195.0, within(50.0));
    }

    @Test
    void isSymmetric() {
        Coordinates a = new Coordinates(55.75, 37.61);
        Coordinates b = new Coordinates(59.93, 30.33);
        assertThat(calculator.getDistanceInMeters(a, b))
                .isEqualTo(calculator.getDistanceInMeters(b, a), within(0.001));
    }
}

package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.dto.Coordinates;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MockCoordinateFactoryTest {

    @Test
    void sameAddressAndOffsetProduceSameCoordinates() {
        Coordinates a = MockCoordinateFactory.fromAddress("Москва, Кремль", 0.0);
        Coordinates b = MockCoordinateFactory.fromAddress("Москва, Кремль", 0.0);
        assertThat(a).isEqualTo(b);
    }

    @Test
    void differentAddressesProduceDifferentCoordinates() {
        Coordinates moscow = MockCoordinateFactory.fromAddress("Москва, Кремль", 0.0);
        Coordinates spb = MockCoordinateFactory.fromAddress("Санкт-Петербург, Невский 1", 0.0);
        assertThat(moscow).isNotEqualTo(spb);
    }

    @Test
    void coordinatesFallWithinMoscowBoundsBeforeOffset() {
        Coordinates c = MockCoordinateFactory.fromAddress("любой адрес", 0.0);
        assertThat(c.lat()).isGreaterThanOrEqualTo(55.0).isLessThan(56.0);
        assertThat(c.lon()).isGreaterThanOrEqualTo(37.0).isLessThan(38.0);
    }

    @Test
    void offsetShiftsBothAxes() {
        Coordinates base = MockCoordinateFactory.fromAddress("Москва", 0.0);
        Coordinates shifted = MockCoordinateFactory.fromAddress("Москва", 0.0003);
        assertThat(shifted.lat()).isEqualTo(base.lat() + 0.0003, org.assertj.core.api.Assertions.within(1e-9));
        assertThat(shifted.lon()).isEqualTo(base.lon() + 0.0003, org.assertj.core.api.Assertions.within(1e-9));
    }

    @Test
    void handlesIntegerMinValueHashWithoutNegativeCoordinate() {
        // строка с hashCode == Integer.MIN_VALUE ломала бы Math.abs; проверяем неотрицательность фракции
        assertThat("polygenelubricants".hashCode()).isEqualTo(Integer.MIN_VALUE);
        Coordinates c = MockCoordinateFactory.fromAddress("polygenelubricants", 0.0);
        assertThat(c.lat()).isGreaterThanOrEqualTo(55.0).isLessThan(56.0);
        assertThat(c.lon()).isGreaterThanOrEqualTo(37.0).isLessThan(38.0);
    }
}

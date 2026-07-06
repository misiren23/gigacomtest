package io.misiren.gigacom.task.service;

import io.misiren.gigacom.task.dto.Coordinates;

public interface DistanceCalculator {
    double getDistanceInMeters(Coordinates a, Coordinates b);
}

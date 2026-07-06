package io.misiren.gigacom.task.repository;

import io.misiren.gigacom.task.entity.GeocodeResult;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeocodeResultRepository extends JpaRepository<GeocodeResult, Long> {
}

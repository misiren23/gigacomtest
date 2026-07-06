package io.misiren.gigacom.task.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "geocode_result")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeocodeResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String address;

    @Column(name = "yandex_lat", nullable = false)
    private double yandexLat;

    @Column(name = "yandex_lon", nullable = false)
    private double yandexLon;

    @Column(name = "dadata_lat", nullable = false)
    private double dadataLat;

    @Column(name = "dadata_lon", nullable = false)
    private double dadataLon;

    @Column(name = "distance_meters", nullable = false)
    private double distanceMeters;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}

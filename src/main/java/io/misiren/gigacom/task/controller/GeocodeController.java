package io.misiren.gigacom.task.controller;

import io.misiren.gigacom.task.dto.AddressRequest;
import io.misiren.gigacom.task.dto.GeocodeComparisonResponse;
import io.misiren.gigacom.task.service.GeocodingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController(GeocodeController.BEAN_NAME)
@RequestMapping("/api/geocode")
@RequiredArgsConstructor
public class GeocodeController {
    public static final String BEAN_NAME = "geocodeController";

    private final GeocodingService geocodingService;

    @PostMapping("/compare")
    public GeocodeComparisonResponse compare(@Valid @RequestBody AddressRequest request) {
        return geocodingService.compare(request.address());
    }
}

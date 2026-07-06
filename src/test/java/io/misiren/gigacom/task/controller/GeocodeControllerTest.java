package io.misiren.gigacom.task.controller;

import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.dto.GeocodeComparisonResponse;
import io.misiren.gigacom.task.service.GeocodingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GeocodeController.class)
class GeocodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GeocodingService geocodingService;

    @Test
    void returnsComparisonForValidRequest() throws Exception {
        when(geocodingService.compare("Москва, Кремль")).thenReturn(
                new GeocodeComparisonResponse(
                        "Москва, Кремль",
                        new Coordinates(55.752, 37.617),
                        new Coordinates(55.753, 37.618),
                        123.45));

        mockMvc.perform(post("/api/geocode/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"Москва, Кремль\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.address").value("Москва, Кремль"))
                .andExpect(jsonPath("$.yandex.lat").value(55.752))
                .andExpect(jsonPath("$.dadata.lon").value(37.618))
                .andExpect(jsonPath("$.distanceMeters").value(123.45));
    }

    @Test
    void rejectsBlankAddressWith400() throws Exception {
        mockMvc.perform(post("/api/geocode/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }
}

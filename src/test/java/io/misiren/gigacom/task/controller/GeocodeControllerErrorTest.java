package io.misiren.gigacom.task.controller;

import io.misiren.gigacom.task.exception.GeocodingException;
import io.misiren.gigacom.task.exception.GlobalExceptionHandler;
import io.misiren.gigacom.task.service.GeocodingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GeocodeController.class)
@Import(GlobalExceptionHandler.class)
class GeocodeControllerErrorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GeocodingService geocodingService;

    @Test
    void geocodingFailureReturns502() throws Exception {
        when(geocodingService.compare(anyString()))
                .thenThrow(new GeocodingException("Yandex: no coordinates found"));

        mockMvc.perform(post("/api/geocode/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"Москва\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("GeocodingException"))
                .andExpect(jsonPath("$.message").value("Yandex: no coordinates found"));
    }

    @Test
    void validationFailureReturns400WithBody() throws Exception {
        mockMvc.perform(post("/api/geocode/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("ValidationError"));
    }
}

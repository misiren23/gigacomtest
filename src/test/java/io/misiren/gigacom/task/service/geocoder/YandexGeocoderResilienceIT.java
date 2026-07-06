package io.misiren.gigacom.task.service.geocoder;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.exception.GeocoderUnavailableException;
import io.misiren.gigacom.task.exception.RetryableGeocoderException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "resilience4j.retry.instances.yandex.wait-duration=10ms",
        "resilience4j.circuitbreaker.instances.yandex.sliding-window-size=3",
        "resilience4j.circuitbreaker.instances.yandex.minimum-number-of-calls=3",
        "resilience4j.circuitbreaker.instances.yandex.wait-duration-in-open-state=60s"
})
class YandexGeocoderResilienceIT {

    private static MockWebServer server;

    @Autowired
    @Qualifier(YandexGeocoder.BEAN_NAME)
    private Geocoder yandexGeocoder;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeAll
    static void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterAll
    static void stopServer() throws IOException {
        server.shutdown();
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("geocoding.yandex.base-url", () -> server.url("/").toString());
    }

    @BeforeEach
    void resetBreaker() {
        // The Spring context (and thus breaker state) is cached across test methods; reset for isolation.
        circuitBreakerRegistry.circuitBreaker("yandex").reset();
    }

    private static MockResponse ok() {
        return new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("{\"response\":{\"GeoObjectCollection\":{\"featureMember\":[" +
                        "{\"GeoObject\":{\"Point\":{\"pos\":\"37.62 55.75\"}}}]}}}");
    }

    @Test
    void retriesTransientFailuresThenSucceeds() {
        server.enqueue(new MockResponse().setResponseCode(503));
        server.enqueue(new MockResponse().setResponseCode(503));
        server.enqueue(ok());

        int before = server.getRequestCount();
        Coordinates c = yandexGeocoder.geocode("Москва");

        assertThat(c.lat()).isEqualTo(55.75);
        assertThat(server.getRequestCount() - before).isEqualTo(3);
    }

    @Test
    void opensCircuitAfterSustainedFailures() {
        // Aspect order is Retry(CircuitBreaker(call)): the breaker records each individual
        // attempt. window/min-calls = 3 and retry max-attempts = 3, so a single failing
        // geocode fills the window with 3 failures and trips the breaker. Exactly 3 network
        // requests are made; once open, no further requests reach the server.
        server.enqueue(new MockResponse().setResponseCode(503));
        server.enqueue(new MockResponse().setResponseCode(503));
        server.enqueue(new MockResponse().setResponseCode(503));

        assertThatThrownBy(() -> yandexGeocoder.geocode("Москва"))
                .isInstanceOf(RetryableGeocoderException.class);

        int before = server.getRequestCount();
        assertThat(before).isEqualTo(3);
        assertThatThrownBy(() -> yandexGeocoder.geocode("Москва"))
                .isInstanceOf(GeocoderUnavailableException.class)
                .hasMessageContaining("circuit open");
        assertThat(server.getRequestCount()).isEqualTo(before); // no network call when open
    }
}

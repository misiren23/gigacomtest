package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.config.GeocodingProperties;
import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.exception.GeocoderAuthException;
import io.misiren.gigacom.task.exception.GeocoderNotFoundException;
import io.misiren.gigacom.task.exception.GeocoderResponseException;
import io.misiren.gigacom.task.exception.RetryableGeocoderException;
import io.netty.channel.ChannelOption;
import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.io.IOException;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class DadataGeocoderTest {

    private MockWebServer server;
    private DadataGeocoder geocoder;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        GeocodingProperties props = new GeocodingProperties();
        props.getDadata().setApiKey("test-dadata-key");
        props.getDadata().setSecret("test-dadata-secret");
        WebClient client = WebClient.builder().baseUrl(server.url("/").toString()).build();
        geocoder = new DadataGeocoder(client, props);
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void parsesGeoLatLonAndSendsAuthHeaders() throws InterruptedException {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("[{\"geo_lat\":\"55.753215\",\"geo_lon\":\"37.622504\"}]"));

        Coordinates c = geocoder.geocode("Москва, Кремль");

        assertThat(c.lat()).isEqualTo(55.753215, within(1e-6));
        assertThat(c.lon()).isEqualTo(37.622504, within(1e-6));

        RecordedRequest request = server.takeRequest();
        assertThat(request.getMethod()).isEqualTo("POST");
        assertThat(request.getHeader("Authorization")).isEqualTo("Token test-dadata-key");
        assertThat(request.getHeader("X-Secret")).isEqualTo("test-dadata-secret");
        assertThat(request.getHeader("Accept")).isEqualTo("application/json");
        assertThat(request.getBody().readUtf8()).contains("Москва, Кремль");
    }

    @Test
    void throwsNotFoundWhenGeoIsNull() {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("[{\"geo_lat\":null,\"geo_lon\":null}]"));

        assertThatThrownBy(() -> geocoder.geocode("неполный адрес"))
                .isInstanceOf(GeocoderNotFoundException.class)
                .hasMessageContaining("dadata");
    }

    @Test
    void throwsGeocodingExceptionOnNonNumericCoordinate() {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("[{\"geo_lat\":\"abc\",\"geo_lon\":\"def\"}]"));

        assertThatThrownBy(() -> geocoder.geocode("test address"))
                .isInstanceOf(GeocoderResponseException.class)
                .hasMessageContaining("dadata");
    }

    @Test
    void throwsGeocodingExceptionOnTimeout() {
        server.setDispatcher(new Dispatcher() {
            @NotNull
            @Override
            public MockResponse dispatch(@NotNull RecordedRequest request) throws InterruptedException {
                Thread.sleep(500);
                return new MockResponse()
                        .addHeader("Content-Type", "application/json")
                        .setBody("[{}]");
            }
        });

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5_000)
                .responseTimeout(Duration.ofMillis(300));
        GeocodingProperties propsWithKey = new GeocodingProperties();
        propsWithKey.getDadata().setApiKey("test-dadata-key");
        propsWithKey.getDadata().setSecret("test-dadata-secret");
        WebClient timeoutClient = WebClient.builder()
                .baseUrl(server.url("/").toString())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
        DadataGeocoder timeoutGeocoder = new DadataGeocoder(timeoutClient, propsWithKey);

        assertThatThrownBy(() -> timeoutGeocoder.geocode("test address"))
                .isInstanceOf(RetryableGeocoderException.class);
    }

    @Test
    void maps429ToRetryable() {
        server.enqueue(new MockResponse().setResponseCode(429));

        assertThatThrownBy(() -> geocoder.geocode("Москва"))
                .isInstanceOf(RetryableGeocoderException.class)
                .hasMessageContaining("dadata");
    }

    @Test
    void maps401ToAuth() {
        server.enqueue(new MockResponse().setResponseCode(401));

        assertThatThrownBy(() -> geocoder.geocode("Москва"))
                .isInstanceOf(GeocoderAuthException.class);
    }
}

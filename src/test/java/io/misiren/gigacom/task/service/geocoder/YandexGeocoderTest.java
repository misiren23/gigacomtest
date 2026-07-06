package io.misiren.gigacom.task.service.geocoder;

import io.misiren.gigacom.task.config.GeocodingProperties;
import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.exception.GeocoderAuthException;
import io.misiren.gigacom.task.exception.GeocoderNotFoundException;
import io.misiren.gigacom.task.exception.GeocoderResponseException;
import io.misiren.gigacom.task.exception.GeocodingException;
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

class YandexGeocoderTest {

    private MockWebServer server;
    private YandexGeocoder geocoder;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        GeocodingProperties props = new GeocodingProperties();
        props.getYandex().setApiKey("test-yandex-key");
        WebClient client = WebClient.builder().baseUrl(server.url("/").toString()).build();
        geocoder = new YandexGeocoder(client, props);
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void parsesCoordinatesFromPos() {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {"response":{"GeoObjectCollection":{"featureMember":[
                          {"GeoObject":{"Point":{"pos":"37.617635 55.752121"}}}
                        ]}}}"""));

        Coordinates c = geocoder.geocode("Москва, Кремль");

        assertThat(c.lat()).isEqualTo(55.752121, within(1e-6));
        assertThat(c.lon()).isEqualTo(37.617635, within(1e-6));
    }

    @Test
    void sendsRequiredQueryParamsIncludingLang() throws InterruptedException {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {"response":{"GeoObjectCollection":{"featureMember":[
                          {"GeoObject":{"Point":{"pos":"37.617635 55.752121"}}}
                        ]}}}"""));

        geocoder.geocode("Москва, Кремль");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath())
                .contains("apikey=test-yandex-key")
                .contains("format=json")
                .contains("lang=ru_RU");
    }

    @Test
    void throwsWhenNoFeatureMembers() {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("{\"response\":{\"GeoObjectCollection\":{\"featureMember\":[]}}}"));

        assertThatThrownBy(() -> geocoder.geocode("несуществующий адрес"))
                .isInstanceOf(GeocoderNotFoundException.class)
                .hasMessageContaining("yandex");
    }

    @Test
    void throwsGeocodingExceptionOnNonNumericCoordinate() {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {"response":{"GeoObjectCollection":{"featureMember":[
                          {"GeoObject":{"Point":{"pos":"abc def"}}}
                        ]}}}"""));

        assertThatThrownBy(() -> geocoder.geocode("test address"))
                .isInstanceOf(GeocoderResponseException.class)
                .hasMessageContaining("yandex");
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
                        .setBody("{}");
            }
        });

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5_000)
                .responseTimeout(Duration.ofMillis(300));
        WebClient timeoutClient = WebClient.builder()
                .baseUrl(server.url("/").toString())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
        GeocodingProperties propsWithKey = new GeocodingProperties();
        propsWithKey.getYandex().setApiKey("test-yandex-key");
        YandexGeocoder timeoutGeocoder = new YandexGeocoder(timeoutClient, propsWithKey);

        assertThatThrownBy(() -> timeoutGeocoder.geocode("test address"))
                .isInstanceOf(RetryableGeocoderException.class);
    }

    @Test
    void maps429ToRetryable() {
        server.enqueue(new MockResponse().setResponseCode(429));

        assertThatThrownBy(() -> geocoder.geocode("Москва"))
                .isInstanceOf(RetryableGeocoderException.class)
                .hasMessageContaining("yandex");
    }

    @Test
    void maps500ToRetryable() {
        server.enqueue(new MockResponse().setResponseCode(500));

        assertThatThrownBy(() -> geocoder.geocode("Москва"))
                .isInstanceOf(RetryableGeocoderException.class);
    }

    @Test
    void maps403ToAuth() {
        server.enqueue(new MockResponse().setResponseCode(403));

        assertThatThrownBy(() -> geocoder.geocode("Москва"))
                .isInstanceOf(GeocoderAuthException.class);
    }

    @Test
    void mapsMissingCoordinatesToNotFound() {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("{\"response\":{\"GeoObjectCollection\":{\"featureMember\":[]}}}"));

        assertThatThrownBy(() -> geocoder.geocode("Москва"))
                .isInstanceOf(GeocoderNotFoundException.class)
                .hasMessageContaining("yandex");
    }
}

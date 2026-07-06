package io.misiren.gigacom.task.service.geocoder;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.misiren.gigacom.task.config.GeocodingProperties;
import io.misiren.gigacom.task.dto.Coordinates;
import io.misiren.gigacom.task.exception.GeocoderNotFoundException;
import io.misiren.gigacom.task.exception.GeocoderResponseException;
import io.misiren.gigacom.task.exception.GeocoderUnavailableException;
import io.misiren.gigacom.task.exception.GeocodingException;
import io.misiren.gigacom.task.exception.RetryableGeocoderException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

@Component(YandexGeocoder.BEAN_NAME)
@Profile("!mock")
public class YandexGeocoder implements Geocoder {
    public static final String BEAN_NAME = "yandexGeocoder";
    public static final String PROVIDER = "yandex";

    private final WebClient webClient;
    private final String apiKey;
    private final String lang;

    @Autowired
    public YandexGeocoder(@Qualifier("yandexWebClient") WebClient webClient,
                          GeocodingProperties properties) {
        this.webClient = webClient;
        this.apiKey = properties.getYandex().getApiKey();
        this.lang = properties.getYandex().getLang();
    }

    @Override
    @Retry(name = "yandex")
    @CircuitBreaker(name = "yandex", fallbackMethod = "onFailure")
    public Coordinates geocode(String address) {
        JsonNode root;
        try {
            root = webClient.get()
                    .uri(uri -> uri
                            .queryParam("apikey", apiKey)
                            .queryParam("geocode", address)
                            .queryParam("lang", lang)
                            .queryParam("format", "json")
                            .build())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, resp ->
                            Mono.error(GeocoderErrorMapper.fromStatus(PROVIDER, resp.statusCode())))
                    .bodyToMono(JsonNode.class)
                    .block();
        } catch (GeocodingException e) {
            throw e;
        } catch (WebClientRequestException e) {
            throw new RetryableGeocoderException(PROVIDER, PROVIDER + ": request failed", e);
        } catch (WebClientException e) {
            throw new RetryableGeocoderException(PROVIDER, PROVIDER + ": web client error", e);
        }

        JsonNode members = root == null ? null
                : root.path("response").path("GeoObjectCollection").path("featureMember");
        if (members == null || !members.isArray() || members.isEmpty()) {
            throw new GeocoderNotFoundException(PROVIDER, PROVIDER + ": no coordinates found for address: " + address);
        }

        String pos = members.get(0).path("GeoObject").path("Point").path("pos").asText();
        String[] parts = pos.trim().split("\\s+");
        if (parts.length != 2) {
            throw new GeocoderResponseException(PROVIDER, PROVIDER + ": unexpected pos format: '" + pos + "'");
        }
        double lon, lat;
        try {
            lon = Double.parseDouble(parts[0]);
            lat = Double.parseDouble(parts[1]);
        } catch (NumberFormatException e) {
            throw new GeocoderResponseException(PROVIDER, PROVIDER + ": non-numeric coordinate in pos: '" + pos + "'", e);
        }
        return new Coordinates(lat, lon);
    }

    @SuppressWarnings("unused")
    private Coordinates onFailure(String address, Throwable t) {
        if (t instanceof CallNotPermittedException) {
            throw new GeocoderUnavailableException(PROVIDER, PROVIDER + ": circuit open, provider temporarily unavailable");
        }
        if (t instanceof GeocodingException ge) {
            throw ge;
        }
        throw new RetryableGeocoderException(PROVIDER, PROVIDER + ": call failed", t);
    }
}

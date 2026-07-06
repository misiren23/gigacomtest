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
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.util.List;

@Component(DadataGeocoder.BEAN_NAME)
@Profile("!mock")
public class DadataGeocoder implements Geocoder {
    public static final String BEAN_NAME = "dadataGeocoder";
    public static final String PROVIDER = "dadata";

    private final WebClient webClient;
    private final String apiKey;
    private final String secret;

    @Autowired
    public DadataGeocoder(@Qualifier("dadataWebClient") WebClient webClient,
                          GeocodingProperties properties) {
        this.webClient = webClient;
        this.apiKey = properties.getDadata().getApiKey();
        this.secret = properties.getDadata().getSecret();
    }

    @Override
    @Retry(name = "dadata")
    @CircuitBreaker(name = "dadata", fallbackMethod = "onFailure")
    public Coordinates geocode(String address) {
        JsonNode root;
        try {
            root = webClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Token " + apiKey)
                    .header("X-Secret", secret)
                    .bodyValue(List.of(address))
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

        if (root == null || !root.isArray() || root.isEmpty()) {
            throw new GeocoderResponseException(PROVIDER, PROVIDER + ": empty response for address: " + address);
        }

        JsonNode first = root.get(0);
        JsonNode lat = first.path("geo_lat");
        JsonNode lon = first.path("geo_lon");
        if (lat.isNull() || lon.isNull() || lat.isMissingNode() || lon.isMissingNode()) {
            throw new GeocoderNotFoundException(PROVIDER, PROVIDER + ": no coordinates found for address: " + address);
        }

        double latVal, lonVal;
        String latText = lat.asText();
        String lonText = lon.asText();
        try {
            latVal = Double.parseDouble(latText);
            lonVal = Double.parseDouble(lonText);
        } catch (NumberFormatException e) {
            throw new GeocoderResponseException(PROVIDER,
                    PROVIDER + ": non-numeric coordinate value: lat='" + latText + "', lon='" + lonText + "'", e);
        }
        return new Coordinates(latVal, lonVal);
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

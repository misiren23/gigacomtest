package io.misiren.gigacom.task.config;

import io.misiren.gigacom.task.service.geocoder.GeocoderLogging;
import io.netty.channel.ChannelOption;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration(WebClientConfig.BEAN_NAME)
public class WebClientConfig {
    public static final String BEAN_NAME = "webClientConfig";

    @Bean
    public WebClient yandexWebClient(WebClient.Builder builder, GeocodingProperties properties) {
        return builder
                .baseUrl(properties.getYandex().getBaseUrl())
                .clientConnector(buildConnector(properties))
                .filter(GeocoderLogging.logging("yandex"))
                .build();
    }

    @Bean
    public WebClient dadataWebClient(WebClient.Builder builder, GeocodingProperties properties) {
        return builder
                .baseUrl(properties.getDadata().getBaseUrl())
                .clientConnector(buildConnector(properties))
                .filter(GeocoderLogging.logging("dadata"))
                .build();
    }

    private ReactorClientHttpConnector buildConnector(GeocodingProperties properties) {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, properties.getConnectTimeoutMs())
                .responseTimeout(Duration.ofMillis(properties.getResponseTimeoutMs()));
        return new ReactorClientHttpConnector(httpClient);
    }
}

package io.misiren.gigacom.task.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "geocoding")
public class GeocodingProperties {
    public static final String BEAN_NAME = "geocodingProperties";

    private Yandex yandex = new Yandex();
    private Dadata dadata = new Dadata();
    private int connectTimeoutMs = 5_000;
    private int responseTimeoutMs = 10_000;

    @Data
    public static class Yandex {
        private String baseUrl;
        private String apiKey;
        private String lang = "ru_RU";
    }

    @Data
    public static class Dadata {
        private String baseUrl;
        private String apiKey;
        private String secret;
    }
}

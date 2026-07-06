package io.misiren.gigacom.task.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class GeocodingPropertiesTest {

    @Autowired
    private GeocodingProperties properties;

    @Test
    void bindsYandexAndDadataFromTestProperties() {
        assertThat(properties.getYandex().getApiKey()).isEqualTo("test-yandex-key");
        assertThat(properties.getDadata().getApiKey()).isEqualTo("test-dadata-key");
        assertThat(properties.getDadata().getSecret()).isEqualTo("test-dadata-secret");
    }
}

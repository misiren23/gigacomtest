package io.misiren.gigacom.task;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GigacomtestApplication {
    public static void main(String[] args) {
        SpringApplication.run(GigacomtestApplication.class, args);
    }
}

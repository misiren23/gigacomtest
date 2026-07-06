package io.misiren.gigacom.task.service.geocoder;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.micrometer.context.ContextRegistry;
import io.micrometer.context.integration.Slf4jThreadLocalAccessor;
import io.misiren.gigacom.task.web.RequestIdFilter;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Hooks;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class GeocoderLoggingTest {

    private MockWebServer server;
    private ListAppender<ILoggingEvent> appender;
    private ch.qos.logback.classic.Logger logger;

    @BeforeAll
    static void enableContextPropagation() {
        // Remove any previously registered Slf4j accessor and re-register scoped to requestId.
        // Slf4jThreadLocalAccessor.KEY == "cp.slf4j"
        ContextRegistry.getInstance().removeThreadLocalAccessor(Slf4jThreadLocalAccessor.KEY);
        ContextRegistry.getInstance()
                .registerThreadLocalAccessor(new Slf4jThreadLocalAccessor(RequestIdFilter.MDC_KEY));
        Hooks.enableAutomaticContextPropagation();
    }

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        LoggerContext ctx = (LoggerContext) LoggerFactory.getILoggerFactory();
        logger = ctx.getLogger(GeocoderLogging.class);
        logger.setLevel(Level.INFO);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() throws IOException {
        MDC.clear();
        logger.detachAppender(appender);
        server.shutdown();
    }

    @Test
    void logsProviderAndStatusButNotApiKey() {
        server.enqueue(new MockResponse().addHeader("Content-Type", "application/json").setBody("{}"));

        WebClient client = WebClient.builder()
                .baseUrl(server.url("/").toString())
                .filter(GeocoderLogging.logging("yandex"))
                .build();

        client.get()
                .uri(uri -> uri.queryParam("apikey", "SUPER_SECRET_KEY").queryParam("geocode", "Москва").build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        String logged = appender.list.stream().map(ILoggingEvent::getFormattedMessage).reduce("", (a, b) -> a + "\n" + b);
        assertThat(logged).contains("provider=yandex");
        assertThat(logged).contains("status=200");
        assertThat(logged).doesNotContain("SUPER_SECRET_KEY");
    }

    @Test
    void propagatesRequestIdMdcToReactorThread() {
        server.enqueue(new MockResponse().addHeader("Content-Type", "application/json").setBody("{}"));

        MDC.put(RequestIdFilter.MDC_KEY, "test-req-123");

        WebClient client = WebClient.builder()
                .baseUrl(server.url("/").toString())
                .filter(GeocoderLogging.logging("yandex"))
                .build();

        client.get()
                .retrieve()
                .bodyToMono(String.class)
                .block();

        assertThat(appender.list).isNotEmpty();
        ILoggingEvent event = appender.list.get(0);
        assertThat(event.getMDCPropertyMap()).containsEntry(RequestIdFilter.MDC_KEY, "test-req-123");
    }
}

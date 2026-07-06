package io.misiren.gigacom.task.service.geocoder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

public final class GeocoderLogging {

    private static final Logger log = LoggerFactory.getLogger(GeocoderLogging.class);

    private GeocoderLogging() {
    }

    public static ExchangeFilterFunction logging(String provider) {
        return (request, next) -> {
            long start = System.currentTimeMillis();
            String path = request.url().getPath(); // только путь, без query (иначе утечёт apikey)
            return next.exchange(request)
                    .doOnNext(response -> log.info(
                            "external_call provider={} path={} status={} latency_ms={}",
                            provider, path, response.statusCode().value(), System.currentTimeMillis() - start))
                    .doOnError(error -> log.warn(
                            "external_call provider={} path={} outcome=error latency_ms={} error={}",
                            provider, path, System.currentTimeMillis() - start, error.getClass().getSimpleName()));
        };
    }
}

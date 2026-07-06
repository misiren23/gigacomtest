package io.misiren.gigacom.task.config;

import io.micrometer.context.ContextRegistry;
import io.micrometer.context.integration.Slf4jThreadLocalAccessor;
import io.misiren.gigacom.task.web.RequestIdFilter;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Hooks;

// Пробрасывает requestId из MDC в потоки reactor-netty, иначе он теряется в логах внешних вызовов.
@Configuration
public class MdcContextPropagationConfig {

    @PostConstruct
    public void enableReactorMdcPropagation() {
        ContextRegistry.getInstance()
                .registerThreadLocalAccessor(new Slf4jThreadLocalAccessor(RequestIdFilter.MDC_KEY));
        Hooks.enableAutomaticContextPropagation();
    }
}

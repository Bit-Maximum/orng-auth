package plugin.orng.auth;

import org.springframework.boot.test.context.*;
import org.springframework.test.context.*;

import plugin.orng.auth.config.*;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = {PostgresEnvInitializer.class, JaegerEnvInitializer.class})
public abstract class AbstractTest {

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", PostgresEnvInitializer::url);
        registry.add("spring.datasource.username", PostgresEnvInitializer::username);
        registry.add("spring.datasource.password", PostgresEnvInitializer::password);
    }

    @DynamicPropertySource
    static void tracingProps(DynamicPropertyRegistry registry) {
        registry.add("orng.tracing.oltp-url", JaegerEnvInitializer::otlpGrpcEndpoint);
        registry.add("orng.tracing.jaeger-query-url", JaegerEnvInitializer::jaegerQueryBaseUrl);
        registry.add("spring.application.name", () -> "orng-test");
        registry.add("management.tracing.sampling.probability", () -> "1.0");
    }

}

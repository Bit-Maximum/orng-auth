package plugin.orng.auth.traicing;

import java.time.*;
import java.util.concurrent.*;

import org.awaitility.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.context.annotation.*;
import org.springframework.core.env.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.*;
import org.springframework.web.client.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.auth.*;
import plugin.orng.auth.controller.*;

@AutoConfigureMockMvc
@Import(TestPingController.class)
class TracingIT extends AbstractTest {

    private final RestTemplate jaegerClient = new RestTemplate();

    @Autowired
    MockMvc mockMvc;

    @Autowired
    Environment env;

    @Test
    void ShouldProduceAndExportSpanToJaeger() throws Exception {
        mockMvc.perform(get("/ping"))
            .andExpect(status().isOk());

        String service = env.getProperty("spring.application.name", "orng-test");
        String jaegerBase = env.getProperty("orng.tracing.jaeger-query-url");

        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(Duration.ofMillis(300))
            .untilAsserted(() -> {
                String url = jaegerBase + "/api/traces?service={service}&limit=20&lookback=1h";
                ResponseEntity<String> resp = jaegerClient.getForEntity(url, String.class, service);

                assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
                String body = resp.getBody();
                assertThat(body).isNotBlank();
                assertThat(body).contains("/ping");
            });
    }

    @Test
    void ShouldTraceApplicationEndpoints() throws Exception {
        mockMvc.perform(get("/auth/login"));
        mockMvc.perform(get("/auth/refresh"));
        mockMvc.perform(get("/auth/logout/all"));
        mockMvc.perform(get("/auth/logout"));

        String service = env.getProperty("spring.application.name", "orng-test");
        String jaegerBase = env.getProperty("orng.tracing.jaeger-query-url");

        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(Duration.ofMillis(300))
            .untilAsserted(() -> {
                String url = jaegerBase + "/api/traces?service={service}&limit=20&lookback=1h";
                ResponseEntity<String> resp = jaegerClient.getForEntity(url, String.class, service);

                assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
                String body = resp.getBody();
                assertThat(body).isNotBlank();
                assertThat(body).contains("/auth/login");
                assertThat(body).contains("/auth/refresh");
                assertThat(body).contains("/auth/logout/all");
                assertThat(body).contains("/auth/logout");
            });
    }

}

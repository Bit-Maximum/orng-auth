package plugin.orng.auth.config;

import java.io.*;
import java.net.*;
import java.time.*;

import lombok.extern.slf4j.*;
import org.springframework.context.*;
import org.springframework.core.env.*;
import org.testcontainers.containers.*;

@Slf4j
public class JaegerEnvInitializer
    implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static GenericContainer<?> jaeger;

    private static String otlpGrpcEndpoint;

    private static String jaegerQueryBaseUrl;

    public static String otlpGrpcEndpoint() {
        return otlpGrpcEndpoint;
    }

    public static String jaegerQueryBaseUrl() {
        return jaegerQueryBaseUrl;
    }

    private static boolean isJaegerAvailable(String httpUrl, Duration timeout) {
        HostPort hp = HostPort.fromHttpUrl(httpUrl);
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(hp.host, hp.port), (int) timeout.toMillis());
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment env = context.getEnvironment();

        String oltpUrl = env.getProperty("orng.tracing.oltp-url");
        String queryUrl = env.getProperty("orng.tracing.jaeger-query-url");

        if (isJaegerAvailable(oltpUrl, Duration.ofMillis(400))) {
            otlpGrpcEndpoint = oltpUrl;
            jaegerQueryBaseUrl = queryUrl;
            log.info("Found local Jaeger: otlp={}, query={}", otlpGrpcEndpoint, jaegerQueryBaseUrl);
            return;
        }

        jaeger = new GenericContainer<>("jaegertracing/all-in-one:1.76.0")
            .withEnv("COLLECTOR_OTLP_ENABLED", "true")
            .withExposedPorts(4317, 16686);

        jaeger.start();

        otlpGrpcEndpoint = "http://" + jaeger.getHost()
                           + ":" + jaeger.getMappedPort(4317);
        jaegerQueryBaseUrl = "http://" + jaeger.getHost()
                             + ":" + jaeger.getMappedPort(16686);

        log.warn(
            "Started Jaeger testcontainer: otlp={}, query={}",
            otlpGrpcEndpoint, jaegerQueryBaseUrl);
    }

    private record HostPort(String host, int port) {

        static HostPort fromHttpUrl(String httpUrl) {
            try {
                URI uri = URI.create(httpUrl);
                String host = uri.getHost();
                int port = uri.getPort();
                if (host == null || port == -1) {
                    throw new IllegalArgumentException("Bad URL: " + httpUrl);
                }
                return new HostPort(host, port);
            } catch (Exception e) {
                throw new IllegalArgumentException("Cannot parse OTLP url: " + httpUrl, e);
            }
        }

    }

}

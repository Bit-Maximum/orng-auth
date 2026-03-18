package plugin.orng.auth.config;

import java.util.*;

import lombok.*;
import org.springframework.boot.context.properties.*;

@Getter
@Setter
@ConfigurationProperties(prefix = "orng.security.cors")
public class CorsProperties {

    /**
     * Разрешённые origin'ы
     */
    private List<String> allowedOrigins;

    /**
     * Разрешённые HTTP-методы
     */
    private List<String> allowedMethods = List.of(
        "GET",
        "POST",
        "PUT",
        "DELETE",
        "OPTIONS",
        "PATCH");

    /**
     * Разрешённые заголовки
     */
    private List<String> allowedHeaders = List.of("*");

    /**
     * Cache preflight (seconds)
     */
    private long maxAge = 3600;

}


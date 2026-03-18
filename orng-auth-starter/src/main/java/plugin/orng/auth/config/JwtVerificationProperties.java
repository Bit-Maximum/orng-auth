package plugin.orng.auth.config;

import lombok.*;
import org.springframework.boot.context.properties.*;

@Getter
@Setter
@AllArgsConstructor
@ConfigurationProperties(prefix = "orng.security.jwt.verification")
public class JwtVerificationProperties {

    /**
     * Публичный ключ для проверки подписи токенов доступа
     */
    private String publicKey;

    /**
     * Название издателя получаемых токенов доступа.
     * Должно совпадать с названием вашего издателя токенов.
     */
    private String jwtIssuer;

}

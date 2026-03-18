package plugin.orng.auth.config;

import lombok.*;
import org.springframework.boot.context.properties.*;
import org.springframework.validation.annotation.*;

@Getter
@Validated
@AllArgsConstructor
@ConfigurationProperties(prefix = "orng.security.jwt.signing")
public class JwtSigningProperties {

    /**
     * Приватный ключ для подписи токенов
     */
    private String privateKey;

    /**
     * Время жизни токенов доступа в секундах.
     */
    private long accessTokenExpirationSeconds;

    /**
     * Время жизни токенов обновления в секундах.
     */
    private long refreshTokenExpirationSeconds;

    /**
     * Название издателя издаваемых токенов
     */
    private String jwtIssuer;

    /**
     * Роль, выдаваемая новому пользователю по умолчанию.
     * Пример: "ROLE_DEFAULT"
     * Должно совпадать с названием роли в базе данных.
     * Формат указания: ROLE_НАЗВАНИЕ (ROLE_ADMIN | ROLE_MANAGER и др.)
     */
    private String defaultRole;

}

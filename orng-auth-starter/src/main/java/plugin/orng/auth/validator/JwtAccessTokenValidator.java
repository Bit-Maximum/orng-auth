package plugin.orng.auth.validator;

import lombok.*;
import lombok.extern.slf4j.*;

import plugin.orng.auth.*;
import plugin.orng.auth.config.*;
import plugin.orng.auth.utils.*;

@Slf4j
@RequiredArgsConstructor
public class JwtAccessTokenValidator {

    private final JwtVerificationProperties properties;

    private final JwtParser jwtParser;

    private final JwtValidator jwtValidator;

    /**
     * Проверяет, является ли токен доступа действительным.
     *
     * @param token Токен для проверки
     *
     * @return true, если токен действителен, в противном случае false
     */
    public boolean isValid(String token) {

        if (!JwtTypes.ACCESS.equals(jwtParser.extractTokenType(token))) {
            log.trace("(!) Incorrect token type");
            return false;
        }

        if (!jwtParser.extractIssuer(token).equals(properties.getJwtIssuer())) {
            log.trace("(!) JWT Issuer doesn't match");
            return false;
        }

        if (jwtValidator.isTokenExpired(token)) {
            log.trace("(!) Token expired");
            return false;
        }

        return true;
    }

}

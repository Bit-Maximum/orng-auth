package plugin.orng.auth;

import jakarta.servlet.http.*;
import lombok.experimental.*;
import lombok.extern.slf4j.*;

@Slf4j
@UtilityClass
public class JwtTokenExtractor {

    public static final String BEARER = "Bearer ";

    public static final String AUTH_HEADER = "Authorization";

    /**
     * Извлекает Bearer токен из HttpServletRequest.
     *
     * @param request Токен для извлечения токена
     *
     * @return Bearer токен, извлечённый из HttpServletRequest
     */
    public static String extractToken(HttpServletRequest request) {
        log.trace("(1) Extracting " + AUTH_HEADER + " out of request");
        String header = request.getHeader(AUTH_HEADER);

        return extractToken(header);
    }

    /**
     * Извлекает Bearer токен из HttpServletRequest.
     *
     * @param header Содержание заголовка для извлечения токена
     *
     * @return Bearer токен, извлечённый из HttpServletRequest
     */
    public static String extractToken(String header) {
        log.trace("(2) Extracting token out of " + AUTH_HEADER + " header");
        if (header == null || !header.startsWith(BEARER) || header.length() == BEARER.length()) {
            throw AuthExceptionFabric.createTokenNotFound();
        }
        return header.substring(BEARER.length());
    }

}

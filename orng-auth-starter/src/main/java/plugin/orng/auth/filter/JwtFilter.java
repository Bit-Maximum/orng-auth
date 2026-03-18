package plugin.orng.auth.filter;

import java.io.*;
import java.util.*;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.*;
import org.springframework.security.core.context.*;
import org.springframework.web.filter.*;

import plugin.orng.auth.*;
import plugin.orng.auth.handler.*;
import plugin.orng.auth.utils.*;
import plugin.orng.auth.validator.*;
import plugin.orng.errors.*;

@Slf4j
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtAccessTokenValidator validator;

    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    private final JwtParser jwtParser;

    /**
     * Фильтр JWT, который проверяет JWT-токен в заголовке Authorization
     * и устанавливает аутентификацию пользователя, если токен валиден.
     */
    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        log.trace("(1) Extracting " + JwtTokenExtractor.AUTH_HEADER + " out of request");
        String header = request.getHeader(JwtTokenExtractor.AUTH_HEADER);

        log.trace("(2) Extracting token out of " + JwtTokenExtractor.AUTH_HEADER + " header");
        if (header == null || !header.startsWith(JwtTokenExtractor.BEARER)) {
            log.trace("(!) Token with prefix " + JwtTokenExtractor.BEARER + " not found");
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(JwtTokenExtractor.BEARER.length());

        log.trace("(3) Validating token");
        try {
            if (!validator.isValid(token)) {
                log.trace("(!) Skip: Token not valid");
                filterChain.doFilter(request, response);
                return;
            }
        } catch (OrngException ex) {
            log.trace("(!) Exception caught during JWT validation");
            SecurityContextHolder.clearContext();
            authenticationEntryPoint.commence(
                request,
                response,
                new AuthenticationServiceException(ex.getMessage(), ex)
            );
            return;
        }

        log.trace("Token has been verified");
        // Если уже авторизован, то пропускаем фильтр
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }
        Principal principal = new Principal(jwtParser.extractUserId(token));
        List<SimpleGrantedAuthority> authorities = jwtParser.extractAuthorities(token);

        log.trace("Extracted authorities:");
        log.trace(authorities.toString());

        Authentication authentication = new UsernamePasswordAuthenticationToken(
            principal,
            null,
            authorities);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/auth/refresh");
    }

}

package plugin.orng.auth.handler;

import java.net.*;

import jakarta.annotation.*;
import jakarta.servlet.http.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.authorization.*;
import org.springframework.security.core.*;
import org.springframework.security.core.context.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.auth.*;
import plugin.orng.auth.handler.strategy.*;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class AuthenticationExceptionHandler {

    private final AuthorizationDeniedResolver resolver;

    @PostConstruct
    public void init() {
        log.info("Authentication Exception Handler initialised!");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(
        BadCredentialsException ex, HttpServletRequest request) {
        log.trace("(!) Неправильные логин или пароль");
        log.debug("Ошибка аутентификации", ex);
        ProblemDetail pd = AuthExceptionFabric.createInvalidCredentials().getBody();
        pd.setInstance(URI.create(request.getRequestURI()));
        return pd;
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ProblemDetail handleAccessDenied(
        AuthorizationDeniedException ex, HttpServletRequest request) {
        log.trace("(!) Authorization denied");
        log.debug("AuthorizationDeniedException", ex);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return resolver.resolve(auth).buildAnswer(request);
    }

}

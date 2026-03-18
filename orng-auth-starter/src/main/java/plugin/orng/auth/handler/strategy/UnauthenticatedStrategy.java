package plugin.orng.auth.handler.strategy;

import java.net.*;

import jakarta.servlet.http.*;
import lombok.extern.slf4j.*;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;

import plugin.orng.auth.*;

@Slf4j
public class UnauthenticatedStrategy implements AuthorizationDeniedStrategy {

    @Override
    public boolean supports(Authentication auth) {
        return auth == null
               || auth instanceof AnonymousAuthenticationToken
               || !auth.isAuthenticated();
    }

    @Override
    public ProblemDetail buildAnswer(HttpServletRequest request) {
        log.trace("Answering with InvalidToken exception");
        ProblemDetail pd = AuthExceptionFabric.createTokenNotFound().getBody();
        pd.setInstance(URI.create(request.getRequestURI()));
        return pd;
    }

}

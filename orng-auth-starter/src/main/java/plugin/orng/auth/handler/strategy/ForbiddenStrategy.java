package plugin.orng.auth.handler.strategy;

import java.net.*;

import jakarta.servlet.http.*;
import lombok.extern.slf4j.*;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;

import plugin.orng.auth.*;

@Slf4j
public class ForbiddenStrategy implements AuthorizationDeniedStrategy {

    @Override
    public boolean supports(Authentication auth) {
        return auth != null
               && !(auth instanceof AnonymousAuthenticationToken)
               && !auth.isAuthenticated();
    }

    @Override
    public ProblemDetail buildAnswer(HttpServletRequest request) {
        log.trace("Answering with AccessDenied exception");
        ProblemDetail pd = AuthExceptionFabric.createAccessDenied().getBody();
        pd.setInstance(URI.create(request.getRequestURI()));
        return pd;
    }

}

package plugin.orng.auth.handler.strategy;

import jakarta.servlet.http.*;
import org.springframework.http.*;
import org.springframework.security.core.*;

public interface AuthorizationDeniedStrategy {

    boolean supports(Authentication auth);

    ProblemDetail buildAnswer(HttpServletRequest request);

}

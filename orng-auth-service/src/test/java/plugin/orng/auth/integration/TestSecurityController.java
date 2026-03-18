package plugin.orng.auth.integration;

import org.springframework.security.access.prepost.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.core.context.*;
import org.springframework.web.bind.annotation.*;

@RestController
class TestSecurityController {

    @GetMapping("/test/secured")
    public String secure() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || isAnonymous(auth)) {
            return "anonymous";
        }
        return auth.getName();
    }

    private boolean isAnonymous(Authentication auth) {
        return auth instanceof AnonymousAuthenticationToken
               || "anonymousUser".equals(auth.getName());
    }

    @GetMapping("/test/public")
    public String publicMethod() {
        return "public";
    }

    @GetMapping("/test/authenticated")
    @PreAuthorize("isAuthenticated()")
    public String authenticatedMethod() {
        return "authenticated";
    }

    @GetMapping("/test/admin")
    @PreAuthorize("hasRole('OFFICE_HEAD')")
    public String adminMethod() {
        return "admin";
    }

}

package plugin.orng.auth.controller;

import lombok.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class DemoController {

    @GetMapping("/public")
    public String publicMethod() {
        return "public";
    }

    @GetMapping("/authenticated")
    @PreAuthorize("isAuthenticated()")
    public String authenticatedMethod() {
        return "authenticated";
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('OFFICE_HEAD')")
    public String adminMethod() {
        return "admin";
    }

}

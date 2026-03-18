package plugin.orng.auth.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class TestPingController {

    @GetMapping("/ping")
    ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

}

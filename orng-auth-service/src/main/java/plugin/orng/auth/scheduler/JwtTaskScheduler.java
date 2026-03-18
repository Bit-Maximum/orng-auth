package plugin.orng.auth.scheduler;

import lombok.*;
import lombok.extern.slf4j.*;
import net.javacrumbs.shedlock.spring.annotation.*;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.*;

import plugin.orng.auth.service.base.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTaskScheduler {

    private final AuthenticationService authenticationService;

    @Scheduled(
        cron = "${orng.auth.scheduler.delete-expired-tokens-cron-moscow-timezone}",
        zone = "Europe/Moscow")
    @SchedulerLock(
        name = "deleteExpiredTokens",
        lockAtMostFor = "PT60S",
        lockAtLeastFor = "PT15S")
    public void deleteExpiredTokens() {
        log.info("(S) Start deleting expired tokens");

        authenticationService.deleteExpiredTokens();
        log.info("(S) Successfully finished delete expired tokens");
    }

}

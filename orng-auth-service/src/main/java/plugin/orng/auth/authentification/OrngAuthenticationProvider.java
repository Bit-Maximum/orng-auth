package plugin.orng.auth.authentification;

import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.stereotype.*;

import plugin.orng.auth.*;
import plugin.orng.auth.entity.*;
import plugin.orng.auth.repository.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrngAuthenticationProvider implements AuthenticationProvider {

    private final UsersRepository usersRepository;

    private final CredentialsRepository credentialsRepository;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        log.trace("(0/4) Start authentification for user: '{}'", authentication.getName());
        String username = authentication.getName();
        String password = (String) authentication.getCredentials();

        log.trace("(1/4) Searching for user");
        UserEntity user = usersRepository.findByUsername(username)
            .orElseThrow(AuthExceptionFabric::createInvalidCredentials);

        log.trace("(2/4) Check user's salt");
        String salt = credentialsRepository.findLatestSaltByUserId(user.getId())
            .orElseThrow(AuthExceptionFabric::createInvalidCredentials);

        if (!credentialsRepository.existsByUserIdAndHash(
            user.getId(), BCrypt.hashpw(password, salt))) {
            log.trace("(!) Valid credentials not found");
            throw AuthExceptionFabric.createInvalidCredentials();
        }

        log.trace("(4/4) Successful authorization");
        Principal principal = new Principal(user.getId());

        return new UsernamePasswordAuthenticationToken(principal, null, user.getRoles());

    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

}

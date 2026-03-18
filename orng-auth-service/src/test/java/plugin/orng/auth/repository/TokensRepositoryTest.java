package plugin.orng.auth.repository;

import java.time.*;
import java.time.temporal.*;
import java.util.*;

import org.springframework.beans.factory.annotation.*;
import org.springframework.transaction.annotation.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.auth.*;
import plugin.orng.auth.entity.*;

@Transactional
class TokensRepositoryTest extends AbstractTest {

    @Autowired
    private TokensRepository tokensRepository;

    private Instant now;

    private Instant future;

    @Autowired
    private UsersRepository usersRepository;

    @BeforeEach
    void setUp() {
        now = Instant.now();
        Instant past = now.minusSeconds(3600);
        future = now.plusSeconds(3600);

        UserEntity user = new UserEntity();
        user.setRoles(Set.of());
        user.setUsername("admin");

        tokensRepository.deleteAll();

        TokenEntity token1 = new TokenEntity();
        token1.setExpiredAt(past);
        token1.setUser(user);
        token1.setAccessJti(UUID.randomUUID());
        token1.setRefreshJti(UUID.randomUUID());
        token1.setIssuedAt(now);

        TokenEntity token2 = new TokenEntity();
        token2.setExpiredAt(future);
        token2.setUser(user);
        token2.setAccessJti(UUID.randomUUID());
        token2.setRefreshJti(UUID.randomUUID());
        token2.setIssuedAt(now);

        usersRepository.save(user);
        tokensRepository.saveAll(Arrays.asList(token1, token2));
    }

    @Test
    void testFindOneById() {
        List<TokenEntity> tokens = tokensRepository.findAll();
        assertThat(tokens).hasSize(2);

        int updatedCount = tokensRepository.deleteAllExpired(now);

        assertThat(updatedCount).isEqualTo(1);

        tokens = tokensRepository.findAll();
        assertThat(tokens).hasSize(1);

        Instant expected = future.truncatedTo(ChronoUnit.SECONDS);
        Instant actual = tokens.getFirst().getExpiredAt().truncatedTo(ChronoUnit.SECONDS);
        assertThat(actual).isEqualTo(expected);
    }

}
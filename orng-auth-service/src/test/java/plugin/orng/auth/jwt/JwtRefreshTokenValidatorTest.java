package plugin.orng.auth.jwt;

import java.time.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.*;
import plugin.orng.auth.config.*;
import plugin.orng.auth.entity.*;
import plugin.orng.auth.repository.*;
import plugin.orng.auth.utils.*;
import plugin.orng.auth.validator.*;

@ExtendWith(MockitoExtension.class)
class JwtRefreshTokenValidatorTest {

    private static final String TOKEN = "JSON.WEB.Token";

    @Mock
    JwtParser jwtParser;

    @Mock
    JwtVerificationProperties properties;

    @Mock
    JwtValidator jwtValidator;

    @Mock
    TokensRepository tokensRepository;

    @InjectMocks
    JwtRefreshTokenValidator refreshValidator;

    private UserEntity user;

    private UUID tokenId;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setId(42L);
        tokenId = UUID.randomUUID();
    }

    @Test
    void shouldTrueOnValidToken() {
        TokenEntity token = new TokenEntity();
        token.setUser(user);

        when(properties.getJwtIssuer()).thenReturn("test-issuer");

        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.REFRESH);
        when(jwtParser.extractJti(TOKEN)).thenReturn(tokenId);

        when(jwtValidator.isTokenExpired(TOKEN)).thenReturn(false);
        when(tokensRepository.findByRefreshJti(eq(tokenId), any(Instant.class)))
            .thenReturn(Optional.of(token));

        assertThat(refreshValidator.isValid(TOKEN, user)).isTrue();
    }

    @Test
    void shouldFalseOnExpiredToken() {
        TokenEntity token = new TokenEntity();
        token.setUser(user);

        when(properties.getJwtIssuer()).thenReturn("test-issuer");

        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.REFRESH);

        when(jwtValidator.isTokenExpired(TOKEN)).thenReturn(true);

        assertThat(refreshValidator.isValid(TOKEN, user)).isFalse();
    }

    @Test
    void shouldFalseOnWrongTokenType() {
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.ACCESS);

        assertThat(refreshValidator.isValid(TOKEN, user)).isFalse();
    }

    @Test
    void shouldFalseOnWrongTokenIssuer() {
        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(properties.getJwtIssuer()).thenReturn("another-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.REFRESH);

        assertThat(refreshValidator.isValid(TOKEN, user)).isFalse();
    }

    @Test
    void shouldFalseOnTokenNotFoundInRepository() {
        TokenEntity token = new TokenEntity();
        token.setUser(user);

        when(properties.getJwtIssuer()).thenReturn("test-issuer");

        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.REFRESH);
        when(jwtParser.extractJti(TOKEN)).thenReturn(tokenId);

        when(jwtValidator.isTokenExpired(TOKEN)).thenReturn(false);
        when(tokensRepository.findByRefreshJti(eq(tokenId), any(Instant.class)))
            .thenReturn(Optional.empty());

        assertThat(refreshValidator.isValid(TOKEN, user)).isFalse();
    }

    @Test
    void shouldFalseOnWrongUserHoldingJwt() {
        UserEntity realUser = new UserEntity();
        realUser.setId(1L);

        TokenEntity token = new TokenEntity();
        token.setUser(realUser);

        when(properties.getJwtIssuer()).thenReturn("test-issuer");

        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.REFRESH);
        when(jwtParser.extractJti(TOKEN)).thenReturn(tokenId);

        when(jwtValidator.isTokenExpired(TOKEN)).thenReturn(false);
        when(tokensRepository.findByRefreshJti(eq(tokenId), any(Instant.class)))
            .thenReturn(Optional.of(token));

        assertThat(refreshValidator.isValid(TOKEN, user)).isFalse();
    }

}
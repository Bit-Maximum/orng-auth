package plugin.orng.auth.validator;

import java.time.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.utils.*;

@ExtendWith(MockitoExtension.class)
class JwtValidatorTest {

    private static final String TOKEN = "JSON.WEB.Token";

    @Mock
    JwtParser jwtParser;

    @InjectMocks
    JwtValidator validator;

    @Test
    void shouldFalseOnValidToken() {
        when(jwtParser.extractExpiration(TOKEN)).thenReturn(Instant.now().plusSeconds(3600));
        assertThat(validator.isTokenExpired(TOKEN)).isFalse();
    }

    @Test
    void shouldTrueOnExpiredToken() {
        when(jwtParser.extractExpiration(TOKEN)).thenReturn(Instant.now().minusSeconds(3600));
        assertThat(validator.isTokenExpired(TOKEN)).isTrue();
    }

}
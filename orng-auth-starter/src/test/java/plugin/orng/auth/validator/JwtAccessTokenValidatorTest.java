package plugin.orng.auth.validator;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.*;
import plugin.orng.auth.config.*;
import plugin.orng.auth.utils.*;

@ExtendWith(MockitoExtension.class)
class JwtAccessTokenValidatorTest {

    private static final String TOKEN = "JSON.WEB.Token";

    @Mock
    JwtParser jwtParser;

    @Mock
    JwtVerificationProperties properties;

    @Mock
    JwtValidator jwtValidator;

    @InjectMocks
    JwtAccessTokenValidator accessValidator;

    @Test
    void shouldTrueOnValidToken() {
        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(properties.getJwtIssuer()).thenReturn("test-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.ACCESS);
        when(jwtValidator.isTokenExpired(TOKEN)).thenReturn(false);

        assertThat(accessValidator.isValid(TOKEN)).isTrue();
    }

    @Test
    void shouldFalseOnExpiredToken() {
        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(properties.getJwtIssuer()).thenReturn("test-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.ACCESS);
        when(jwtValidator.isTokenExpired(TOKEN)).thenReturn(true);

        assertThat(accessValidator.isValid(TOKEN)).isFalse();
    }

    @Test
    void shouldFalseOnWrongTokenType() {
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.REFRESH);

        assertThat(accessValidator.isValid(TOKEN)).isFalse();
    }

    @Test
    void shouldFalseOnWrongTokenIssuer() {
        when(jwtParser.extractIssuer(TOKEN)).thenReturn("test-issuer");
        when(properties.getJwtIssuer()).thenReturn("another-issuer");
        when(jwtParser.extractTokenType(TOKEN)).thenReturn(JwtTypes.ACCESS);

        assertThat(accessValidator.isValid(TOKEN)).isFalse();
    }

}
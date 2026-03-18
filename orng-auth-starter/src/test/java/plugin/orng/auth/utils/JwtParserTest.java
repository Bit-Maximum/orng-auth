package plugin.orng.auth.utils;

import java.security.*;
import java.security.interfaces.*;
import java.time.*;
import java.time.temporal.*;
import java.util.*;

import io.jsonwebtoken.*;
import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.*;
import plugin.orng.errors.*;

@ExtendWith(MockitoExtension.class)
class JwtParserTest {

    private static KeyPair keyPair;

    private static UUID realJti;

    @Mock
    JwtVerificationKeyProvider verificationKeyProvider;

    JwtParser jwtParser;

    @BeforeAll
    static void generateKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();

        realJti = UUID.randomUUID();
    }

    @BeforeEach
    void setUp() {
        when(verificationKeyProvider.publicKey()).thenReturn((RSAPublicKey) keyPair.getPublic());
        jwtParser = new JwtParser(verificationKeyProvider);
    }

    private String generateToken(Instant now, Instant expiration, JwtTypes tokenType) {
        JwtBuilder builder = Jwts.builder()
            .id(realJti.toString())
            .subject("username")
            .issuer("test-issuer")
            .claim("user_id", 1)
            .claim("token_type", tokenType)
            .claim(
                "authorities",
                List.of("ROLE_ADMIN"))
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiration))
            .signWith(keyPair.getPrivate());
        return builder.compact();
    }

    @Test
    void shouldExtractAllClaimsFromValidToken() {
        Instant now = Instant.now();
        Instant realExpiration = now.plusSeconds(300);
        String token = generateToken(now, realExpiration, JwtTypes.ACCESS);

        Long userId = jwtParser.extractUserId(token);
        String issuer = jwtParser.extractIssuer(token);
        String username = jwtParser.extractUsername(token);
        JwtTypes tokenType = jwtParser.extractTokenType(token);
        UUID jti = jwtParser.extractJti(token);
        Instant expiration = jwtParser.extractExpiration(token);

        assertThat(userId).isEqualTo(1);
        assertThat(issuer).isEqualTo("test-issuer");
        assertThat(username).isEqualTo("username");
        assertThat(tokenType).isEqualTo(JwtTypes.ACCESS);
        assertThat(jti).isEqualTo(realJti);
        assertThat(expiration).isEqualTo(realExpiration.truncatedTo(ChronoUnit.SECONDS));
    }

    @Test
    void shouldThrowErrorOnExpiredToken() {
        Instant now = Instant.now();
        Instant realExpiration = now.plusSeconds(0);
        String token = generateToken(now, realExpiration, JwtTypes.ACCESS);

        assertThatThrownBy(() -> jwtParser.extractUserId(token))
            .isInstanceOf(OrngException.class)
            .hasMessageContainingAll(
                "Invalid token",
                "Токен просрочен или неверного формата.",
                "status=401");
    }

    @Test
    void shouldThrowErrorOnInvalidToken() {
        String token = "eyJhbGciOiJSUzI1NiJ9.eyJqdGkiOaWOTY3Mzg3fQ.VjOaRfq_7Z9d9NdCmZEHrdFE0yw";

        assertThatThrownBy(() -> jwtParser.extractUserId(token))
            .isInstanceOf(OrngException.class)
            .hasMessageContainingAll(
                "Invalid token",
                "Токен просрочен или неверного формата.",
                "status=401");
    }

}
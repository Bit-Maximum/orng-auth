package plugin.orng.auth.jwt;

import java.security.*;
import java.security.interfaces.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.config.*;
import plugin.orng.auth.entity.*;

@ExtendWith(MockitoExtension.class)
class JwtProviderTest {

    static RSAPrivateKey privateKey;

    @Mock
    JwtSigningKeyProvider keyProvider;

    @Mock
    JwtSigningProperties properties;

    @InjectMocks
    JwtProvider jwtProvider;

    @BeforeAll
    static void generateKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        privateKey = (RSAPrivateKey) generator.generateKeyPair().getPrivate();
    }

    @BeforeEach
    void setUp() {
        when(keyProvider.getPrivateKey()).thenReturn(privateKey);
    }

    @Test
    void shouldGenerateValidAccessToken() {
        UserEntity user = new UserEntity();
        user.setId(42L);
        user.setUsername("test-user");
        user.setRoles(Set.of(new RoleEntity(1L, "ROLE_DEFAULT")));

        UUID jti = UUID.randomUUID();

        String token = jwtProvider.generateAccessToken(user, jti);

        assertThat(token).isNotBlank();
    }

    @Test
    void shouldGenerateValidRefreshToken() {
        UserEntity user = new UserEntity();
        user.setId(42L);
        user.setUsername("test-user");
        user.setRoles(Set.of(new RoleEntity(1L, "ROLE_DEFAULT")));

        UUID jti = UUID.randomUUID();

        String token = jwtProvider.generateRefreshToken(user, jti);

        assertThat(token).isNotBlank();
    }

}
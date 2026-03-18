package plugin.orng.auth.service;

import java.time.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;
import org.springframework.http.*;
import org.springframework.security.authentication.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.auth.config.*;
import plugin.orng.auth.dto.request.*;
import plugin.orng.auth.dto.response.*;
import plugin.orng.auth.entity.*;
import plugin.orng.auth.jwt.*;
import plugin.orng.auth.repository.*;
import plugin.orng.auth.utils.*;
import plugin.orng.auth.validator.*;
import plugin.orng.errors.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    private static final String AUTH_HEADER = "Bearer access-token";

    private static final String TOKEN = "access-token";

    @Mock
    JwtSigningProperties properties;

    @Mock
    AuthenticationManager authenticationManager;

    @Mock
    JwtProvider jwtProvider;

    @Mock
    UsersRepository usersRepository;

    @Mock
    TokensRepository tokensRepository;

    @Mock
    JwtParser jwtParser;

    @Mock
    JwtRefreshTokenValidator refreshTokenValidator;

    @Mock
    JwtAccessTokenValidator accessTokenValidator;

    @InjectMocks
    private AuthenticationServiceImpl service;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setId(1L);
        user.setUsername("test");
    }

    /*
     * Authenticate
     */
    @Test
    void authenticate_shouldThrow_whenUserNotFound() {
        LoginRequestDto request =
            new LoginRequestDto("login", "pass");

        when(usersRepository.findByUsername("login"))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.authenticate(request))
            .isInstanceOf(RuntimeException.class);

        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void authenticate_shouldThrow_whenAuthenticationFails() {
        LoginRequestDto request =
            new LoginRequestDto("login", "pass");

        when(usersRepository.findByUsername("login"))
            .thenReturn(Optional.of(user));

        doThrow(new BadCredentialsException("bad"))
            .when(authenticationManager)
            .authenticate(any());

        assertThatThrownBy(() -> service.authenticate(request))
            .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void authenticate_shouldReturnTokens_andSaveToken_whenEveryThingIsFine() {
        LoginRequestDto request =
            new LoginRequestDto("login", "pass");

        when(usersRepository.findByUsername("login"))

            .thenReturn(Optional.of(user));

        when(jwtProvider.generateAccessToken(any(), any()))
            .thenReturn("access");

        when(jwtProvider.generateRefreshToken(any(), any()))
            .thenReturn("refresh");

        AuthenticationResponseDto response =
            service.authenticate(request);

        assertThat(response.getAccessToken()).isEqualTo("access");
        assertThat(response.getRefreshToken()).isEqualTo("refresh");

        verify(authenticationManager).authenticate(any());
        verify(tokensRepository).save(any(TokenEntity.class));
    }

    /*
     * Refresh
     */
    @Test
    void refreshToken_shouldThrow_whenUserNotFound() {
        String token = "Bearer token";

        when(jwtParser.extractUserId("token"))
            .thenReturn(1L);

        when(usersRepository.findById(1L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.refreshToken(token))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void refreshToken_shouldThrow_whenTokenInvalid() {
        String token = "Bearer token";

        when(jwtParser.extractUserId("token")).thenReturn(1L);
        when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
        when(refreshTokenValidator.isValid("token", user))
            .thenReturn(false);

        assertThatThrownBy(() -> service.refreshToken(token))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void refreshToken_shouldGenerateNewTokens_andSoftDeleteOld() {
        String token = "Bearer token";
        UUID oldJti = UUID.randomUUID();

        when(jwtParser.extractUserId("token")).thenReturn(1L);
        when(jwtParser.extractJti("token")).thenReturn(oldJti);

        when(usersRepository.findById(1L))
            .thenReturn(Optional.of(user));

        when(refreshTokenValidator.isValid("token", user))
            .thenReturn(true);

        when(jwtProvider.generateAccessToken(any(), any()))
            .thenReturn("new-access");

        when(jwtProvider.generateRefreshToken(any(), any()))
            .thenReturn("new-refresh");

        ResponseEntity<AuthenticationResponseDto> response =
            service.refreshToken(token);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getAccessToken()).isEqualTo("new-access");

        verify(tokensRepository)
            .softDeleteByRefreshJti(eq(oldJti), any());

        verify(tokensRepository).save(any(TokenEntity.class));
    }

    /*
     * Logout All
     */
    @Test
    void logoutAll_shouldRevokeAllUserTokens() {
        Long userId = 42L;

        when(accessTokenValidator.isValid(TOKEN)).thenReturn(true);
        when(jwtParser.extractUserId(TOKEN)).thenReturn(userId);

        service.logoutAll(AUTH_HEADER);

        verify(tokensRepository).softDeleteByUserId(
            eq(userId),
            any(Instant.class)
        );
    }

    @Test
    void logoutAll_shouldThrow_whenTokenInvalid() {
        when(accessTokenValidator.isValid(TOKEN)).thenReturn(false);

        assertThatThrownBy(() ->
            service.logoutAll(AUTH_HEADER)
        ).isInstanceOf(OrngException.class)
            .hasMessageContainingAll("status=401");

        verifyNoInteractions(jwtParser);
        verify(tokensRepository, never())
            .softDeleteByUserId(any(), any());
    }

    /*
     * Logout
     */
    @Test
    void logout_shouldRevokeRefreshTokenByAccessJti() {
        UUID jti = UUID.randomUUID();

        when(accessTokenValidator.isValid(TOKEN)).thenReturn(true);
        when(jwtParser.extractJti(TOKEN)).thenReturn(jti);

        service.logout(AUTH_HEADER);

        verify(tokensRepository).softDeleteByAccessJti(
            eq(jti),
            any(Instant.class)
        );
    }

    @Test
    void logout_shouldThrow_whenTokenInvalid() {
        when(accessTokenValidator.isValid(TOKEN)).thenReturn(false);

        assertThatThrownBy(() ->
            service.logout(AUTH_HEADER)
        ).isInstanceOf(OrngException.class)
            .hasMessageContainingAll("status=401");

        verifyNoInteractions(jwtParser);
        verify(tokensRepository, never())
            .softDeleteByAccessJti(any(), any());
    }

}

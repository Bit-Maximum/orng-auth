package plugin.orng.auth.authentification;

import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.crypto.bcrypt.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.entity.*;
import plugin.orng.auth.repository.*;
import plugin.orng.errors.*;

@ExtendWith(MockitoExtension.class)
class OrngAuthenticationProviderTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private CredentialsRepository credentialsRepository;

    @InjectMocks
    private OrngAuthenticationProvider authenticationProvider;

    @Test
    void shouldAuthenticateSuccessfullyWithValidCredentials() {
        String username = "testUser";
        String password = "testPassword";
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername(username);
        String salt = BCrypt.gensalt();

        when(usersRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(credentialsRepository.findLatestSaltByUserId(user.getId())).thenReturn(Optional.of(salt));
        when(credentialsRepository.existsByUserIdAndHash(
            user.getId(),
            BCrypt.hashpw(password, salt))).thenReturn(true);

        Authentication authentication = authenticationProvider
            .authenticate(new UsernamePasswordAuthenticationToken(username, password));

        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
    }

    @Test
    void shouldThrowExceptionOnInvalidSalt() {
        String password = "testPassword";

        assertThatThrownBy(() -> BCrypt.hashpw(password, "$2a$10$randomSalt"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContainingAll("Invalid salt");
    }

    @Test
    void shouldThrowExceptionWithInvalidCredentials() {
        String username = "testUser";
        String password = "wrongPassword";
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername(username);
        String salt = BCrypt.gensalt();

        when(usersRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(credentialsRepository.findLatestSaltByUserId(user.getId())).thenReturn(Optional.of(salt));

        assertThatThrownBy(() -> authenticationProvider.authenticate(
            new UsernamePasswordAuthenticationToken(username, password)))
            .isInstanceOf(OrngException.class)
            .hasMessageContainingAll("Invalid credentials", "Неверный логин или пароль.");
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        String username = "nonExistentUser";

        when(usersRepository.findByUsername(username)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationProvider.authenticate(
            new UsernamePasswordAuthenticationToken(username, "password")))
            .isInstanceOf(OrngException.class)
            .hasMessageContainingAll("Invalid credentials", "Неверный логин или пароль.");
    }

    @Test
    void shouldThrowExceptionWhenNoSaltFound() {
        String username = "testUser";
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername(username);

        when(usersRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(credentialsRepository.findLatestSaltByUserId(user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationProvider.authenticate(
            new UsernamePasswordAuthenticationToken(username, "password")))
            .isInstanceOf(OrngException.class)
            .hasMessageContainingAll("Invalid credentials", "Неверный логин или пароль.");
    }

}

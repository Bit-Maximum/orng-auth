package plugin.orng.auth;

import jakarta.servlet.http.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.errors.*;

class JwtTokenExtractorTest {

    @Test
    void shouldExtractTokenFromValidBearerHeader() {
        String header = "Bearer test.jwt.token";

        String token = JwtTokenExtractor.extractToken(header);

        assertThat(token).isEqualTo("test.jwt.token");
    }

    @Test
    void shouldThrowIfHeaderIsNull() {
        assertThatThrownBy(() ->
            JwtTokenExtractor.extractToken((String) null)
        ).isInstanceOf(OrngException.class)
            .hasMessageContainingAll("Missing token", "status=401");
    }

    @Test
    void shouldThrowIfHeaderDoesNotStartWithBearer() {
        assertThatThrownBy(() ->
            JwtTokenExtractor.extractToken("Basic abc.def")
        ).isInstanceOf(OrngException.class)
            .hasMessageContainingAll("Missing token", "status=401");
    }

    @Test
    void shouldThrowIfHeaderIsEmpty() {
        assertThatThrownBy(() ->
            JwtTokenExtractor.extractToken("")
        ).isInstanceOf(OrngException.class)
            .hasMessageContainingAll("Missing token", "status=401");
    }

    @Test
    void shouldReturnEmptyTokenIfBearerWithoutToken() {
        assertThatThrownBy(() ->
            JwtTokenExtractor.extractToken("Bearer ")
        ).isInstanceOf(OrngException.class)
            .hasMessageContainingAll("Missing token", "status=401");
    }

    @Test
    void shouldExtractTokenFromHttpServletRequest() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(JwtTokenExtractor.AUTH_HEADER))
            .thenReturn("Bearer jwt.token");

        String token = JwtTokenExtractor.extractToken(request);

        assertThat(token).isEqualTo("jwt.token");
    }

    @Test
    void shouldThrowIfAuthorizationHeaderMissing() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(JwtTokenExtractor.AUTH_HEADER))
            .thenReturn(null);

        assertThatThrownBy(() ->
            JwtTokenExtractor.extractToken(request)
        ).isInstanceOf(RuntimeException.class);
    }

    @Test
    void shouldThrowIfAuthorizationHeaderInvalid() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(JwtTokenExtractor.AUTH_HEADER))
            .thenReturn("Basic 123");

        assertThatThrownBy(() ->
            JwtTokenExtractor.extractToken(request)
        ).isInstanceOf(RuntimeException.class);
    }

}
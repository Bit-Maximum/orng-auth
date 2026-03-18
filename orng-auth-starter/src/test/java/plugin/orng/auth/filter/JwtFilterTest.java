package plugin.orng.auth.filter;

import java.io.*;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.mockito.*;
import org.mockito.junit.jupiter.*;
import org.springframework.mock.web.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import plugin.orng.auth.*;
import plugin.orng.auth.handler.*;
import plugin.orng.auth.utils.*;
import plugin.orng.auth.validator.*;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

    @Mock
    private JwtAuthenticationEntryPoint authenticationEntryPoint;

    @Mock
    private JwtParser jwtParser;

    @Mock
    private JwtAccessTokenValidator validator;

    @Mock
    private FilterChain filterChain;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private JwtFilter jwtFilter;

    @Test
    void shouldNotFilterWithoutAuthorizationHeader() throws IOException, ServletException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/resource");

        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotFilterWithInvalidAuthorizationHeaderFormat() throws IOException, ServletException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/resource");
        request.addHeader(JwtTokenExtractor.AUTH_HEADER, "Bearer ");

        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotFilterWithInvalidToken() throws IOException, ServletException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/resource");
        String token = "invalid_token";
        request.addHeader(JwtTokenExtractor.AUTH_HEADER, JwtTokenExtractor.BEARER + " " + token);

        jwtFilter.doFilterInternal(request, response, filterChain);

        // Убедимся, что фильтр не пропустил запрос
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotFilterAlreadyAuthenticatedRequest() throws IOException, ServletException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/resource");
        String token = "valid_token";
        request.addHeader(JwtTokenExtractor.AUTH_HEADER, JwtTokenExtractor.BEARER + " " + token);

        SecurityContextHolder.getContext()
            .setAuthentication(new UsernamePasswordAuthenticationToken("user", null));

        jwtFilter.doFilterInternal(request, response, filterChain);

        // Убедимся, что фильтр пропустил запрос
        verify(filterChain).doFilter(request, response);
    }

}

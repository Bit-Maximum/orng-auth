package plugin.orng.auth.controller;

import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.mock.mockito.*;
import org.springframework.http.*;
import org.springframework.security.test.context.support.*;
import org.springframework.test.web.servlet.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;

import plugin.orng.auth.*;
import plugin.orng.auth.dto.request.*;
import plugin.orng.auth.dto.response.*;
import plugin.orng.auth.service.base.*;

@AutoConfigureMockMvc
class AuthenticationControllerTest extends AbstractTest {

    private final String jwtAccess = "eyJhbGciOiJSUzI1NiJ9.eyJqdGkiOiI3ZjMzNjM0Ny0wMzk0LTQ1" +
                                     "NzktYjFiMy0zNDI0YzVhYmUwNDEiLCJzdWIiOiJ1c2VyMDEiLCJpc" +
                                     "3MiOiJvcm5nLWF1dGgiLCJ1c2VyX2lkIjo3LCJ0b2tlbl90eXBlIj" +
                                     "oiQUNDRVNTIiwiYXV0aG9yaXRpZXMiOlsiUk9MRV9NQU5BR0VSIl0" +
                                     "sImlhdCI6MTc3MjgwODc5MCwiZXhwIjoxNzgyODA4Nzg5fQ.c8Xzr" +
                                     "AwyQuR18dEraCi0nck-1rnwsFnyj-sc5PpARIyx7KF9uJe0wC17Pb" +
                                     "mzm2UNB6SVWlUr97kNjB2OVab1fcWv-XoEBxYqAxx9P3C-9XMwAx8" +
                                     "vS4erNvzgp08260kfwOWVbkMFrNbWmZYiCSyOCwBXqmWo3D69FXEQ" +
                                     "u3re48zXzQpNjIDO3PoxJarfg6c6XbWrQqdvqzc0eRwVNj1HsEPwj" +
                                     "BtQPAy-f0WIJENy0c47pz7zoe-g5hRkRgn8OyAUtrlts5sXn3PXH5" +
                                     "LHS2CtBdRpqe4XIGC4gHkt7z9FGm7q4HLDhOehIHs0NdTK3cmmXGG" +
                                     "2ObUZOdxnQjIdnHlvGw";

    private final String jwtRefresh = "eyJhbGciOiJSUzI1NiJ9.eyJqdGkiOiJmYjUyOTc5My05ODE2LTR" +
                                      "kMTYtYjJmMC05NTU2MmViNjNhZGIiLCJzdWIiOiJ1c2VyMDEiLCJ" +
                                      "pc3MiOiJvcm5nLWF1dGgiLCJ1c2VyX2lkIjo3LCJ0b2tlbl90eXB" +
                                      "lIjoiUkVGUkVTSCIsImlhdCI6MTc3MjgwODc5MCwiZXhwIjoxNzg" +
                                      "yODA4Nzg5fQ.Fpa_AsOrhs6zqgHgrohrptbodABd9F7MT8k8DtNf" +
                                      "KLxXBy8HNOz5fc9Q0lGm5wKVNXhg_CF8SNiFKAan0hwXapTifVLK" +
                                      "C2PH0IdsZVqEdY3VVQjmKai15dr4LEx8UUVI0nZdefHklb-nEmoX" +
                                      "9c92a-_MsIx0ut85cGpNlWQPyRGk6qo6wG-iQ7b7OilxUjVZySqm" +
                                      "C5vX-vN3FOJXE4ZAOBfgtIPcYOv39hc8eRlt0SdVi6TgFH3U2MRe" +
                                      "MQ4O9bhyHyMI5ysePZWZFbhP8Lzcr6NStoeyY5Rzg7bKgk0Egvmr" +
                                      "MYgtxorbRaY7CSQCZ3627WoWpNKV_4y6MS432LwDDQ";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthenticationService authenticationService;

    /*
     * Login
     */
    @Test
    void login_shouldReturnTokens() throws Exception {
        LoginRequestDto request =
            new LoginRequestDto("login", "password");

        AuthenticationResponseDto response =
            new AuthenticationResponseDto("access", "refresh");

        when(authenticationService.authenticate(any()))
            .thenReturn(response);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").value("access"))
            .andExpect(jsonPath("$.refreshToken").value("refresh"));
    }

    @Test
    void login_shouldReturn400_whenInvalidRequest() throws Exception {
        LoginRequestDto request =
            new LoginRequestDto("", "");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void login_shouldReturn404_whenInvalidCredentials() throws Exception {
        LoginRequestDto request =
            new LoginRequestDto("login", "password");

        when(authenticationService.authenticate(any()))
            .thenThrow(AuthExceptionFabric.createInvalidCredentials());

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound());
    }

    /*
     * Refresh
     */
    @Test
    void refresh_shouldReturnNewTokens() throws Exception {
        AuthenticationResponseDto response =
            new AuthenticationResponseDto(jwtAccess, jwtRefresh);

        when(authenticationService.refreshToken("Bearer " + jwtRefresh))
            .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(post("/auth/refresh")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtRefresh))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").value(jwtAccess))
            .andExpect(jsonPath("$.refreshToken").value(jwtRefresh));
    }

    @Test
    void refresh_shouldReturn400_whenNoAuthorizationHeader() throws Exception {
        mockMvc.perform(post("/auth/refresh"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_shouldReturn401_whenTokenInvalid() throws Exception {
        when(authenticationService.refreshToken(any()))
            .thenThrow(AuthExceptionFabric.createInvalidToken());

        mockMvc.perform(post("/auth/refresh")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token"))
            .andExpect(status().isUnauthorized());
    }

    /*
     * Logout All
     */
    @Test
    @WithMockUser
    void logoutAll_shouldReturn204() throws Exception {
        mockMvc.perform(post("/auth/logout/all")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtAccess))
            .andExpect(status().isNoContent());
    }

    @Test
    void logoutAll_shouldReturn401_whenNoTokenFound() throws Exception {
        mockMvc.perform(post("/auth/logout/all"))
            .andExpect(status().isUnauthorized());

        verifyNoInteractions(authenticationService);
    }

    /*
     * Logout
     */
    @Test
    @WithMockUser
    void logout_shouldReturn204() throws Exception {
        mockMvc.perform(post("/auth/logout")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtAccess))
            .andExpect(status().isNoContent());
    }

    @Test
    void logout_shouldReturn401_whenNoTokenFound() throws Exception {
        mockMvc.perform(post("/auth/logout"))
            .andExpect(status().isUnauthorized());

        verifyNoInteractions(authenticationService);
    }

}
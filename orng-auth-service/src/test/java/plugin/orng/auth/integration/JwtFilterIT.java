package plugin.orng.auth.integration;

import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.test.web.servlet.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;

import plugin.orng.auth.*;

@AutoConfigureMockMvc
class JwtFilterIT extends AbstractTest {

    private final String jwt = "eyJhbGciOiJSUzI1NiJ9.eyJqdGkiOiIxOTFjZTYxMy1iMWY2L" +
                               "TRlMmMtOGY2Ni1hNTg5ZTM2YTc4ZWIiLCJzdWIiOiJ1c2VyIiw" +
                               "iaXNzIjoib3JuZy1hdXRoIiwidXNlcl9pZCI6MywidG9rZW5fd" +
                               "HlwZSI6IkFDQ0VTUyIsImF1dGhvcml0aWVzIjpbIlJPTEVfTUF" +
                               "OQUdFUiJdLCJpYXQiOjE3NzAwOTg4NDEsImV4cCI6MjY3MDA5O" +
                               "Dg0MH0.SkKCPgO5ffwupUvsdKe-N7qZ_ebilCG5ktw5VnPlzx1" +
                               "DsMO_gQZE2JCnd-A7nZvIW7UqnO6W6_5SgmmZFjKTnAOa0x_ET" +
                               "nMxoevba6tczzqL_BGJSksmlMZSATFb_-xP28O-WEHZxgI5Zko" +
                               "aS-TNYXwOwxJ3Fx5_C7H3Nvck_77PRfkFHdu6NDvV_1eHZTNmp" +
                               "XUEjKm4bgZOOEkV8hvGQXuLgnLh4fUBU_G4VyJSzQTlkcyGksH" +
                               "iv-FDscW8QiK-UGonDZPNSTyPNzobCElccszy-5NDEmaTCpPVW" +
                               "ntT8H9bpDB3lfOI7KsXB1SW-4zGsZKjfegTZMNgC2zvAxW1bg";

    private final String invalidToken = "eyJhbGciOiJSUzI1NiJ9.eyJqdGkiOiIxOTFjZTYxMy1iMWY2L" +
                                        "TRlMmMtOGY2Ni1hNTg5ZTM2YTc4ZWIiLCJzdWIiOiJ1c2VyIiw" +
                                        "iaXNzIjoib3JuZy1hdXRoIiwidXNlcl9pZCI6MywidG9rZW5fd" +
                                        "HlwZSI6IkFDQ0VTUyIsImF1dGh7vcml0aWVzIjpbIlPTEVfTUF" +
                                        "OQUdFUiJdLCJpYXQiOjE3NzAwTg4N5DEsImV4cCI6MjY3MDA5O" +
                                        "Dg0MH0.SkKCPgO5ffwupUvsdKe-N7q7Z_ebilC5ktw5VnPlzx1" +
                                        "DsMO_gQZE2JCnd-A7nZvIW7UqnO6W6_5SgmmZFjKTnAOa0x_ET" +
                                        "nMxoevba6tczzqL_BGJSksmlMZSATFb_-xP28O-WEHZxgI5Zko" +
                                        "aS-TNYXwOwxJ3Fx5_C7H3Nvck_77PRfkFHdu6NDvV_1eHZTNmp" +
                                        "XUEjKm4bgZOOEkV8hvGQXuLgnLh4fUBU_G4VyJSzQTlkcyGksH" +
                                        "iv-FDscW8QiK-UGonDZPNSTyPNzobCElccszy-5NDEmaTCpPVW" +
                                        "ntT8H9bpDB3lfOI7KsXB1SW-4zGsZKjfegTZMNgC2zvAxW1bg";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldPassWithoutAuthorizationHeader() throws Exception {
        mockMvc.perform(get("/test/secured"))
            .andExpect(status().isOk())
            .andExpect(content().string("anonymous"));
    }

    @Test
    void shouldPassWithInvalidHeader() throws Exception {
        mockMvc.perform(get("/test/secured")
                .header(JwtTokenExtractor.AUTH_HEADER, "JWT " + invalidToken))
            .andExpect(status().isOk())
            .andExpect(content().string("anonymous"));
    }

    @Test
    void shouldThrow401WithInvalidToken() throws Exception {
        mockMvc.perform(get("/test/secured")
                .header(JwtTokenExtractor.AUTH_HEADER, "Bearer " + invalidToken))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAuthenticateWithValidToken() throws Exception {
        mockMvc.perform(get("/test/secured")
                .header(JwtTokenExtractor.AUTH_HEADER, "Bearer " + jwt))
            .andExpect(status().isOk())
            .andExpect(content().string("Principal(id=3)"));
    }

}

package plugin.orng.auth.integration;

import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;

import plugin.orng.auth.*;

@AutoConfigureMockMvc
class AuthorizationIT extends AbstractTest {

    private final String jwtAdmin = "eyJhbGciOiJSUzI1NiJ9.eyJqdGkiOiJjYWJhMzQyMC1kZjViLTQ4" +
                                    "MGYtYjVhMi04YmMxZjg5ZDQzY2QiLCJzdWIiOiJhZG1pbjEiLCJpc" +
                                    "3MiOiJvcm5nLWF1dGgiLCJ1c2VyX2lkIjo1LCJ0b2tlbl90eXBlIj" +
                                    "oiQUNDRVNTIiwiYXV0aG9yaXRpZXMiOlsiUk9MRV9BRE1JTiIsIlJ" +
                                    "PTEVfT0ZGSUNFX0hFQUQiXSwiaWF0IjoxNzcyODA1MzM1LCJleHAi" +
                                    "OjI3NzI4MDUzMzR9.W9iRaw-0XOtzxLGOiOeViWDJwOBsm6EFYbFG" +
                                    "hDezR06ScjrnbEsRoqNEMQnf97eU5Sv7baeOSpPQrUPLMJHPde5nK" +
                                    "-8uME-JriY0PYv1miNlZQlI1-utZHzPYvyoWirlkPQ151Tk530YY0" +
                                    "6Y9yZUCMQIj_417V6qQOJXQUVdNQouXjnncyjtseSl8vp9OdNxEFm" +
                                    "CSV8PeWDf9AzAHjD_F356JS9P2mrET5W48iW4ZEVqFb5PdpbASz9N" +
                                    "H7iav2Zucyd7nHHqXoUricEQJCpAROJPIoeVbLdz1druhUAGH8fa1" +
                                    "2jNt_ipOgwV2epD91ErQnfPKYmlCJBY_Sb7ebECXQ";

    private final String jwtUser = "eyJhbGciOiJSUzI1NiJ9.eyJqdGkiOiIxOWMyYjg2Mi01NjQ4LTQzZ" +
                                   "DAtYmE0NC1mZDBiNjM5MTQ4M2MiLCJzdWIiOiJ1c2VyMDEiLCJpc3M" +
                                   "iOiJvcm5nLWF1dGgiLCJ1c2VyX2lkIjo3LCJ0b2tlbl90eXBlIjoiQ" +
                                   "UNDRVNTIiwiYXV0aG9yaXRpZXMiOlsiUk9MRV9NQU5BR0VSIl0sIml" +
                                   "hdCI6MTc3MjgwNTQ3MywiZXhwIjoyNzcyODA1NDcyfQ.cCB7ckcpZh" +
                                   "fc96PfDBhYr78Q_tVFS7-phuzjObLsCYr7JYqUVH8GdtqY7qYp-_Vu" +
                                   "dbJRV9zR2ObmwHc63LxPCOXQYe6pHqeed4Q3qlHo4zsIoIeFjEhVKM" +
                                   "29uwNFJuvsDEtkpguqxPXvwHukvobam1YhNE9FtM9ZTXgwo9q_syTK" +
                                   "kTD2NFdVZPvWACHhEhq76lpgzxtY33U5YJVtF0d7ljTyVRdxag1ppL" +
                                   "zcxf1nnBjQuE0q1R5uBGnVQp3ZGukiXxNsU3yV8hPEj1DaKagcefS7" +
                                   "XGr5ou_lulHtZCBYsn5-vsuSNuJungcdUv1LtqSS6JIPdTzscmjZZE" +
                                   "aCABrnOw";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn200() throws Exception {
        mockMvc.perform(get("/test/public"))
            .andExpect(status().isOk())
            .andExpect(content().string("public"));
    }

    @Test
    void shouldReturn401_withoutJwt() throws Exception {
        mockMvc.perform(get("/test/authenticated"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.instance").value("/test/authenticated"));
    }

    @Test
    void shouldReturn403_withAuthenticatedUserWithoutRole() throws Exception {
        mockMvc.perform(get("/test/admin")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUser))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403))
            .andExpect(jsonPath("$.instance").value("/test/admin"));
    }

    @Test
    void shouldReturn200_withRequiredRole() throws Exception {
        mockMvc.perform(get("/test/admin")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtAdmin))
            .andExpect(status().isOk())
            .andExpect(content().string("admin"));
    }

    @Test
    void shouldReturn401_withBrokenToken() throws Exception {
        mockMvc.perform(get("/test/admin")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.token.value"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.instance").value("/test/admin"));
    }

}

package plugin.orng.auth.handler;

import java.io.*;
import java.net.*;

import com.fasterxml.jackson.databind.*;
import jakarta.servlet.http.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.http.*;
import org.springframework.security.core.*;
import org.springframework.security.web.*;

import plugin.orng.auth.*;
import plugin.orng.errors.*;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper mapper;

    /**
     * Обработчик исключения доступа, который устанавливает статус ответа 401.
     *
     * @param request HTTP-запрос
     * @param response HTTP-ответ
     * @param authException Исключение, указывающее на оборванный процесс аутентификации
     */
    @Override
    public void commence(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException authException
    ) {
        try {
            log.trace("Access denied. Responding with JwtAuthenticationEntryPoint");
            OrngException ex = AuthExceptionFabric.createInvalidToken();
            ProblemDetail pd = ex.getBody();

            response.setStatus(pd.getStatus());
            pd.setInstance(URI.create(request.getRequestURI()));
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

            mapper.writeValue(response.getOutputStream(), pd);
        } catch (IOException ex) {
            log.error("(!) Error while writing JwtAuthenticationEntryPoint", ex);
            response.resetBuffer();
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.TEXT_PLAIN_VALUE);
        }
    }

}

package plugin.orng.auth.handler;

import java.io.*;
import java.net.*;

import com.fasterxml.jackson.databind.*;
import jakarta.servlet.http.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.http.*;
import org.springframework.security.access.*;
import org.springframework.security.web.access.*;

import plugin.orng.auth.*;
import plugin.orng.errors.*;

@Slf4j
@RequiredArgsConstructor
public class OrngAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper mapper;

    /**
     * Обработчик исключения доступа, который устанавливает статус ответа 403.
     *
     * @param request HTTP-запрос
     * @param response HTTP-ответ
     * @param accessDeniedException Исключение, указывающее на запрещенный доступ
     */
    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException accessDeniedException
    ) {
        try {
            log.trace("Access denied. Responding with OrngAccessDeniedHandler");
            OrngException ex = AuthExceptionFabric.createAccessDenied();
            ProblemDetail pd = ex.getBody();

            response.setStatus(pd.getStatus());
            pd.setInstance(URI.create(request.getRequestURI()));
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

            mapper.writeValue(response.getOutputStream(), pd);
        } catch (IOException ex) {
            log.error("(!) Error while writing OrngAccessDeniedHandler", ex);
            response.resetBuffer();
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.TEXT_PLAIN_VALUE);
        }

    }

}

package plugin.orng.auth;

import lombok.experimental.*;
import org.springframework.http.*;

import plugin.orng.errors.*;

@UtilityClass
public class AuthExceptionFabric {

    public static OrngException createInvalidToken() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED,
            "Токен просрочен или неверного формата.");

        problemDetail.setTitle("Invalid token");

        return new OrngException(HttpStatus.UNAUTHORIZED, problemDetail);
    }

    public static OrngException createInvalidCredentials() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            "Неверный логин или пароль.");

        problemDetail.setTitle("Invalid credentials");

        return new OrngException(HttpStatus.NOT_FOUND, problemDetail);
    }

    public static OrngException createTokenNotFound() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED,
            "Пользователь не аутентифицирован.");

        problemDetail.setTitle("Missing token");

        return new OrngException(HttpStatus.UNAUTHORIZED, problemDetail);
    }

    public static OrngException createRegistrationDuplicate() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            "Пользователь с таким именем уже зарегистрирован.");

        problemDetail.setTitle("Registration duplicate");

        return new OrngException(HttpStatus.CONFLICT, problemDetail);
    }

    public static OrngException createAccessDenied() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.FORBIDDEN,
            "Недостаточно прав доступа.");

        problemDetail.setTitle("Access denied");

        return new OrngException(HttpStatus.FORBIDDEN, problemDetail);
    }

}

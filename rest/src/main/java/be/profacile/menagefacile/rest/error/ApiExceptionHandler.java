package be.profacile.menagefacile.rest.error;

import be.profacile.menagefacile.domain.exception.AccesInterditException;
import be.profacile.menagefacile.domain.exception.AuthentificationException;
import be.profacile.menagefacile.domain.exception.ConflitMetierException;
import be.profacile.menagefacile.domain.exception.RessourceIntrouvableException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(AuthentificationException.class)
    public ProblemDetail authentification(AuthentificationException e) {
        return problem(401, "Identifiants invalides");
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail absent(RessourceIntrouvableException e) {
        return problem(404, e.getMessage());
    }

    @ExceptionHandler(AccesInterditException.class)
    public ProblemDetail interdit(AccesInterditException e) {
        return problem(403, e.getMessage());
    }

    @ExceptionHandler(ConflitMetierException.class)
    public ProblemDetail conflit(ConflitMetierException e) {
        return problem(409, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrite(DataIntegrityViolationException e) {
        return problem(409, "Conflit avec les données existantes");
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        HandlerMethodValidationException.class,
        MissingServletRequestParameterException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        IllegalArgumentException.class
    })
    public ProblemDetail invalide(Exception e) {
        return problem(400, "Requête invalide : vérifier les champs et leur format");
    }

    private ProblemDetail problem(int status, String detail) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(status), detail);
    }
}

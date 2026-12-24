package com.transportmanagement.shared.adapter.driving.web;

import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.DomainException;
import com.transportmanagement.shared.domain.InvalidDataException;
import com.transportmanagement.shared.domain.NotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Errors are RFC 9457 problems. */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    public record Violation(String field, String message) {
    }

    @ExceptionHandler
    ProblemDetail notFound(NotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler
    ProblemDetail conflict(ConflictException e) {
        return problem(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler
    ProblemDetail invalid(InvalidDataException e) {
        return problem(HttpStatus.BAD_REQUEST, e);
    }

    /** Two requests read the same version and saved it at the same moment. */
    @ExceptionHandler
    ProblemDetail simultaneousChange(OptimisticLockingFailureException e) {
        return problem(HttpStatus.CONFLICT, "STALE_VERSION", "Someone else has just changed it");
    }

    /** Two requests wanted the same records in a different order, and the database stopped one of them. */
    @ExceptionHandler
    ProblemDetail deadlock(PessimisticLockingFailureException e) {
        logger.warn("Could not lock", e);
        return problem(HttpStatus.CONFLICT, "CONCURRENT_CHANGE", "Someone else is changing it; try again");
    }

    /** Two simultaneous requests can both pass the checks in the services; the database stops the second. */
    @ExceptionHandler
    ProblemDetail constraint(DataIntegrityViolationException e) {
        logger.warn("Constraint violated", e);
        return problem(HttpStatus.CONFLICT, "DATA_CONFLICT", "The change conflicts with existing data");
    }

    /** Query parameters outside the limits in the contract. */
    @ExceptionHandler
    ProblemDetail invalidParameters(ConstraintViolationException e) {
        return invalidFields(e.getConstraintViolations().stream()
                .map(violation -> new Violation(lastNode(violation.getPropertyPath()), violation.getMessage()))
                .toList());
    }

    @ExceptionHandler
    ProblemDetail unexpected(Exception e) {
        logger.error("Unexpected error", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Something went wrong");
    }

    /** Errors that Spring detects by itself, such as broken JSON or an unknown path, also need a code. */
    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem
                && (problem.getProperties() == null || !problem.getProperties().containsKey("code"))) {
            HttpStatus known = HttpStatus.resolve(status.value());
            problem.setProperty("code",
                    known == null || known == HttpStatus.BAD_REQUEST ? "INVALID_REQUEST" : known.name());
        }
        return super.createResponseEntity(body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = invalidFields(e.getFieldErrors().stream()
                .map(error -> new Violation(error.getField(), error.getDefaultMessage()))
                .toList());
        return handleExceptionInternal(e, problem, headers, status, request);
    }

    private static ProblemDetail invalidFields(List<Violation> violations) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "INVALID_FIELDS", "Some fields are not valid");
        problem.setProperty("violations", violations);
        return problem;
    }

    /** The path is "method.parameter"; clients only know the parameter. */
    private static String lastNode(Path path) {
        String name = null;
        for (Path.Node node : path) {
            name = node.getName();
        }
        return name;
    }

    private static ProblemDetail problem(HttpStatus status, DomainException e) {
        return problem(status, e.getCode(), e.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code);
        return problem;
    }
}

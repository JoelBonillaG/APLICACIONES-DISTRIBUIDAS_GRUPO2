package com.event_driver_architecture_kafka.orders_service.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(DomainException exception) {
        log.warn("Error de dominio: {}", exception.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(exception.getStatus(), exception.getMessage());
        problem.setTitle("Error de negocio");
        problem.setProperty("codigo", exception.getErrorCode());
        if (exception.getMetadata() != null) {
            exception.getMetadata().forEach(problem::setProperty);
        }
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException exception) {
        log.warn("Error de validación: {}", exception.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Se encontraron errores de validación.");
        problem.setTitle("Datos inválidos");
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        problem.setProperty("errores", fieldErrors);
        problem.setProperty("codigo", "datos_invalidos");
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(ConstraintViolationException exception) {
        log.warn("Error de constraint: {}", exception.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Se encontraron errores de validación.");
        problem.setTitle("Datos inválidos");
        Map<String, String> fieldErrors = new HashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage()));
        problem.setProperty("errores", fieldErrors);
        problem.setProperty("codigo", "datos_invalidos");
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadable(HttpMessageNotReadableException exception) {
        log.error("Error al leer el mensaje HTTP", exception);
        String detail = "Error al procesar los datos enviados. Verifique el formato de los datos.";

        if (exception.getMessage() != null && exception.getMessage().contains("UUID")) {
            detail = "El formato del ID de producto es inválido. Debe ser un UUID válido.";
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Error en el formato de datos");
        problem.setProperty("codigo", "formato_invalido");
        problem.setProperty("mensaje_tecnico", exception.getMostSpecificCause().getMessage());
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception exception) {
        log.error("Error inesperado en el servicio de órdenes", exception);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado.");
        problem.setTitle("Error inesperado");
        problem.setProperty("codigo", "error_interno");
        problem.setProperty("mensaje_tecnico", exception.getMessage());
        return problem;
    }
}

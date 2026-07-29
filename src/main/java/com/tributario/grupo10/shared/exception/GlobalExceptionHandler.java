package com.tributario.grupo10.shared.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail handleNoEncontrado(RecursoNoEncontradoException ex) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(ConflictoRecursoException.class)
    public ProblemDetail handleConflicto(ConflictoRecursoException ex) {
        ProblemDetail pd = problem(HttpStatus.CONFLICT, "Conflicto con el estado actual", ex.getMessage());
        ex.getPropiedades().forEach(pd::setProperty);
        return pd;
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail handleReglaNegocio(ReglaNegocioException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Regla de negocio violada", ex.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ProblemDetail handleAccesoDenegado(AccesoDenegadoException ex) {
        return problem(HttpStatus.FORBIDDEN, "Acceso denegado", ex.getMessage());
    }

    @ExceptionHandler(SolicitudNoEncontradaException.class)
    public ProblemDetail handleSolicitudNoEncontrada(SolicitudNoEncontradaException ex) {
        return problem(HttpStatus.NOT_FOUND, "Solicitud de inscripcion no encontrada", ex.getMessage());
    }

    @ExceptionHandler(SolicitudEstadoInvalidoException.class)
    public ProblemDetail handleSolicitudEstadoInvalido(SolicitudEstadoInvalidoException ex) {
        ProblemDetail pd = problem(HttpStatus.CONFLICT, "Estado de solicitud invalido para la operacion", ex.getMessage());
        pd.setProperty("estadoActual", ex.getEstadoActual());
        pd.setProperty("estadoRequerido", ex.getEstadoRequerido());
        return pd;
    }

    @ExceptionHandler(ParametroNoConfiguradoException.class)
    public ProblemDetail handleParametroNoConfigurado(ParametroNoConfiguradoException ex) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Parametro no configurado", ex.getMessage());
    }

    @ExceptionHandler(FacturaAnuladaException.class)
    public ProblemDetail handleFacturaAnulada(FacturaAnuladaException ex) {
        return problem(HttpStatus.CONFLICT, "Factura ya anulada o no anulable", ex.getMessage());
    }

    @ExceptionHandler(PeriodoYaConsolidadoException.class)
    public ProblemDetail handlePeriodoConsolidado(PeriodoYaConsolidadoException ex) {
        ProblemDetail pd = problem(HttpStatus.CONFLICT, "Periodo ya consolidado", ex.getMessage());
        pd.setProperty("periodoObligacionId", ex.getPeriodoObligacionId());
        return pd;
    }

    @ExceptionHandler(DeclaracionEstadoInvalidoException.class)
    public ProblemDetail handleDeclaracionEstadoInvalido(DeclaracionEstadoInvalidoException ex) {
        ProblemDetail pd = problem(HttpStatus.CONFLICT, "Estado de declaracion invalido para la operacion", ex.getMessage());
        pd.setProperty("estadoActual", ex.getEstadoActual());
        pd.setProperty("estadoRequerido", ex.getEstadoRequerido());
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleBeanValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Datos de entrada invalidos", "Uno o mas campos no cumplen las validaciones");
        pd.setProperty("errores", errores);
        return pd;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Restriccion violada", ex.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "Credenciales invalidas", ex.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "No autenticado", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleSpringAccessDenied(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "Sin permisos suficientes", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenerico(Exception ex) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", ex.getMessage());
    }

    private ProblemDetail problem(HttpStatus status, String titulo, String detalle) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalle == null ? "" : detalle);
        pd.setTitle(titulo);
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }
}

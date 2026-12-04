package com.cibertec.echevarria_romero_franckiet2.exception;

import com.cibertec.echevarria_romero_franckiet2.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(LibroNotFoundException.class)
    public ResponseEntity<ApiError> manejarLibroNoEncontrado(LibroNotFoundException ex,
                                                             HttpServletRequest request) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(IsbnDuplicadoException.class)
    public ResponseEntity<ApiError> manejarIsbnDuplicado(IsbnDuplicadoException ex,
                                                         HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(LibroSinStockException.class)
    public ResponseEntity<ApiError> manejarLibroSinStock(LibroSinStockException ex,
                                                         HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> manejarIntegridadDeDatos(DataIntegrityViolationException ex,
                                                             HttpServletRequest request) {
        LOG.warn("Violación de integridad de datos: {}", ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT,
                "Conflicto de datos: el ISBN ya está registrado o se violó una restricción de la base de datos",
                request);
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ApiError> manejarStockInsuficiente(StockInsuficienteException ex,
                                                             HttpServletRequest request) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarValidacion(MethodArgumentNotValidException ex,
                                                      HttpServletRequest request) {
        ApiError error = crearError(HttpStatus.BAD_REQUEST, "Datos de entrada inválidos", request);
        Map<String, String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        GlobalExceptionHandler::mensajeDe,
                        (primero, segundo) -> primero + "; " + segundo,
                        TreeMap::new));
        error.setDetails(detalles);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> manejarCuerpoIlegible(HttpMessageNotReadableException ex,
                                                          HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición falta, está mal formado o tiene tipos de dato inválidos "
                        + "(por ejemplo: el stock y la cantidad deben ser números enteros)",
                request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> manejarTipoInvalido(MethodArgumentTypeMismatchException ex,
                                                        HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST,
                "El parámetro '" + ex.getName() + "' tiene un valor inválido: " + ex.getValue(),
                request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> manejarExcepcion(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse errorResponse) {
            return responderErrorDeSpring(errorResponse, request);
        }
        LOG.error("Error interno no controlado en {}", request.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", request);
    }

    private ResponseEntity<ApiError> responderErrorDeSpring(ErrorResponse errorResponse,
                                                            HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(errorResponse.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String detalle = errorResponse.getBody().getDetail();
        ApiError error = crearError(status, detalle != null ? detalle : status.getReasonPhrase(), request);
        return ResponseEntity.status(status).headers(errorResponse.getHeaders()).body(error);
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String mensaje, HttpServletRequest request) {
        return ResponseEntity.status(status).body(crearError(status, mensaje, request));
    }

    private ApiError crearError(HttpStatus status, String mensaje, HttpServletRequest request) {
        ApiError error = new ApiError();
        error.setTimestamp(LocalDateTime.now());
        error.setStatus(status.value());
        error.setError(status.getReasonPhrase());
        error.setMessage(mensaje);
        error.setPath(request.getRequestURI());
        return error;
    }

    private static String mensajeDe(FieldError fieldError) {
        String mensaje = fieldError.getDefaultMessage();
        return mensaje != null ? mensaje : "valor inválido";
    }
}

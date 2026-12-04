package com.cibertec.echevarria_romero_franckiet2.exception;

import com.cibertec.echevarria_romero_franckiet2.dto.ApiError;
import com.cibertec.echevarria_romero_franckiet2.dto.LibroRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {
    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest("POST", "/api/libros");
    }

    @Test
    void libroNoEncontradoDevuelve404() {
        LibroNotFoundException excepcion = new LibroNotFoundException(5);

        ResponseEntity<ApiError> respuesta = handler.manejarLibroNoEncontrado(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(404);
        ApiError cuerpo = respuesta.getBody();
        assertThat(cuerpo.getStatus()).isEqualTo(404);
        assertThat(cuerpo.getError()).isEqualTo(HttpStatus.NOT_FOUND.getReasonPhrase());
        assertThat(cuerpo.getMessage()).isEqualTo(excepcion.getMessage());
        assertThat(cuerpo.getPath()).isEqualTo("/api/libros");
        assertThat(cuerpo.getTimestamp()).isNotNull();
        assertThat(cuerpo.getDetails()).isNull();
    }

    @Test
    void isbnDuplicadoDevuelve409() {
        IsbnDuplicadoException excepcion = new IsbnDuplicadoException("9780132350884");

        ResponseEntity<ApiError> respuesta = handler.manejarIsbnDuplicado(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(409);
        assertThat(respuesta.getBody().getStatus()).isEqualTo(409);
        assertThat(respuesta.getBody().getError()).isEqualTo(HttpStatus.CONFLICT.getReasonPhrase());
        assertThat(respuesta.getBody().getMessage()).isEqualTo(excepcion.getMessage());
    }

    @Test
    void libroSinStockDevuelve409() {
        LibroSinStockException excepcion = new LibroSinStockException(3);

        ResponseEntity<ApiError> respuesta = handler.manejarLibroSinStock(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(409);
        assertThat(respuesta.getBody().getMessage()).isEqualTo(excepcion.getMessage());
    }

    @Test
    void integridadDeDatosDevuelve409() {
        DataIntegrityViolationException excepcion = new DataIntegrityViolationException("duplicate entry");

        ResponseEntity<ApiError> respuesta = handler.manejarIntegridadDeDatos(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(409);
        assertThat(respuesta.getBody().getStatus()).isEqualTo(409);
        assertThat(respuesta.getBody().getMessage()).isNotBlank();
    }

    @Test
    void stockInsuficienteDevuelve422() {
        StockInsuficienteException excepcion = new StockInsuficienteException(10, 3);

        ResponseEntity<ApiError> respuesta = handler.manejarStockInsuficiente(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(422);
        assertThat(respuesta.getBody().getStatus()).isEqualTo(422);
        assertThat(respuesta.getBody().getError()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase());
        assertThat(respuesta.getBody().getMessage()).isEqualTo(excepcion.getMessage());
    }

    @Test
    void validacionDevuelve400ConElDetalleDeCadaCampo() {
        BeanPropertyBindingResult resultado = new BeanPropertyBindingResult(new LibroRequest(), "libroRequest");
        resultado.addError(new FieldError("libroRequest", "titulo", "El titulo es obligatorio"));
        resultado.addError(new FieldError("libroRequest", "isbn", "El ISBN es obligatorio"));
        resultado.addError(new FieldError("libroRequest", "isbn", "El ISBN debe tener 13 digitos"));
        MethodArgumentNotValidException excepcion = mock(MethodArgumentNotValidException.class);
        when(excepcion.getBindingResult()).thenReturn(resultado);

        ResponseEntity<ApiError> respuesta = handler.manejarValidacion(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(400);
        ApiError cuerpo = respuesta.getBody();
        assertThat(cuerpo.getStatus()).isEqualTo(400);
        assertThat(cuerpo.getError()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(cuerpo.getDetails()).hasSize(2);
        assertThat(cuerpo.getDetails()).containsEntry("titulo", "El titulo es obligatorio");
        assertThat(cuerpo.getDetails()).containsEntry("isbn", "El ISBN es obligatorio; El ISBN debe tener 13 digitos");
    }

    @Test
    void cuerpoIlegibleDevuelve400() {
        HttpMessageNotReadableException excepcion = mock(HttpMessageNotReadableException.class);

        ResponseEntity<ApiError> respuesta = handler.manejarCuerpoIlegible(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(400);
        assertThat(respuesta.getBody().getStatus()).isEqualTo(400);
        assertThat(respuesta.getBody().getMessage()).isNotBlank();
    }

    @Test
    void tipoInvalidoDevuelve400ConNombreYValorDelParametro() {
        MethodArgumentTypeMismatchException excepcion = mock(MethodArgumentTypeMismatchException.class);
        when(excepcion.getName()).thenReturn("id");
        when(excepcion.getValue()).thenReturn("abc");

        ResponseEntity<ApiError> respuesta = handler.manejarTipoInvalido(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(400);
        assertThat(respuesta.getBody().getMessage()).contains("id");
        assertThat(respuesta.getBody().getMessage()).contains("abc");
    }

    @Test
    void metodoHttpNoPermitidoDevuelve405() {
        HttpRequestMethodNotSupportedException excepcion = new HttpRequestMethodNotSupportedException("PATCH");

        ResponseEntity<ApiError> respuesta = handler.manejarExcepcion(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(405);
        assertThat(respuesta.getBody().getStatus()).isEqualTo(405);
        assertThat(respuesta.getBody().getError()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase());
        assertThat(respuesta.getBody().getMessage()).isNotBlank();
    }

    @Test
    void errorDeSpringConDetalleUsaEseDetalle() {
        ResponseStatusException excepcion = new ResponseStatusException(HttpStatus.NOT_FOUND, "ruta inexistente");

        ResponseEntity<ApiError> respuesta = handler.manejarExcepcion(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(404);
        assertThat(respuesta.getBody().getMessage()).isEqualTo("ruta inexistente");
    }

    @Test
    void errorInesperadoDevuelve500SinExponerElDetalleInterno() {
        RuntimeException excepcion = new RuntimeException("fallo de conexion");

        ResponseEntity<ApiError> respuesta = handler.manejarExcepcion(excepcion, request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(500);
        ApiError cuerpo = respuesta.getBody();
        assertThat(cuerpo.getStatus()).isEqualTo(500);
        assertThat(cuerpo.getError()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        assertThat(cuerpo.getMessage()).isEqualTo("Error interno del servidor");
        assertThat(cuerpo.getMessage()).doesNotContain("fallo de conexion");
    }
}

package com.cibertec.echevarria_romero_franckiet2.service;

import com.cibertec.echevarria_romero_franckiet2.dto.LibroRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.LibroResponse;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaResponse;
import com.cibertec.echevarria_romero_franckiet2.entity.Libro;
import com.cibertec.echevarria_romero_franckiet2.exception.IsbnDuplicadoException;
import com.cibertec.echevarria_romero_franckiet2.exception.LibroNotFoundException;
import com.cibertec.echevarria_romero_franckiet2.exception.LibroSinStockException;
import com.cibertec.echevarria_romero_franckiet2.exception.StockInsuficienteException;
import com.cibertec.echevarria_romero_franckiet2.repository.LibroRepository;
import com.cibertec.echevarria_romero_franckiet2.service.impl.LibroServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceImplTest {
    private static final String ISBN_1 = "9780132350884";
    private static final String ISBN_2 = "9780134685991";

    @Mock
    private LibroRepository libroRepository;

    private LibroService libroService;

    @BeforeEach
    void setUp() {
        libroService = new LibroServiceImpl(libroRepository);
    }

    private static Libro crearLibro(Integer id, String isbn, int stock) {
        Libro libro = new Libro();
        libro.setId(id);
        libro.setTitulo("Clean Code");
        libro.setAutor("Robert C. Martin");
        libro.setIsbn(isbn);
        libro.setStock(stock);
        return libro;
    }

    private static LibroRequest crearRequest(String isbn, int stock) {
        LibroRequest request = new LibroRequest();
        request.setTitulo("  Clean Code  ");
        request.setAutor("Robert C. Martin");
        request.setIsbn(isbn);
        request.setStock(stock);
        return request;
    }

    private static ReservaRequest crearReserva(int cantidad) {
        ReservaRequest request = new ReservaRequest();
        request.setCantidad(cantidad);
        return request;
    }

    @Test
    void listarDevuelveTodosLosLibros() {
        when(libroRepository.findAll())
                .thenReturn(List.of(crearLibro(1, ISBN_1, 5), crearLibro(2, ISBN_2, 3)));

        List<LibroResponse> resultado = libroService.listar();

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getId()).isEqualTo(1);
        assertThat(resultado.get(1).getIsbn()).isEqualTo(ISBN_2);
    }

    @Test
    void listarDevuelveListaVaciaSinLibros() {
        when(libroRepository.findAll()).thenReturn(List.of());

        assertThat(libroService.listar()).isEmpty();
    }

    @Test
    void obtenerPorIdDevuelveElLibro() {
        when(libroRepository.findById(1)).thenReturn(Optional.of(crearLibro(1, ISBN_1, 5)));

        LibroResponse resultado = libroService.obtenerPorId(1);

        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getTitulo()).isEqualTo("Clean Code");
        assertThat(resultado.getStock()).isEqualTo(5);
    }

    @Test
    void obtenerPorIdLanzaExcepcionSiNoExiste() {
        when(libroRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> libroService.obtenerPorId(99))
                .isInstanceOf(LibroNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void registrarGuardaElLibroSiElIsbnNoExiste() {
        when(libroRepository.existsByIsbn(ISBN_1)).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(invocacion -> {
            Libro guardado = invocacion.getArgument(0);
            guardado.setId(10);
            return guardado;
        });

        LibroResponse resultado = libroService.registrar(crearRequest(ISBN_1, 5));

        assertThat(resultado.getId()).isEqualTo(10);
        assertThat(resultado.getTitulo()).isEqualTo("Clean Code");
        assertThat(resultado.getIsbn()).isEqualTo(ISBN_1);
        assertThat(resultado.getStock()).isEqualTo(5);
        verify(libroRepository).save(any(Libro.class));
    }

    @Test
    void registrarLanzaExcepcionSiElIsbnYaExiste() {
        when(libroRepository.existsByIsbn(ISBN_1)).thenReturn(true);

        assertThatThrownBy(() -> libroService.registrar(crearRequest(ISBN_1, 5)))
                .isInstanceOf(IsbnDuplicadoException.class)
                .hasMessageContaining(ISBN_1);

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void actualizarModificaElLibroExistente() {
        Libro existente = crearLibro(1, ISBN_1, 5);
        when(libroRepository.findById(1)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot(ISBN_2, 1)).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        LibroRequest request = crearRequest(ISBN_2, 20);
        request.setAutor("Uncle Bob");

        LibroResponse resultado = libroService.actualizar(1, request);

        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getAutor()).isEqualTo("Uncle Bob");
        assertThat(resultado.getIsbn()).isEqualTo(ISBN_2);
        assertThat(resultado.getStock()).isEqualTo(20);
    }

    @Test
    void actualizarLanzaExcepcionSiElLibroNoExiste() {
        when(libroRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> libroService.actualizar(99, crearRequest(ISBN_1, 1)))
                .isInstanceOf(LibroNotFoundException.class);

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void actualizarLanzaExcepcionSiElIsbnPerteneceAOtroLibro() {
        when(libroRepository.findById(1)).thenReturn(Optional.of(crearLibro(1, ISBN_1, 5)));
        when(libroRepository.existsByIsbnAndIdNot(ISBN_2, 1)).thenReturn(true);

        assertThatThrownBy(() -> libroService.actualizar(1, crearRequest(ISBN_2, 5)))
                .isInstanceOf(IsbnDuplicadoException.class)
                .hasMessageContaining(ISBN_2);

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void eliminarBorraElLibroExistente() {
        Libro existente = crearLibro(1, ISBN_1, 5);
        when(libroRepository.findById(1)).thenReturn(Optional.of(existente));

        libroService.eliminar(1);

        verify(libroRepository).delete(existente);
    }

    @Test
    void eliminarLanzaExcepcionSiNoExiste() {
        when(libroRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> libroService.eliminar(99))
                .isInstanceOf(LibroNotFoundException.class);

        verify(libroRepository, never()).delete(any(Libro.class));
    }

    @Test
    void reservarDescuentaElStock() {
        Libro libro = crearLibro(1, ISBN_1, 10);
        when(libroRepository.buscarPorIdConBloqueo(1)).thenReturn(Optional.of(libro));
        when(libroRepository.save(any(Libro.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ReservaResponse resultado = libroService.reservar(1, crearReserva(4));

        assertThat(resultado.getLibroId()).isEqualTo(1);
        assertThat(resultado.getCantidadReservada()).isEqualTo(4);
        assertThat(resultado.getStockRestante()).isEqualTo(6);
        assertThat(libro.getStock()).isEqualTo(6);
    }

    @Test
    void reservarPermiteAgotarElStock() {
        Libro libro = crearLibro(1, ISBN_1, 3);
        when(libroRepository.buscarPorIdConBloqueo(1)).thenReturn(Optional.of(libro));
        when(libroRepository.save(any(Libro.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ReservaResponse resultado = libroService.reservar(1, crearReserva(3));

        assertThat(resultado.getStockRestante()).isEqualTo(0);
        assertThat(libro.getStock()).isEqualTo(0);
    }

    @Test
    void reservarLanzaExcepcionSiElLibroNoExiste() {
        when(libroRepository.buscarPorIdConBloqueo(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> libroService.reservar(99, crearReserva(1)))
                .isInstanceOf(LibroNotFoundException.class)
                .hasMessageContaining("99");

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void reservarLanzaExcepcionSiNoHayStock() {
        Libro libro = crearLibro(1, ISBN_1, 0);
        when(libroRepository.buscarPorIdConBloqueo(1)).thenReturn(Optional.of(libro));

        assertThatThrownBy(() -> libroService.reservar(1, crearReserva(2)))
                .isInstanceOf(LibroSinStockException.class);

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void reservarLanzaExcepcionSiLaCantidadSuperaElStock() {
        Libro libro = crearLibro(1, ISBN_1, 3);
        when(libroRepository.buscarPorIdConBloqueo(1)).thenReturn(Optional.of(libro));

        assertThatThrownBy(() -> libroService.reservar(1, crearReserva(5)))
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("5")
                .hasMessageContaining("3");

        assertThat(libro.getStock()).isEqualTo(3);
        verify(libroRepository, never()).save(any(Libro.class));
    }
}

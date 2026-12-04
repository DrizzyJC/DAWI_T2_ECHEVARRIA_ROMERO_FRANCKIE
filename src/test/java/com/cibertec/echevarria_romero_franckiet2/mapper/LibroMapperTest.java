package com.cibertec.echevarria_romero_franckiet2.mapper;

import com.cibertec.echevarria_romero_franckiet2.dto.LibroRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.LibroResponse;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaResponse;
import com.cibertec.echevarria_romero_franckiet2.entity.Libro;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LibroMapperTest {
    private static Libro crearLibro() {
        Libro libro = new Libro();
        libro.setId(3);
        libro.setTitulo("Effective Java");
        libro.setAutor("Joshua Bloch");
        libro.setIsbn("9780134685991");
        libro.setStock(8);
        return libro;
    }

    @Test
    void toEntityCopiaLosDatos() {
        LibroRequest request = new LibroRequest();
        request.setTitulo("  Clean Code ");
        request.setAutor(" Robert C. Martin  ");
        request.setIsbn("9780132350884");
        request.setStock(7);

        Libro libro = LibroMapper.toEntity(request);

        assertThat(libro.getId()).isNull();
        assertThat(libro.getTitulo()).isEqualTo("Clean Code");
        assertThat(libro.getAutor()).isEqualTo("Robert C. Martin");
        assertThat(libro.getIsbn()).isEqualTo("9780132350884");
        assertThat(libro.getStock()).isEqualTo(7);
    }

    @Test
    void copiarDatosConservaElId() {
        Libro libro = crearLibro();
        LibroRequest request = new LibroRequest();
        request.setTitulo("Otro titulo");
        request.setAutor("Otro autor");
        request.setIsbn("9780000000001");
        request.setStock(0);

        LibroMapper.copiarDatos(request, libro);

        assertThat(libro.getId()).isEqualTo(3);
        assertThat(libro.getTitulo()).isEqualTo("Otro titulo");
        assertThat(libro.getAutor()).isEqualTo("Otro autor");
        assertThat(libro.getIsbn()).isEqualTo("9780000000001");
        assertThat(libro.getStock()).isEqualTo(0);
    }

    @Test
    void toResponseCopiaTodosLosCampos() {
        LibroResponse response = LibroMapper.toResponse(crearLibro());

        assertThat(response.getId()).isEqualTo(3);
        assertThat(response.getTitulo()).isEqualTo("Effective Java");
        assertThat(response.getAutor()).isEqualTo("Joshua Bloch");
        assertThat(response.getIsbn()).isEqualTo("9780134685991");
        assertThat(response.getStock()).isEqualTo(8);
    }

    @Test
    void toReservaResponseInformaElResultado() {
        ReservaResponse response = LibroMapper.toReservaResponse(crearLibro(), 2);

        assertThat(response.getMensaje()).isEqualTo("Reserva realizada correctamente");
        assertThat(response.getLibroId()).isEqualTo(3);
        assertThat(response.getTitulo()).isEqualTo("Effective Java");
        assertThat(response.getCantidadReservada()).isEqualTo(2);
        assertThat(response.getStockRestante()).isEqualTo(8);
    }
}

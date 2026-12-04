package com.cibertec.echevarria_romero_franckiet2.mapper;

import com.cibertec.echevarria_romero_franckiet2.dto.LibroRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.LibroResponse;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaResponse;
import com.cibertec.echevarria_romero_franckiet2.entity.Libro;

public final class LibroMapper {
    private static final String MENSAJE_RESERVA = "Reserva realizada correctamente";

    private LibroMapper() {
    }

    public static Libro toEntity(LibroRequest request) {
        Libro libro = new Libro();
        copiarDatos(request, libro);
        return libro;
    }

    public static void copiarDatos(LibroRequest request, Libro libro) {
        libro.setTitulo(request.getTitulo().trim());
        libro.setAutor(request.getAutor().trim());
        libro.setIsbn(request.getIsbn());
        libro.setStock(request.getStock());
    }

    public static LibroResponse toResponse(Libro libro) {
        LibroResponse response = new LibroResponse();
        response.setId(libro.getId());
        response.setTitulo(libro.getTitulo());
        response.setAutor(libro.getAutor());
        response.setIsbn(libro.getIsbn());
        response.setStock(libro.getStock());
        return response;
    }

    public static ReservaResponse toReservaResponse(Libro libro, int cantidadReservada) {
        ReservaResponse response = new ReservaResponse();
        response.setMensaje(MENSAJE_RESERVA);
        response.setLibroId(libro.getId());
        response.setTitulo(libro.getTitulo());
        response.setCantidadReservada(cantidadReservada);
        response.setStockRestante(libro.getStock());
        return response;
    }
}

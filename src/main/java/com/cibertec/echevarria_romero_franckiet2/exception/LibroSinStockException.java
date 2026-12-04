package com.cibertec.echevarria_romero_franckiet2.exception;

public class LibroSinStockException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public LibroSinStockException(Integer id) {
        super("El libro con id " + id + " no tiene stock disponible");
    }
}

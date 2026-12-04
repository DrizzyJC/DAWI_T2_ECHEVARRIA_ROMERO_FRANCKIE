package com.cibertec.echevarria_romero_franckiet2.exception;

public class LibroNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public LibroNotFoundException(Integer id) {
        super("No se encontró el libro con id " + id);
    }
}

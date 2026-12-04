package com.cibertec.echevarria_romero_franckiet2.exception;

public class IsbnDuplicadoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public IsbnDuplicadoException(String isbn) {
        super("Ya existe un libro registrado con el ISBN " + isbn);
    }
}

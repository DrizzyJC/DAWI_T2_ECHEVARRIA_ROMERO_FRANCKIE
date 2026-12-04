package com.cibertec.echevarria_romero_franckiet2.exception;

public class StockInsuficienteException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public StockInsuficienteException(int cantidadSolicitada, int stockDisponible) {
        super("La cantidad solicitada (" + cantidadSolicitada
                + ") supera el stock disponible (" + stockDisponible + ")");
    }
}

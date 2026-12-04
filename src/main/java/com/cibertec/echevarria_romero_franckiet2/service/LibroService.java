package com.cibertec.echevarria_romero_franckiet2.service;

import com.cibertec.echevarria_romero_franckiet2.dto.LibroRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.LibroResponse;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaResponse;

import java.util.List;

public interface LibroService {
    List<LibroResponse> listar();

    LibroResponse obtenerPorId(Integer id);

    LibroResponse registrar(LibroRequest request);

    LibroResponse actualizar(Integer id, LibroRequest request);

    void eliminar(Integer id);

    ReservaResponse reservar(Integer id, ReservaRequest request);
}

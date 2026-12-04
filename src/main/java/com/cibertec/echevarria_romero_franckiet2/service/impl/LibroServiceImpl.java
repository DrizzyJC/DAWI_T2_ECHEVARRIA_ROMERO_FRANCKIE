package com.cibertec.echevarria_romero_franckiet2.service.impl;

import com.cibertec.echevarria_romero_franckiet2.dto.LibroRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.LibroResponse;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaRequest;
import com.cibertec.echevarria_romero_franckiet2.dto.ReservaResponse;
import com.cibertec.echevarria_romero_franckiet2.entity.Libro;
import com.cibertec.echevarria_romero_franckiet2.exception.IsbnDuplicadoException;
import com.cibertec.echevarria_romero_franckiet2.exception.LibroNotFoundException;
import com.cibertec.echevarria_romero_franckiet2.exception.LibroSinStockException;
import com.cibertec.echevarria_romero_franckiet2.exception.StockInsuficienteException;
import com.cibertec.echevarria_romero_franckiet2.mapper.LibroMapper;
import com.cibertec.echevarria_romero_franckiet2.repository.LibroRepository;
import com.cibertec.echevarria_romero_franckiet2.service.LibroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibroServiceImpl implements LibroService {
    private final LibroRepository libroRepository;

    public LibroServiceImpl(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponse> listar() {
        return libroRepository.findAll().stream()
                .map(LibroMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponse obtenerPorId(Integer id) {
        return LibroMapper.toResponse(buscarLibro(id));
    }

    @Override
    @Transactional
    public LibroResponse registrar(LibroRequest request) {
        if (libroRepository.existsByIsbn(request.getIsbn())) {
            throw new IsbnDuplicadoException(request.getIsbn());
        }
        Libro guardado = libroRepository.save(LibroMapper.toEntity(request));
        return LibroMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public LibroResponse actualizar(Integer id, LibroRequest request) {
        Libro libro = buscarLibro(id);
        if (libroRepository.existsByIsbnAndIdNot(request.getIsbn(), id)) {
            throw new IsbnDuplicadoException(request.getIsbn());
        }
        LibroMapper.copiarDatos(request, libro);
        Libro actualizado = libroRepository.save(libro);
        return LibroMapper.toResponse(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Libro libro = buscarLibro(id);
        libroRepository.delete(libro);
    }

    @Override
    @Transactional
    public ReservaResponse reservar(Integer id, ReservaRequest request) {
        Libro libro = libroRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new LibroNotFoundException(id));

        int cantidad = request.getCantidad();
        int stockDisponible = libro.getStock();

        if (stockDisponible == 0) {
            throw new LibroSinStockException(id);
        }
        if (cantidad > stockDisponible) {
            throw new StockInsuficienteException(cantidad, stockDisponible);
        }

        libro.setStock(stockDisponible - cantidad);
        Libro actualizado = libroRepository.save(libro);
        return LibroMapper.toReservaResponse(actualizado, cantidad);
    }

    private Libro buscarLibro(Integer id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new LibroNotFoundException(id));
    }
}

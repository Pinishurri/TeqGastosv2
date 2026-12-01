package com.duoc.teqgastos.catalogo.service;

import com.duoc.teqgastos.catalogo.dto.CategoriaRequest;
import com.duoc.teqgastos.catalogo.exception.RecursoNoEncontradoException;
import com.duoc.teqgastos.catalogo.exception.ReglaNegocioException;
import com.duoc.teqgastos.catalogo.model.Categoria;
import com.duoc.teqgastos.catalogo.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Logica de negocio de las categorias (el controller solo recibe y responde). */
@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public List<Categoria> listar() {
        return repository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria " + id + " no existe"));
    }

    public Categoria buscarPorNombre(String nombre) {
        return repository.findByNombreIgnoreCase(nombre)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria '" + nombre + "' no existe"));
    }

    public Categoria crear(CategoriaRequest request) {
        if (repository.existsByNombreIgnoreCase(request.nombre())) {
            throw new ReglaNegocioException("Ya existe la categoria " + request.nombre());
        }
        Categoria categoria = new Categoria(
                request.nombre().trim(),
                request.tope(),
                request.requiereBoleta() == null || request.requiereBoleta()
        );
        return repository.save(categoria);
    }

    public Categoria actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarPorId(id);
        categoria.setNombre(request.nombre().trim());
        categoria.setTope(request.tope());
        if (request.requiereBoleta() != null) {
            categoria.setRequiereBoleta(request.requiereBoleta());
        }
        return repository.save(categoria);
    }

    public void eliminar(Long id) {
        Categoria categoria = buscarPorId(id);
        repository.delete(categoria);
    }
}

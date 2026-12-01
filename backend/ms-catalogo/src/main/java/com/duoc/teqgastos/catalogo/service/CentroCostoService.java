package com.duoc.teqgastos.catalogo.service;

import com.duoc.teqgastos.catalogo.dto.CentroCostoRequest;
import com.duoc.teqgastos.catalogo.exception.RecursoNoEncontradoException;
import com.duoc.teqgastos.catalogo.exception.ReglaNegocioException;
import com.duoc.teqgastos.catalogo.model.CentroCosto;
import com.duoc.teqgastos.catalogo.repository.CentroCostoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CentroCostoService {

    private final CentroCostoRepository repository;

    public CentroCostoService(CentroCostoRepository repository) {
        this.repository = repository;
    }

    public List<CentroCosto> listar() {
        return repository.findAll();
    }

    public CentroCosto crear(CentroCostoRequest request) {
        if (repository.existsByCodigoIgnoreCase(request.codigo())) {
            throw new ReglaNegocioException("Ya existe el centro de costo " + request.codigo());
        }
        return repository.save(new CentroCosto(request.codigo().trim(), request.nombre().trim()));
    }

    public void eliminar(Long id) {
        CentroCosto cc = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Centro de costo " + id + " no existe"));
        repository.delete(cc);
    }
}

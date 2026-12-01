package com.duoc.teqgastos.gastos.service;

import com.duoc.teqgastos.gastos.dto.RendicionRequest;
import com.duoc.teqgastos.gastos.exception.RecursoNoEncontradoException;
import com.duoc.teqgastos.gastos.exception.ReglaNegocioException;
import com.duoc.teqgastos.gastos.model.Rendicion;
import com.duoc.teqgastos.gastos.repository.GastoRepository;
import com.duoc.teqgastos.gastos.repository.RendicionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RendicionService {

    private final RendicionRepository rendicionRepository;
    private final GastoRepository gastoRepository;

    public RendicionService(RendicionRepository rendicionRepository, GastoRepository gastoRepository) {
        this.rendicionRepository = rendicionRepository;
        this.gastoRepository = gastoRepository;
    }

    public List<Rendicion> listar(String tecnico) {
        if (tecnico != null && !tecnico.isBlank()) {
            return rendicionRepository.findByTecnicoOrderByIdDesc(tecnico);
        }
        return rendicionRepository.findAll();
    }

    public Rendicion crear(RendicionRequest request) {
        Rendicion r = new Rendicion();
        r.setNombre(request.nombre().trim());
        r.setCentroCosto(request.centroCosto());
        r.setOrigenFondo(request.origenFondo());
        r.setTecnico(request.tecnico());
        return rendicionRepository.save(r);
    }

    // solo se puede borrar si no tiene gastos adentro
    public void eliminar(Long id) {
        Rendicion r = rendicionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rendición " + id + " no existe"));
        if (gastoRepository.countByRendicionId(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar una rendición que tiene gastos");
        }
        rendicionRepository.delete(r);
    }
}

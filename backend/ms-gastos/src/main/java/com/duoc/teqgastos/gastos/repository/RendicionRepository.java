package com.duoc.teqgastos.gastos.repository;

import com.duoc.teqgastos.gastos.model.Rendicion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RendicionRepository extends JpaRepository<Rendicion, Long> {

    List<Rendicion> findByTecnicoOrderByIdDesc(String tecnico);
}

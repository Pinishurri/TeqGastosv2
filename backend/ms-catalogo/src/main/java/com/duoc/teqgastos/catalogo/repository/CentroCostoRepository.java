package com.duoc.teqgastos.catalogo.repository;

import com.duoc.teqgastos.catalogo.model.CentroCosto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CentroCostoRepository extends JpaRepository<CentroCosto, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);
}

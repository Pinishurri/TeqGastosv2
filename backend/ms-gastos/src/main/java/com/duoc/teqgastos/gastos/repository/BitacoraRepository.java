package com.duoc.teqgastos.gastos.repository;

import com.duoc.teqgastos.gastos.model.Bitacora;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {

    List<Bitacora> findByGastoIdOrderByFechaHoraAsc(Long gastoId);
}

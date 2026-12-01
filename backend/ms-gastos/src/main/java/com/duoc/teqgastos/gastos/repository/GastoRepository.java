package com.duoc.teqgastos.gastos.repository;

import com.duoc.teqgastos.gastos.model.EstadoGasto;
import com.duoc.teqgastos.gastos.model.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface GastoRepository extends JpaRepository<Gasto, Long> {

    List<Gasto> findAllByOrderByFechaRegistroDesc();

    List<Gasto> findByTecnicoOrderByFechaRegistroDesc(String tecnico);

    List<Gasto> findByEstadoOrderByFechaRegistroDesc(EstadoGasto estado);

    List<Gasto> findByEstadoIn(List<EstadoGasto> estados);

    long countByRendicionId(Long rendicionId);

    /** RF2.2: un gasto es duplicado si coinciden folio + monto + fecha + proveedor. */
    boolean existsByFolioAndMontoAndFechaAndRutProveedor(String folio, Long monto, LocalDate fecha, String rutProveedor);

    /** Igual que el anterior pero ignorando el propio gasto (para cuando se edita). */
    boolean existsByFolioAndMontoAndFechaAndRutProveedorAndIdNot(String folio, Long monto, LocalDate fecha,
                                                                  String rutProveedor, Long id);
}

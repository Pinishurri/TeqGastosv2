package com.duoc.teqgastos.gastos.config;

import com.duoc.teqgastos.gastos.model.Bitacora;
import com.duoc.teqgastos.gastos.model.EstadoGasto;
import com.duoc.teqgastos.gastos.model.Gasto;
import com.duoc.teqgastos.gastos.model.Rendicion;
import com.duoc.teqgastos.gastos.repository.BitacoraRepository;
import com.duoc.teqgastos.gastos.repository.GastoRepository;
import com.duoc.teqgastos.gastos.repository.RendicionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Gastos de ejemplo para que la app no parta vacia (solo si la tabla esta vacia). */
@Component
public class DataLoader implements CommandLineRunner {

    private final GastoRepository gastoRepository;
    private final BitacoraRepository bitacoraRepository;
    private final RendicionRepository rendicionRepository;
    private Long idRendicion;

    public DataLoader(GastoRepository gastoRepository, BitacoraRepository bitacoraRepository,
                      RendicionRepository rendicionRepository) {
        this.gastoRepository = gastoRepository;
        this.bitacoraRepository = bitacoraRepository;
        this.rendicionRepository = rendicionRepository;
    }

    @Override
    public void run(String... args) {
        if (gastoRepository.count() > 0) {
            return;
        }
        Rendicion gira = new Rendicion();
        gira.setNombre("Gira Los Ángeles diciembre");
        gira.setCentroCosto("CC-102 - Comisiones de Servicio Macrozona Sur");
        gira.setOrigenFondo("Fondo por rendir");
        gira.setTecnico("tecnico");
        idRendicion = rendicionRepository.save(gira).getId();

        Gasto peaje = crear(LocalDate.now().minusDays(2), "Peaje", "CC-101 - Servicio Técnico Gran Concepción",
                "96942400-2", "100234", 3200L, "Fondo por rendir", null);
        Gasto almuerzo = crear(LocalDate.now().minusDays(1), "Alimentación", "CC-102 - Comisiones de Servicio Macrozona Sur",
                "76123456-0", "55821", 24500L, "Reembolso", "Almuerzo con cliente Hospital Regional");
        almuerzo.setExcedeTope(true);
        gastoRepository.save(almuerzo);

        Gasto hotel = crear(LocalDate.now().minusDays(5), "Alojamiento", "CC-102 - Comisiones de Servicio Macrozona Sur",
                "77654321-7", "9932", 45000L, "Tarjeta corporativa", null);
        hotel.setEstado(EstadoGasto.APROBADO);
        gastoRepository.save(hotel);
        bitacoraRepository.save(new Bitacora(hotel.getId(), "PENDIENTE", "APROBADO", "jefatura", "Ok, comisión Los Ángeles"));

        bitacoraRepository.save(new Bitacora(peaje.getId(), null, "PENDIENTE", "tecnico", "Gasto registrado"));

        // un gasto de otro equipo (tecnico3 -> jefatura2)
        Gasto otro = crear(LocalDate.now().minusDays(1), "Estacionamiento", "CC-103 - Mantenimiento Clínicas y Hospitales",
                "96942400-2", "7781", 3500L, "Reembolso", null);
        otro.setTecnico("tecnico3");
        otro.setRendicionId(null);
        gastoRepository.save(otro);
    }

    private Gasto crear(LocalDate fecha, String categoria, String cc, String rut, String folio,
                        Long monto, String origen, String observacion) {
        Gasto g = new Gasto();
        g.setFecha(fecha);
        g.setCategoria(categoria);
        g.setCentroCosto(cc);
        g.setRutProveedor(rut);
        g.setFolio(folio);
        g.setMonto(monto);
        g.setOrigenFondo(origen);
        g.setObservacion(observacion);
        g.setTecnico("tecnico");
        g.setRendicionId(idRendicion);
        return gastoRepository.save(g);
    }
}

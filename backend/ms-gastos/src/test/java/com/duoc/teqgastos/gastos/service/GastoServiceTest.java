package com.duoc.teqgastos.gastos.service;

import com.duoc.teqgastos.gastos.client.CatalogoClient;
import com.duoc.teqgastos.gastos.dto.CambioEstadoRequest;
import com.duoc.teqgastos.gastos.dto.CategoriaDto;
import com.duoc.teqgastos.gastos.dto.GastoRequest;
import com.duoc.teqgastos.gastos.exception.GastoDuplicadoException;
import com.duoc.teqgastos.gastos.exception.ReglaNegocioException;
import com.duoc.teqgastos.gastos.model.Bitacora;
import com.duoc.teqgastos.gastos.model.EstadoGasto;
import com.duoc.teqgastos.gastos.model.Gasto;
import com.duoc.teqgastos.gastos.repository.BitacoraRepository;
import com.duoc.teqgastos.gastos.repository.GastoRepository;
import com.duoc.teqgastos.gastos.repository.RendicionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas de las reglas de negocio de ms-gastos.
 * Se MOCKEAN los repositorios y el cliente de ms-catalogo: asi probamos solo la logica
 * del servicio, sin base de datos y sin tener levantado el otro microservicio.
 */
@ExtendWith(MockitoExtension.class)
class GastoServiceTest {

    @Mock
    private GastoRepository gastoRepository;
    @Mock
    private BitacoraRepository bitacoraRepository;
    @Mock
    private CatalogoClient catalogoClient;
    @Mock
    private RendicionRepository rendicionRepository;

    @InjectMocks
    private GastoService service;

    private GastoRequest request(String categoria, long monto, String observacion, LocalDate fecha) {
        return new GastoRequest(fecha, categoria, "CC-101", "76.123.456-0", "1234", monto,
                "CLP", null, "Reembolso", "content://foto", observacion, "tecnico", null);
    }

    private void guardarDevuelveConId() {
        when(gastoRepository.save(any(Gasto.class))).thenAnswer(inv -> {
            Gasto g = inv.getArgument(0);
            g.setId(10L);
            return g;
        });
    }

    @Test
    void crearGastoValidoQuedaPendienteYRegistraBitacora() {
        when(catalogoClient.obtenerCategoria("Peaje"))
                .thenReturn(Optional.of(new CategoriaDto(1L, "Peaje", 10000L, true)));
        guardarDevuelveConId();

        Gasto creado = service.crear(request("Peaje", 3200, null, LocalDate.now()));

        assertEquals(EstadoGasto.PENDIENTE, creado.getEstado());
        assertFalse(creado.isExcedeTope());
        assertEquals("76123456-0", creado.getRutProveedor()); // RUT normalizado sin puntos
        verify(bitacoraRepository).save(any(Bitacora.class));
    }

    @Test
    void crearGastoDuplicadoLanzaExcepcionYNoGuarda() {
        when(gastoRepository.existsByFolioAndMontoAndFechaAndRutProveedor(anyString(), anyLong(), any(), anyString()))
                .thenReturn(true);

        assertThrows(GastoDuplicadoException.class,
                () -> service.crear(request("Peaje", 3200, null, LocalDate.now())));
        verify(gastoRepository, never()).save(any());
    }

    @Test
    void gastoSobreElTopeSinJustificacionEsRechazado() {
        when(catalogoClient.obtenerCategoria("Alimentación"))
                .thenReturn(Optional.of(new CategoriaDto(2L, "Alimentación", 20000L, true)));

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> service.crear(request("Alimentación", 25000, "", LocalDate.now())));
        assertTrue(error.getMessage().contains("tope"));
    }

    @Test
    void gastoSobreElTopeConJustificacionQuedaMarcado() {
        when(catalogoClient.obtenerCategoria("Alimentación"))
                .thenReturn(Optional.of(new CategoriaDto(2L, "Alimentación", 20000L, true)));
        guardarDevuelveConId();

        Gasto creado = service.crear(request("Alimentación", 25000, "Almuerzo con cliente", LocalDate.now()));

        assertTrue(creado.isExcedeTope());
    }

    @Test
    void gastoAntiguoQuedaMarcadoFueraDePlazo() {
        when(catalogoClient.obtenerCategoria(anyString())).thenReturn(Optional.empty());
        guardarDevuelveConId();

        Gasto creado = service.crear(request("Peaje", 3000, null, LocalDate.now().minusDays(45)));

        assertTrue(creado.isFueraDePlazo());
    }

    @Test
    void fechaFuturaNoSePermite() {
        assertThrows(ReglaNegocioException.class,
                () -> service.crear(request("Peaje", 3000, null, LocalDate.now().plusDays(1))));
    }

    @Test
    void jefaturaApruebaGastoPendienteYQuedaEnBitacora() {
        Gasto gasto = new Gasto();
        gasto.setId(5L);
        gasto.setEstado(EstadoGasto.PENDIENTE);
        when(gastoRepository.findById(5L)).thenReturn(Optional.of(gasto));
        when(gastoRepository.save(any(Gasto.class))).thenAnswer(inv -> inv.getArgument(0));

        Gasto resultado = service.cambiarEstado(5L, new CambioEstadoRequest("APROBADO", "jefatura", null));

        assertEquals(EstadoGasto.APROBADO, resultado.getEstado());
        ArgumentCaptor<Bitacora> captor = ArgumentCaptor.forClass(Bitacora.class);
        verify(bitacoraRepository).save(captor.capture());
        assertEquals("PENDIENTE", captor.getValue().getEstadoAnterior());
        assertEquals("APROBADO", captor.getValue().getEstadoNuevo());
        assertEquals("jefatura", captor.getValue().getRevisor());
    }

    @Test
    void observarSinComentarioNoSePermite() {
        Gasto gasto = new Gasto();
        gasto.setEstado(EstadoGasto.PENDIENTE);
        when(gastoRepository.findById(1L)).thenReturn(Optional.of(gasto));

        assertThrows(ReglaNegocioException.class,
                () -> service.cambiarEstado(1L, new CambioEstadoRequest("OBSERVADO", "jefatura", " ")));
    }

    @Test
    void noSePuedePagarUnGastoQueNoEstaAprobado() {
        Gasto gasto = new Gasto();
        gasto.setEstado(EstadoGasto.PENDIENTE);
        when(gastoRepository.findById(1L)).thenReturn(Optional.of(gasto));

        assertThrows(ReglaNegocioException.class,
                () -> service.cambiarEstado(1L, new CambioEstadoRequest("PAGADO", "finanzas", null)));
    }

    @Test
    void noSePuedeEliminarUnGastoAprobado() {
        Gasto gasto = new Gasto();
        gasto.setEstado(EstadoGasto.APROBADO);
        when(gastoRepository.findById(3L)).thenReturn(Optional.of(gasto));

        assertThrows(ReglaNegocioException.class, () -> service.eliminar(3L));
        verify(gastoRepository, never()).delete(any());
    }

    @Test
    void exportarCsvIncluyeEncabezadoYUnaLineaPorGasto() {
        Gasto g = new Gasto();
        g.setId(1L);
        g.setFecha(LocalDate.of(2026, 11, 30));
        g.setTecnico("tecnico");
        g.setCategoria("Peaje");
        g.setCentroCosto("CC-101");
        g.setRutProveedor("96942400-2");
        g.setFolio("100");
        g.setMonto(3200L);
        g.setOrigenFondo("Reembolso");
        g.setEstado(EstadoGasto.APROBADO);
        when(gastoRepository.findByEstadoIn(anyList())).thenReturn(List.of(g));

        String csv = service.exportarCsv();

        String[] lineas = csv.split("\n");
        assertEquals(2, lineas.length);
        assertTrue(lineas[1].startsWith("1;2026-11-30;tecnico;Peaje"));
    }

    @Test
    void gastoConRendicionQueNoExisteEsRechazado() {
        when(rendicionRepository.existsById(99L)).thenReturn(false);
        GastoRequest conRendicion = new GastoRequest(LocalDate.now(), "Peaje", "CC-101", "76123456-0", "1", 1000L,
                "CLP", null, "Reembolso", null, null, "tecnico", 99L);

        assertThrows(ReglaNegocioException.class, () -> service.crear(conRendicion));
    }
}

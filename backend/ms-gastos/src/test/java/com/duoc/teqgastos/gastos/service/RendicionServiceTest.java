package com.duoc.teqgastos.gastos.service;

import com.duoc.teqgastos.gastos.dto.RendicionRequest;
import com.duoc.teqgastos.gastos.exception.ReglaNegocioException;
import com.duoc.teqgastos.gastos.model.Rendicion;
import com.duoc.teqgastos.gastos.repository.GastoRepository;
import com.duoc.teqgastos.gastos.repository.RendicionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RendicionServiceTest {

    @Mock
    private RendicionRepository rendicionRepository;
    @Mock
    private GastoRepository gastoRepository;

    @InjectMocks
    private RendicionService service;

    @Test
    void crearRendicionGuardaLosDatos() {
        when(rendicionRepository.save(any(Rendicion.class))).thenAnswer(inv -> inv.getArgument(0));

        Rendicion r = service.crear(new RendicionRequest(" Gira Chillán ", "CC-101", "Fondo por rendir", "tecnico"));

        assertEquals("Gira Chillán", r.getNombre());
        assertEquals("tecnico", r.getTecnico());
    }

    @Test
    void noSePuedeEliminarRendicionConGastos() {
        when(rendicionRepository.findById(1L)).thenReturn(Optional.of(new Rendicion()));
        when(gastoRepository.countByRendicionId(1L)).thenReturn(3L);

        assertThrows(ReglaNegocioException.class, () -> service.eliminar(1L));
        verify(rendicionRepository, never()).delete(any());
    }

    @Test
    void eliminarRendicionVacia() {
        Rendicion vacia = new Rendicion();
        when(rendicionRepository.findById(2L)).thenReturn(Optional.of(vacia));
        when(gastoRepository.countByRendicionId(2L)).thenReturn(0L);

        service.eliminar(2L);

        verify(rendicionRepository).delete(vacia);
    }
}

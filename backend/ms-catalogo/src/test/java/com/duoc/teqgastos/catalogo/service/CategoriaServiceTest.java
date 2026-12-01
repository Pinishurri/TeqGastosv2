package com.duoc.teqgastos.catalogo.service;

import com.duoc.teqgastos.catalogo.dto.CategoriaRequest;
import com.duoc.teqgastos.catalogo.exception.RecursoNoEncontradoException;
import com.duoc.teqgastos.catalogo.exception.ReglaNegocioException;
import com.duoc.teqgastos.catalogo.model.Categoria;
import com.duoc.teqgastos.catalogo.repository.CategoriaRepository;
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
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repository;

    @InjectMocks
    private CategoriaService service;

    @Test
    void crearCategoriaNuevaLaGuarda() {
        when(repository.existsByNombreIgnoreCase("Lavandería")).thenReturn(false);
        when(repository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria creada = service.crear(new CategoriaRequest("Lavandería", 12000L, null));

        assertEquals(12000L, creada.getTope());
        assertTrue(creada.isRequiereBoleta());
        verify(repository).save(any(Categoria.class));
    }

    @Test
    void crearCategoriaRepetidaLanzaReglaNegocio() {
        when(repository.existsByNombreIgnoreCase("Peaje")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> service.crear(new CategoriaRequest("Peaje", 5000L, true)));
        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorNombreInexistenteLanza404() {
        when(repository.findByNombreIgnoreCase("Spa")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.buscarPorNombre("Spa"));
    }
}

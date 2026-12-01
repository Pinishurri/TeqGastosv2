package com.duoc.teqgastos.catalogo.service;

import com.duoc.teqgastos.catalogo.dto.LoginRequest;
import com.duoc.teqgastos.catalogo.dto.UsuarioResponse;
import com.duoc.teqgastos.catalogo.exception.CredencialesInvalidasException;
import com.duoc.teqgastos.catalogo.model.Rol;
import com.duoc.teqgastos.catalogo.model.Usuario;
import com.duoc.teqgastos.catalogo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService service;

    @Test
    void loginCorrectoDevuelveUsuarioConRolYSinPassword() {
        // Arrange
        Usuario jefa = new Usuario("jefatura", "1234", "Carla Soto", Rol.JEFATURA);
        when(repository.findByUsername("jefatura")).thenReturn(Optional.of(jefa));

        // Act
        UsuarioResponse respuesta = service.login(new LoginRequest("jefatura", "1234"));

        // Assert
        assertEquals("JEFATURA", respuesta.rol());
        assertEquals("Carla Soto", respuesta.nombre());
    }

    @Test
    void loginConPasswordIncorrectaLanzaExcepcion() {
        Usuario tecnico = new Usuario("tecnico", "1234", "Juan Pérez", Rol.TECNICO);
        when(repository.findByUsername("tecnico")).thenReturn(Optional.of(tecnico));

        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("tecnico", "mala")));
    }

    @Test
    void loginConUsuarioInexistenteLanzaExcepcion() {
        when(repository.findByUsername("nadie")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("nadie", "1234")));
    }
}

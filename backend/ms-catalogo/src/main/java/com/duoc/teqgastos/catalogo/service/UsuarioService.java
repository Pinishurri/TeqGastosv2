package com.duoc.teqgastos.catalogo.service;

import com.duoc.teqgastos.catalogo.dto.LoginRequest;
import com.duoc.teqgastos.catalogo.dto.UsuarioResponse;
import com.duoc.teqgastos.catalogo.exception.CredencialesInvalidasException;
import com.duoc.teqgastos.catalogo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    /** Login simulado: compara usuario y contrasena y devuelve el usuario con su rol. */
    public UsuarioResponse login(LoginRequest request) {
        return repository.findByUsername(request.username().trim().toLowerCase())
                .filter(u -> u.getPassword().equals(request.password()))
                .map(UsuarioResponse::desde)
                .orElseThrow(CredencialesInvalidasException::new);
    }

    // si viene jefatura, devuelve solo su equipo
    public List<UsuarioResponse> listar(String jefatura) {
        if (jefatura != null && !jefatura.isBlank()) {
            return repository.findByJefatura(jefatura).stream().map(UsuarioResponse::desde).toList();
        }
        return repository.findAll().stream().map(UsuarioResponse::desde).toList();
    }
}

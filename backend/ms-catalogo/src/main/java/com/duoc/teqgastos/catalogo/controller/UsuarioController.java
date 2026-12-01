package com.duoc.teqgastos.catalogo.controller;

import com.duoc.teqgastos.catalogo.dto.LoginRequest;
import com.duoc.teqgastos.catalogo.dto.UsuarioResponse;
import com.duoc.teqgastos.catalogo.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    // GET /api/usuarios?jefatura=jefatura -> tecnicos de esa jefatura
    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) String jefatura) {
        return service.listar(jefatura);
    }
}

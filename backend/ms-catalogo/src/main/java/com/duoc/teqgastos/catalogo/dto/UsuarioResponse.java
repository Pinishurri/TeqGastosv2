package com.duoc.teqgastos.catalogo.dto;

import com.duoc.teqgastos.catalogo.model.Usuario;

// Lo que devolvemos del usuario (sin la contrasena)
public record UsuarioResponse(Long id, String username, String nombre, String rol, String jefatura) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombre(), u.getRol().name(), u.getJefatura());
    }
}

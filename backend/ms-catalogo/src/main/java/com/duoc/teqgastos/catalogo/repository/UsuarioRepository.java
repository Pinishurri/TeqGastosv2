package com.duoc.teqgastos.catalogo.repository;

import com.duoc.teqgastos.catalogo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    // los tecnicos que dependen de una jefatura
    List<Usuario> findByJefatura(String jefatura);
}

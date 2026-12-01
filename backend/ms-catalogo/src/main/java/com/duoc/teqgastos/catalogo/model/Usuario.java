package com.duoc.teqgastos.catalogo.model;

import jakarta.persistence.*;

/**
 * Usuario de la app. El login es SIMULADO (RF3.4): la contrasena se guarda en texto
 * plano solo porque es un proyecto academico. En produccion se usaria BCrypt + JWT.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String username;

    @Column(nullable = false, length = 60)
    private String password;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    // username de su jefatura directa (solo para tecnicos)
    @Column(length = 40)
    private String jefatura;

    public Usuario() {
    }

    public Usuario(String username, String password, String nombre, Rol rol) {
        this.username = username;
        this.password = password;
        this.nombre = nombre;
        this.rol = rol;
    }

    public Usuario(String username, String password, String nombre, Rol rol, String jefatura) {
        this(username, password, nombre, rol);
        this.jefatura = jefatura;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public String getJefatura() { return jefatura; }
    public void setJefatura(String jefatura) { this.jefatura = jefatura; }
}

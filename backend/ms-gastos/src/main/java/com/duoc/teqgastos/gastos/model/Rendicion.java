package com.duoc.teqgastos.gastos.model;

import jakarta.persistence.*;

import java.time.LocalDate;

// Rendicion = "carpeta" que agrupa gastos (RF1.1). Ej: "Gira Los Ángeles diciembre"
@Entity
@Table(name = "rendiciones")
public class Rendicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String centroCosto;

    @Column(nullable = false, length = 40)
    private String origenFondo;

    @Column(nullable = false, length = 40)
    private String tecnico;

    @Column(nullable = false)
    private LocalDate fechaCreacion = LocalDate.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCentroCosto() { return centroCosto; }
    public void setCentroCosto(String centroCosto) { this.centroCosto = centroCosto; }
    public String getOrigenFondo() { return origenFondo; }
    public void setOrigenFondo(String origenFondo) { this.origenFondo = origenFondo; }
    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}

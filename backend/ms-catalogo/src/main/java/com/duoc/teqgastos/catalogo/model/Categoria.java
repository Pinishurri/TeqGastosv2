package com.duoc.teqgastos.catalogo.model;

import jakarta.persistence.*;

/**
 * Categoria de gasto con su tope maximo en CLP (RF2.1).
 * Ej: Alimentacion tiene tope de $20.000 por gasto.
 */
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    /** Tope maximo permitido por gasto, en pesos chilenos. */
    @Column(nullable = false)
    private Long tope;

    /** Si la categoria exige foto de boleta como respaldo. */
    @Column(nullable = false)
    private boolean requiereBoleta = true;

    public Categoria() {
    }

    public Categoria(String nombre, Long tope, boolean requiereBoleta) {
        this.nombre = nombre;
        this.tope = tope;
        this.requiereBoleta = requiereBoleta;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getTope() { return tope; }
    public void setTope(Long tope) { this.tope = tope; }
    public boolean isRequiereBoleta() { return requiereBoleta; }
    public void setRequiereBoleta(boolean requiereBoleta) { this.requiereBoleta = requiereBoleta; }
}

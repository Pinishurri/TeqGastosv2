package com.duoc.teqgastos.gastos.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Registro de auditoria de cada cambio de estado (RF2.5).
 * Solo se inserta: no hay endpoint para modificarla ni borrarla (log inalterable).
 */
@Entity
@Table(name = "bitacora")
public class Bitacora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long gastoId;

    @Column(length = 20)
    private String estadoAnterior;

    @Column(nullable = false, length = 20)
    private String estadoNuevo;

    @Column(nullable = false, length = 40)
    private String revisor;

    @Column(length = 500)
    private String comentario;

    @Column(nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();

    public Bitacora() {
    }

    public Bitacora(Long gastoId, String estadoAnterior, String estadoNuevo, String revisor, String comentario) {
        this.gastoId = gastoId;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.revisor = revisor;
        this.comentario = comentario;
    }

    public Long getId() { return id; }
    public Long getGastoId() { return gastoId; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public String getRevisor() { return revisor; }
    public String getComentario() { return comentario; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}

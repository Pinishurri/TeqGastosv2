package com.duoc.teqgastos.gastos.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "gastos")
public class Gasto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 60)
    private String categoria;

    @Column(nullable = false, length = 100)
    private String centroCosto;

    @Column(nullable = false, length = 15)
    private String rutProveedor;

    @Column(nullable = false, length = 30)
    private String folio;

    /** Monto final en pesos chilenos (si venia en UF o USD, la app ya lo convirtio). */
    @Column(nullable = false)
    private Long monto;

    /** Moneda en que venia la boleta: CLP, UF o USD (RF3.1). */
    @Column(nullable = false, length = 3)
    private String monedaOriginal = "CLP";

    private Double montoOriginal;

    /** Fondo por rendir, Tarjeta corporativa o Reembolso. */
    @Column(nullable = false, length = 40)
    private String origenFondo;

    @Column(length = 500)
    private String imagenBoletaUri;

    @Column(length = 500)
    private String observacion;

    /** username del tecnico que registro el gasto. */
    @Column(nullable = false, length = 40)
    private String tecnico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoGasto estado = EstadoGasto.PENDIENTE;

    /** true si el monto supera el tope de la categoria (RF2.1). */
    private boolean excedeTope;

    /** true si la boleta es mas antigua que el plazo permitido (RF2.3). */
    private boolean fueraDePlazo;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    // a que rendicion pertenece (puede ser null en los importados de TeqRuta)
    private Long rendicionId;

    // true cuando ya se subio la foto de la boleta al servidor
    private boolean tieneBoleta;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getCentroCosto() { return centroCosto; }
    public void setCentroCosto(String centroCosto) { this.centroCosto = centroCosto; }
    public String getRutProveedor() { return rutProveedor; }
    public void setRutProveedor(String rutProveedor) { this.rutProveedor = rutProveedor; }
    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }
    public Long getMonto() { return monto; }
    public void setMonto(Long monto) { this.monto = monto; }
    public String getMonedaOriginal() { return monedaOriginal; }
    public void setMonedaOriginal(String monedaOriginal) { this.monedaOriginal = monedaOriginal; }
    public Double getMontoOriginal() { return montoOriginal; }
    public void setMontoOriginal(Double montoOriginal) { this.montoOriginal = montoOriginal; }
    public String getOrigenFondo() { return origenFondo; }
    public void setOrigenFondo(String origenFondo) { this.origenFondo = origenFondo; }
    public String getImagenBoletaUri() { return imagenBoletaUri; }
    public void setImagenBoletaUri(String imagenBoletaUri) { this.imagenBoletaUri = imagenBoletaUri; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }
    public EstadoGasto getEstado() { return estado; }
    public void setEstado(EstadoGasto estado) { this.estado = estado; }
    public boolean isExcedeTope() { return excedeTope; }
    public void setExcedeTope(boolean excedeTope) { this.excedeTope = excedeTope; }
    public boolean isFueraDePlazo() { return fueraDePlazo; }
    public void setFueraDePlazo(boolean fueraDePlazo) { this.fueraDePlazo = fueraDePlazo; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public Long getRendicionId() { return rendicionId; }
    public void setRendicionId(Long rendicionId) { this.rendicionId = rendicionId; }
    public boolean isTieneBoleta() { return tieneBoleta; }
    public void setTieneBoleta(boolean tieneBoleta) { this.tieneBoleta = tieneBoleta; }
}

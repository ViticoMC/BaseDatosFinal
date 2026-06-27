package org.example.basedatosfinal.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Salida {
    private Integer idSalida;
    private LocalDate fecha;
    private BigDecimal cantidad;
    private Integer idEntrada;
    private Integer idProyecto;

    public Salida() {}

    public Salida(LocalDate fecha, BigDecimal cantidad, Integer idEntrada, Integer idProyecto) {
        this.fecha = fecha;
        this.cantidad = cantidad;
        this.idEntrada = idEntrada;
        this.idProyecto = idProyecto;
    }

    public Integer getIdSalida() { return idSalida; }
    public void setIdSalida(Integer idSalida) { this.idSalida = idSalida; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    public Integer getIdEntrada() { return idEntrada; }
    public void setIdEntrada(Integer idEntrada) { this.idEntrada = idEntrada; }
    public Integer getIdProyecto() { return idProyecto; }
    public void setIdProyecto(Integer idProyecto) { this.idProyecto = idProyecto; }

    @Override
    public String toString() {
        return "Salida #" + idSalida + " (" + cantidad + " de entrada " + idEntrada + ")";
    }
}

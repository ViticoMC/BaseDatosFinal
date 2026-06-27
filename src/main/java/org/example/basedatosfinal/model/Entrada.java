package org.example.basedatosfinal.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Entrada {
    private Integer idEntrada;
    private LocalDate fechaRecepcion;
    private BigDecimal cantidadRecibida;
    private BigDecimal costoUnitario;
    private LocalDate fechaCaducidad;
    private Integer idFacturaCompra;
    private Integer idProveedor;
    private Integer idMaterial;
    private Integer idClientePropietario;

    public Entrada() {}

    public Entrada(LocalDate fechaRecepcion, BigDecimal cantidadRecibida, BigDecimal costoUnitario,
                   LocalDate fechaCaducidad, Integer idFacturaCompra, Integer idProveedor,
                   Integer idMaterial, Integer idClientePropietario) {
        this.fechaRecepcion = fechaRecepcion;
        this.cantidadRecibida = cantidadRecibida;
        this.costoUnitario = costoUnitario;
        this.fechaCaducidad = fechaCaducidad;
        this.idFacturaCompra = idFacturaCompra;
        this.idProveedor = idProveedor;
        this.idMaterial = idMaterial;
        this.idClientePropietario = idClientePropietario;
    }

    public Integer getIdEntrada() { return idEntrada; }
    public void setIdEntrada(Integer idEntrada) { this.idEntrada = idEntrada; }
    public LocalDate getFechaRecepcion() { return fechaRecepcion; }
    public void setFechaRecepcion(LocalDate fechaRecepcion) { this.fechaRecepcion = fechaRecepcion; }
    public BigDecimal getCantidadRecibida() { return cantidadRecibida; }
    public void setCantidadRecibida(BigDecimal cantidadRecibida) { this.cantidadRecibida = cantidadRecibida; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(BigDecimal costoUnitario) { this.costoUnitario = costoUnitario; }
    public LocalDate getFechaCaducidad() { return fechaCaducidad; }
    public void setFechaCaducidad(LocalDate fechaCaducidad) { this.fechaCaducidad = fechaCaducidad; }
    public Integer getIdFacturaCompra() { return idFacturaCompra; }
    public void setIdFacturaCompra(Integer idFacturaCompra) { this.idFacturaCompra = idFacturaCompra; }
    public Integer getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Integer idProveedor) { this.idProveedor = idProveedor; }
    public Integer getIdMaterial() { return idMaterial; }
    public void setIdMaterial(Integer idMaterial) { this.idMaterial = idMaterial; }
    public Integer getIdClientePropietario() { return idClientePropietario; }
    public void setIdClientePropietario(Integer idClientePropietario) { this.idClientePropietario = idClientePropietario; }

    @Override
    public String toString() {
        return "Entrada #" + idEntrada + " (" + cantidadRecibida + " " + idMaterial + ")";
    }
}

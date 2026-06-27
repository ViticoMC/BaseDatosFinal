package org.example.basedatosfinal.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Producto {
    private Integer idProducto;
    private String nombre;
    private Integer cantidadProducida;
    private LocalDate fechaProduccion;
    private BigDecimal precioVentaUnitario;
    private Integer idProyecto;
    private Integer idLoteSalida;

    public Producto() {}

    public Producto(String nombre, Integer cantidadProducida, LocalDate fechaProduccion,
                    BigDecimal precioVentaUnitario, Integer idProyecto) {
        this.nombre = nombre;
        this.cantidadProducida = cantidadProducida;
        this.fechaProduccion = fechaProduccion;
        this.precioVentaUnitario = precioVentaUnitario;
        this.idProyecto = idProyecto;
    }

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getCantidadProducida() { return cantidadProducida; }
    public void setCantidadProducida(Integer cantidadProducida) { this.cantidadProducida = cantidadProducida; }
    public LocalDate getFechaProduccion() { return fechaProduccion; }
    public void setFechaProduccion(LocalDate fechaProduccion) { this.fechaProduccion = fechaProduccion; }
    public BigDecimal getPrecioVentaUnitario() { return precioVentaUnitario; }
    public void setPrecioVentaUnitario(BigDecimal precioVentaUnitario) { this.precioVentaUnitario = precioVentaUnitario; }
    public Integer getIdProyecto() { return idProyecto; }
    public void setIdProyecto(Integer idProyecto) { this.idProyecto = idProyecto; }
    public Integer getIdLoteSalida() { return idLoteSalida; }
    public void setIdLoteSalida(Integer idLoteSalida) { this.idLoteSalida = idLoteSalida; }

    @Override
    public String toString() { return nombre; }
}

package org.example.basedatosfinal.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FacturaVenta {
    private Integer idFacturaVenta;
    private String numero;
    private LocalDate fecha;
    private BigDecimal montoTotal;
    private Integer idCliente;
    private Integer idLoteSalida;

    public FacturaVenta() {}

    public FacturaVenta(String numero, LocalDate fecha, BigDecimal montoTotal,
                        Integer idCliente, Integer idLoteSalida) {
        this.numero = numero;
        this.fecha = fecha;
        this.montoTotal = montoTotal;
        this.idCliente = idCliente;
        this.idLoteSalida = idLoteSalida;
    }

    public Integer getIdFacturaVenta() { return idFacturaVenta; }
    public void setIdFacturaVenta(Integer idFacturaVenta) { this.idFacturaVenta = idFacturaVenta; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
    public Integer getIdLoteSalida() { return idLoteSalida; }
    public void setIdLoteSalida(Integer idLoteSalida) { this.idLoteSalida = idLoteSalida; }

    @Override
    public String toString() { return "FV " + numero; }
}

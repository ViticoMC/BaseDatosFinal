package org.example.basedatosfinal.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FacturaCompra {
    private Integer idFacturaCompra;
    private String numero;
    private LocalDate fechaEmision;
    private BigDecimal montoTotal;

    public FacturaCompra() {}

    public FacturaCompra(String numero, LocalDate fechaEmision, BigDecimal montoTotal) {
        this.numero = numero;
        this.fechaEmision = fechaEmision;
        this.montoTotal = montoTotal;
    }

    public Integer getIdFacturaCompra() { return idFacturaCompra; }
    public void setIdFacturaCompra(Integer idFacturaCompra) { this.idFacturaCompra = idFacturaCompra; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }

    @Override
    public String toString() { return "FC " + numero; }
}

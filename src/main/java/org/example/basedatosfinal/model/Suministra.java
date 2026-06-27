package org.example.basedatosfinal.model;

import java.math.BigDecimal;

public class Suministra {
    private Integer idProveedor;
    private Integer idMaterial;
    private BigDecimal precioSuministro;

    public Suministra() {}

    public Suministra(Integer idProveedor, Integer idMaterial, BigDecimal precioSuministro) {
        this.idProveedor = idProveedor;
        this.idMaterial = idMaterial;
        this.precioSuministro = precioSuministro;
    }

    public Integer getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Integer idProveedor) { this.idProveedor = idProveedor; }
    public Integer getIdMaterial() { return idMaterial; }
    public void setIdMaterial(Integer idMaterial) { this.idMaterial = idMaterial; }
    public BigDecimal getPrecioSuministro() { return precioSuministro; }
    public void setPrecioSuministro(BigDecimal precioSuministro) { this.precioSuministro = precioSuministro; }

    @Override
    public String toString() {
        return "Proveedor " + idProveedor + " - Material " + idMaterial;
    }
}

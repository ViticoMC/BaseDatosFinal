package org.example.basedatosfinal.model;

import java.time.LocalDate;

public class Proyecto {
    private Integer idProyecto;
    private String codigoNombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFinPrevista;
    private Integer idCliente;

    public Proyecto() {}

    public Proyecto(String codigoNombre, LocalDate fechaInicio,
                    LocalDate fechaFinPrevista, Integer idCliente) {
        this.codigoNombre = codigoNombre;
        this.fechaInicio = fechaInicio;
        this.fechaFinPrevista = fechaFinPrevista;
        this.idCliente = idCliente;
    }

    public Integer getIdProyecto() { return idProyecto; }
    public void setIdProyecto(Integer idProyecto) { this.idProyecto = idProyecto; }
    public String getCodigoNombre() { return codigoNombre; }
    public void setCodigoNombre(String codigoNombre) { this.codigoNombre = codigoNombre; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFinPrevista() { return fechaFinPrevista; }
    public void setFechaFinPrevista(LocalDate fechaFinPrevista) { this.fechaFinPrevista = fechaFinPrevista; }
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    @Override
    public String toString() { return codigoNombre; }
}

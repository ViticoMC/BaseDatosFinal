package org.example.basedatosfinal.model;

import java.time.LocalDate;

public class LoteSalida {
    private Integer idLoteSalida;
    private LocalDate fechaEnvio;
    private String destino;

    public LoteSalida() {}

    public LoteSalida(LocalDate fechaEnvio, String destino) {
        this.fechaEnvio = fechaEnvio;
        this.destino = destino;
    }

    public Integer getIdLoteSalida() { return idLoteSalida; }
    public void setIdLoteSalida(Integer idLoteSalida) { this.idLoteSalida = idLoteSalida; }
    public LocalDate getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDate fechaEnvio) { this.fechaEnvio = fechaEnvio; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    @Override
    public String toString() { return "Lote #" + idLoteSalida + " -> " + destino; }
}

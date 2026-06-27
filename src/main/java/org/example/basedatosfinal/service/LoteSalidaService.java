package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.LoteSalidaDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.LoteSalida;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class LoteSalidaService {

    private final DatabaseConnection dbConnection;
    private final LoteSalidaDAO loteSalidaDAO;

    public LoteSalidaService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.loteSalidaDAO = new LoteSalidaDAO();
    }

    LoteSalidaService(DatabaseConnection dbConnection, LoteSalidaDAO loteSalidaDAO) {
        this.dbConnection = dbConnection;
        this.loteSalidaDAO = loteSalidaDAO;
    }

    public List<LoteSalida> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return loteSalidaDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar lotes de salida", e);
        }
    }

    public LoteSalida findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<LoteSalida> opt = loteSalidaDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Lote de salida no encontrado con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar lote de salida", e);
        }
    }

    public void save(LoteSalida lote) {
        validate(lote);
        try (Connection conn = dbConnection.getConnection()) {
            loteSalidaDAO.save(conn, lote);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar lote de salida", e);
        }
    }

    public void update(LoteSalida lote) {
        validate(lote);
        if (lote.getIdLoteSalida() == null) {
            throw new ValidacionException("ID de lote es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            loteSalidaDAO.update(conn, lote);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar lote de salida", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            loteSalidaDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar lote de salida", e);
        }
    }

    private void validate(LoteSalida lote) {
        if (lote.getFechaEnvio() == null) {
            throw new ValidacionException("La fecha de envío es obligatoria");
        }
        if (lote.getDestino() == null || lote.getDestino().trim().isEmpty()) {
            throw new ValidacionException("El destino es obligatorio");
        }
        if (lote.getDestino().length() > 255) {
            throw new ValidacionException("El destino no puede exceder 255 caracteres");
        }
    }
}

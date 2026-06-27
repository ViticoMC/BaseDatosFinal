package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.FacturaCompraDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.FacturaCompra;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class FacturaCompraService {

    private final DatabaseConnection dbConnection;
    private final FacturaCompraDAO facturaCompraDAO;

    public FacturaCompraService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.facturaCompraDAO = new FacturaCompraDAO();
    }

    FacturaCompraService(DatabaseConnection dbConnection, FacturaCompraDAO facturaCompraDAO) {
        this.dbConnection = dbConnection;
        this.facturaCompraDAO = facturaCompraDAO;
    }

    public List<FacturaCompra> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return facturaCompraDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar facturas de compra", e);
        }
    }

    public FacturaCompra findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<FacturaCompra> opt = facturaCompraDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Factura de compra no encontrada con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar factura de compra", e);
        }
    }

    public void save(FacturaCompra factura) {
        validate(factura);
        try (Connection conn = dbConnection.getConnection()) {
            facturaCompraDAO.save(conn, factura);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar factura de compra", e);
        }
    }

    public void update(FacturaCompra factura) {
        validate(factura);
        if (factura.getIdFacturaCompra() == null) {
            throw new ValidacionException("ID de factura es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            facturaCompraDAO.update(conn, factura);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar factura de compra", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            facturaCompraDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar factura de compra", e);
        }
    }

    private void validate(FacturaCompra factura) {
        if (factura.getNumero() == null || factura.getNumero().trim().isEmpty()) {
            throw new ValidacionException("El número de factura es obligatorio");
        }
        if (factura.getNumero().length() > 50) {
            throw new ValidacionException("El número no puede exceder 50 caracteres");
        }
        if (factura.getFechaEmision() == null) {
            throw new ValidacionException("La fecha de emisión es obligatoria");
        }
        if (factura.getMontoTotal() == null || factura.getMontoTotal().signum() < 0) {
            throw new ValidacionException("El monto total debe ser >= 0");
        }
    }
}

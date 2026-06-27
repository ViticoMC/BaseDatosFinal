package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.*;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class FacturaVentaService {

    private final DatabaseConnection dbConnection;
    private final FacturaVentaDAO facturaVentaDAO;
    private final ClienteDAO clienteDAO;
    private final LoteSalidaDAO loteSalidaDAO;

    public FacturaVentaService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.facturaVentaDAO = new FacturaVentaDAO();
        this.clienteDAO = new ClienteDAO();
        this.loteSalidaDAO = new LoteSalidaDAO();
    }

    FacturaVentaService(DatabaseConnection dbConnection, FacturaVentaDAO facturaVentaDAO,
                        ClienteDAO clienteDAO, LoteSalidaDAO loteSalidaDAO) {
        this.dbConnection = dbConnection;
        this.facturaVentaDAO = facturaVentaDAO;
        this.clienteDAO = clienteDAO;
        this.loteSalidaDAO = loteSalidaDAO;
    }

    public List<FacturaVenta> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return facturaVentaDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar facturas de venta", e);
        }
    }

    public FacturaVenta findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<FacturaVenta> opt = facturaVentaDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Factura de venta no encontrada con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar factura de venta", e);
        }
    }

    public List<FacturaVenta> findByClienteId(Integer clienteId) {
        try (Connection conn = dbConnection.getConnection()) {
            return facturaVentaDAO.findByClienteId(conn, clienteId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar facturas por cliente", e);
        }
    }

    public void save(FacturaVenta factura) {
        validate(factura);
        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (clienteDAO.findById(conn, factura.getIdCliente()).isEmpty()) {
                    throw new ValidacionException("El cliente especificado no existe");
                }
                if (loteSalidaDAO.findById(conn, factura.getIdLoteSalida()).isEmpty()) {
                    throw new ValidacionException("El lote de salida especificado no existe");
                }
                facturaVentaDAO.save(conn, factura);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (ValidacionException | EntidadNoEncontradaException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar factura de venta", e);
        }
    }

    public void update(FacturaVenta factura) {
        validate(factura);
        if (factura.getIdFacturaVenta() == null) {
            throw new ValidacionException("ID de factura es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            facturaVentaDAO.update(conn, factura);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar factura de venta", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            facturaVentaDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar factura de venta", e);
        }
    }

    private void validate(FacturaVenta factura) {
        if (factura.getNumero() == null || factura.getNumero().trim().isEmpty()) {
            throw new ValidacionException("El número de factura es obligatorio");
        }
        if (factura.getNumero().length() > 50) {
            throw new ValidacionException("El número no puede exceder 50 caracteres");
        }
        if (factura.getFecha() == null) {
            throw new ValidacionException("La fecha es obligatoria");
        }
        if (factura.getMontoTotal() == null || factura.getMontoTotal().signum() < 0) {
            throw new ValidacionException("El monto total debe ser >= 0");
        }
        if (factura.getIdCliente() == null) {
            throw new ValidacionException("El cliente es obligatorio");
        }
        if (factura.getIdLoteSalida() == null) {
            throw new ValidacionException("El lote de salida es obligatorio");
        }
    }
}

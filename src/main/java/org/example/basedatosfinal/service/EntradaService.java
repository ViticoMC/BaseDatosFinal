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

public class EntradaService {

    private final DatabaseConnection dbConnection;
    private final EntradaDAO entradaDAO;
    private final FacturaCompraDAO facturaCompraDAO;
    private final ProveedorDAO proveedorDAO;
    private final MaterialDAO materialDAO;
    private final ClienteDAO clienteDAO;

    public EntradaService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.entradaDAO = new EntradaDAO();
        this.facturaCompraDAO = new FacturaCompraDAO();
        this.proveedorDAO = new ProveedorDAO();
        this.materialDAO = new MaterialDAO();
        this.clienteDAO = new ClienteDAO();
    }

    EntradaService(DatabaseConnection dbConnection, EntradaDAO entradaDAO,
                   FacturaCompraDAO facturaCompraDAO, ProveedorDAO proveedorDAO,
                   MaterialDAO materialDAO, ClienteDAO clienteDAO) {
        this.dbConnection = dbConnection;
        this.entradaDAO = entradaDAO;
        this.facturaCompraDAO = facturaCompraDAO;
        this.proveedorDAO = proveedorDAO;
        this.materialDAO = materialDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Entrada> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return entradaDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar entradas", e);
        }
    }

    public Entrada findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Entrada> opt = entradaDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Entrada no encontrada con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar entrada", e);
        }
    }

    public List<Entrada> findByMaterialId(Integer materialId) {
        try (Connection conn = dbConnection.getConnection()) {
            return entradaDAO.findByMaterialId(conn, materialId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar entradas por material", e);
        }
    }

    public List<Entrada> findByFacturaCompraId(Integer facturaCompraId) {
        try (Connection conn = dbConnection.getConnection()) {
            return entradaDAO.findByFacturaCompraId(conn, facturaCompraId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar entradas por factura", e);
        }
    }

    public void save(Entrada entrada) {
        validate(entrada);
        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (facturaCompraDAO.findById(conn, entrada.getIdFacturaCompra()).isEmpty()) {
                    throw new ValidacionException("La factura de compra especificada no existe");
                }
                if (materialDAO.findById(conn, entrada.getIdMaterial()).isEmpty()) {
                    throw new ValidacionException("El material especificado no existe");
                }
                if (entrada.getIdProveedor() != null &&
                    proveedorDAO.findById(conn, entrada.getIdProveedor()).isEmpty()) {
                    throw new ValidacionException("El proveedor especificado no existe");
                }
                if (entrada.getIdClientePropietario() != null &&
                    clienteDAO.findById(conn, entrada.getIdClientePropietario()).isEmpty()) {
                    throw new ValidacionException("El cliente propietario especificado no existe");
                }
                entradaDAO.save(conn, entrada);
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
            throw new DatabaseAccessException("Error al guardar entrada", e);
        }
    }

    public void update(Entrada entrada) {
        validate(entrada);
        if (entrada.getIdEntrada() == null) {
            throw new ValidacionException("ID de entrada es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            entradaDAO.update(conn, entrada);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar entrada", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            entradaDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar entrada", e);
        }
    }

    private void validate(Entrada entrada) {
        if (entrada.getFechaRecepcion() == null) {
            throw new ValidacionException("La fecha de recepción es obligatoria");
        }
        if (entrada.getCantidadRecibida() == null ||
            entrada.getCantidadRecibida().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new ValidacionException("La cantidad recibida debe ser mayor a 0");
        }
        if (entrada.getCostoUnitario() == null ||
            entrada.getCostoUnitario().signum() < 0) {
            throw new ValidacionException("El costo unitario debe ser >= 0");
        }
        if (entrada.getIdFacturaCompra() == null) {
            throw new ValidacionException("La factura de compra es obligatoria");
        }
        if (entrada.getIdMaterial() == null) {
            throw new ValidacionException("El material es obligatorio");
        }
    }
}

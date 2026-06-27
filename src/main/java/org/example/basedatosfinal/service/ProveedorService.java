package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.ProveedorDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.Proveedor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProveedorService {

    private final DatabaseConnection dbConnection;
    private final ProveedorDAO proveedorDAO;

    public ProveedorService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.proveedorDAO = new ProveedorDAO();
    }

    ProveedorService(DatabaseConnection dbConnection, ProveedorDAO proveedorDAO) {
        this.dbConnection = dbConnection;
        this.proveedorDAO = proveedorDAO;
    }

    public List<Proveedor> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return proveedorDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar proveedores", e);
        }
    }

    public Proveedor findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Proveedor> opt = proveedorDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Proveedor no encontrado con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar proveedor", e);
        }
    }

    public void save(Proveedor proveedor) {
        validate(proveedor);
        try (Connection conn = dbConnection.getConnection()) {
            proveedorDAO.save(conn, proveedor);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar proveedor", e);
        }
    }

    public void update(Proveedor proveedor) {
        validate(proveedor);
        if (proveedor.getIdProveedor() == null) {
            throw new ValidacionException("ID de proveedor es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            proveedorDAO.update(conn, proveedor);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar proveedor", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            proveedorDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar proveedor", e);
        }
    }

    private void validate(Proveedor proveedor) {
        if (proveedor.getNombre() == null || proveedor.getNombre().trim().isEmpty()) {
            throw new ValidacionException("El nombre del proveedor es obligatorio");
        }
        if (proveedor.getNombre().length() > 150) {
            throw new ValidacionException("El nombre no puede exceder 150 caracteres");
        }
    }
}

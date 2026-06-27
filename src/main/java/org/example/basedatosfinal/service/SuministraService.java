package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.MaterialDAO;
import org.example.basedatosfinal.dao.ProveedorDAO;
import org.example.basedatosfinal.dao.SuministraDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.Material;
import org.example.basedatosfinal.model.Proveedor;
import org.example.basedatosfinal.model.Suministra;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SuministraService {

    private final DatabaseConnection dbConnection;
    private final SuministraDAO suministraDAO;
    private final ProveedorDAO proveedorDAO;
    private final MaterialDAO materialDAO;

    public SuministraService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.suministraDAO = new SuministraDAO();
        this.proveedorDAO = new ProveedorDAO();
        this.materialDAO = new MaterialDAO();
    }

    SuministraService(DatabaseConnection dbConnection, SuministraDAO suministraDAO,
                      ProveedorDAO proveedorDAO, MaterialDAO materialDAO) {
        this.dbConnection = dbConnection;
        this.suministraDAO = suministraDAO;
        this.proveedorDAO = proveedorDAO;
        this.materialDAO = materialDAO;
    }

    public List<Suministra> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return suministraDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar suministros", e);
        }
    }

    public Suministra findById(Integer idProveedor, Integer idMaterial) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Suministra> opt = suministraDAO.findById(conn, idProveedor, idMaterial);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Suministro no encontrado para proveedor " + idProveedor +
                    " y material " + idMaterial));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar suministro", e);
        }
    }

    public List<Suministra> findByProveedorId(Integer idProveedor) {
        try (Connection conn = dbConnection.getConnection()) {
            return suministraDAO.findByProveedorId(conn, idProveedor);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar suministros por proveedor", e);
        }
    }

    public List<Suministra> findByMaterialId(Integer idMaterial) {
        try (Connection conn = dbConnection.getConnection()) {
            return suministraDAO.findByMaterialId(conn, idMaterial);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar suministros por material", e);
        }
    }

    public void save(Suministra suministra) {
        validate(suministra);
        try (Connection conn = dbConnection.getConnection()) {
            if (proveedorDAO.findById(conn, suministra.getIdProveedor()).isEmpty()) {
                throw new ValidacionException("El proveedor especificado no existe");
            }
            if (materialDAO.findById(conn, suministra.getIdMaterial()).isEmpty()) {
                throw new ValidacionException("El material especificado no existe");
            }
            suministraDAO.save(conn, suministra);
        } catch (ValidacionException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar suministro", e);
        }
    }

    public void update(Suministra suministra) {
        validate(suministra);
        try (Connection conn = dbConnection.getConnection()) {
            suministraDAO.update(conn, suministra);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar suministro", e);
        }
    }

    public void delete(Integer idProveedor, Integer idMaterial) {
        try (Connection conn = dbConnection.getConnection()) {
            suministraDAO.delete(conn, idProveedor, idMaterial);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar suministro", e);
        }
    }

    private void validate(Suministra suministra) {
        if (suministra.getIdProveedor() == null) {
            throw new ValidacionException("El proveedor es obligatorio");
        }
        if (suministra.getIdMaterial() == null) {
            throw new ValidacionException("El material es obligatorio");
        }
        if (suministra.getPrecioSuministro() == null ||
            suministra.getPrecioSuministro().signum() < 0) {
            throw new ValidacionException("El precio de suministro debe ser >= 0");
        }
    }
}

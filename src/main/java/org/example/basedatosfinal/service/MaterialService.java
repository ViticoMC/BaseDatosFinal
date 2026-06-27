package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.CategoriaDAO;
import org.example.basedatosfinal.dao.MaterialDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.Material;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MaterialService {

    private final DatabaseConnection dbConnection;
    private final MaterialDAO materialDAO;
    private final CategoriaDAO categoriaDAO;

    public MaterialService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.materialDAO = new MaterialDAO();
        this.categoriaDAO = new CategoriaDAO();
    }

    MaterialService(DatabaseConnection dbConnection, MaterialDAO materialDAO, CategoriaDAO categoriaDAO) {
        this.dbConnection = dbConnection;
        this.materialDAO = materialDAO;
        this.categoriaDAO = categoriaDAO;
    }

    public List<Material> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return materialDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar materiales", e);
        }
    }

    public List<Material> findByCategoriaId(Integer categoriaId) {
        try (Connection conn = dbConnection.getConnection()) {
            return materialDAO.findByCategoriaId(conn, categoriaId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar materiales por categoría", e);
        }
    }

    public Material findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Material> opt = materialDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Material no encontrado con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar material", e);
        }
    }

    public void save(Material material) {
        validate(material);
        try (Connection conn = dbConnection.getConnection()) {
            if (categoriaDAO.findById(conn, material.getIdCategoria()).isEmpty()) {
                throw new ValidacionException("La categoría especificada no existe");
            }
            materialDAO.save(conn, material);
        } catch (ValidacionException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar material", e);
        }
    }

    public void update(Material material) {
        validate(material);
        if (material.getIdMaterial() == null) {
            throw new ValidacionException("ID de material es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            materialDAO.update(conn, material);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar material", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            materialDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar material", e);
        }
    }

    private void validate(Material material) {
        if (material.getNombre() == null || material.getNombre().trim().isEmpty()) {
            throw new ValidacionException("El nombre del material es obligatorio");
        }
        if (material.getNombre().length() > 100) {
            throw new ValidacionException("El nombre no puede exceder 100 caracteres");
        }
        if (material.getUnidadMedida() == null || material.getUnidadMedida().trim().isEmpty()) {
            throw new ValidacionException("La unidad de medida es obligatoria");
        }
        if (material.getUnidadMedida().length() > 50) {
            throw new ValidacionException("La unidad de medida no puede exceder 50 caracteres");
        }
        if (material.getStockMinimo() == null || material.getStockMinimo() < 0) {
            throw new ValidacionException("El stock mínimo debe ser >= 0");
        }
        if (material.getIdCategoria() == null) {
            throw new ValidacionException("La categoría es obligatoria");
        }
    }
}

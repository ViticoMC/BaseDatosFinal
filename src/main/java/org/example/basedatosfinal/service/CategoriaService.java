package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.CategoriaDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.Categoria;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CategoriaService {

    private final DatabaseConnection dbConnection;
    private final CategoriaDAO categoriaDAO;

    public CategoriaService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.categoriaDAO = new CategoriaDAO();
    }

    CategoriaService(DatabaseConnection dbConnection, CategoriaDAO categoriaDAO) {
        this.dbConnection = dbConnection;
        this.categoriaDAO = categoriaDAO;
    }

    public List<Categoria> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return categoriaDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar categorías", e);
        }
    }

    public Categoria findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Categoria> opt = categoriaDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Categoría no encontrada con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar categoría", e);
        }
    }

    public void save(Categoria categoria) {
        validate(categoria);
        try (Connection conn = dbConnection.getConnection()) {
            categoriaDAO.save(conn, categoria);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar categoría", e);
        }
    }

    public void update(Categoria categoria) {
        validate(categoria);
        if (categoria.getIdCategoria() == null) {
            throw new ValidacionException("ID de categoría es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            categoriaDAO.update(conn, categoria);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar categoría", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            categoriaDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar categoría", e);
        }
    }

    private void validate(Categoria categoria) {
        if (categoria.getNombre() == null || categoria.getNombre().trim().isEmpty()) {
            throw new ValidacionException("El nombre de la categoría es obligatorio");
        }
        if (categoria.getNombre().length() > 100) {
            throw new ValidacionException("El nombre no puede exceder 100 caracteres");
        }
    }
}

package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoriaDAO {

    public List<Categoria> findAll(Connection conn) {
        String sql = "SELECT * FROM categoria ORDER BY nombre";
        List<Categoria> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar categorías", e);
        }
        return result;
    }

    public Optional<Categoria> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM categoria WHERE id_categoria = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar categoría por ID", e);
        }
        return Optional.empty();
    }

    public void save(Connection conn, Categoria categoria) {
        String sql = "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?) RETURNING id_categoria";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    categoria.setIdCategoria(rs.getInt("id_categoria"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar categoría", e);
        }
    }

    public void update(Connection conn, Categoria categoria) {
        String sql = "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id_categoria = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setInt(3, categoria.getIdCategoria());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar categoría", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM categoria WHERE id_categoria = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar categoría", e);
        }
    }

    private Categoria mapRow(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setIdCategoria(rs.getInt("id_categoria"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        return c;
    }
}

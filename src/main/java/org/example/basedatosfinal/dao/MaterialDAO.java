package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaterialDAO {

    public List<Material> findAll(Connection conn) {
        String sql = "SELECT * FROM material ORDER BY nombre";
        List<Material> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar materiales", e);
        }
        return result;
    }

    public List<Material> findByCategoriaId(Connection conn, Integer categoriaId) {
        String sql = "SELECT * FROM material WHERE id_categoria = ? ORDER BY nombre";
        List<Material> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoriaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar materiales por categoría", e);
        }
        return result;
    }

    public Optional<Material> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM material WHERE id_material = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar material por ID", e);
        }
        return Optional.empty();
    }

    public void save(Connection conn, Material material) {
        String sql = "INSERT INTO material (nombre, descripcion, unidad_medida, stock_minimo, id_categoria) " +
                     "VALUES (?, ?, ?, ?, ?) RETURNING id_material";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, material.getNombre());
            stmt.setString(2, material.getDescripcion());
            stmt.setString(3, material.getUnidadMedida());
            stmt.setInt(4, material.getStockMinimo());
            stmt.setInt(5, material.getIdCategoria());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    material.setIdMaterial(rs.getInt("id_material"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar material", e);
        }
    }

    public void update(Connection conn, Material material) {
        String sql = "UPDATE material SET nombre = ?, descripcion = ?, unidad_medida = ?, " +
                     "stock_minimo = ?, id_categoria = ? WHERE id_material = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, material.getNombre());
            stmt.setString(2, material.getDescripcion());
            stmt.setString(3, material.getUnidadMedida());
            stmt.setInt(4, material.getStockMinimo());
            stmt.setInt(5, material.getIdCategoria());
            stmt.setInt(6, material.getIdMaterial());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar material", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM material WHERE id_material = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar material", e);
        }
    }

    private Material mapRow(ResultSet rs) throws SQLException {
        Material m = new Material();
        m.setIdMaterial(rs.getInt("id_material"));
        m.setNombre(rs.getString("nombre"));
        m.setDescripcion(rs.getString("descripcion"));
        m.setUnidadMedida(rs.getString("unidad_medida"));
        m.setStockMinimo(rs.getInt("stock_minimo"));
        m.setIdCategoria(rs.getInt("id_categoria"));
        return m;
    }
}

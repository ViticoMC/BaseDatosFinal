package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProveedorDAO {

    public List<Proveedor> findAll(Connection conn) {
        String sql = "SELECT * FROM proveedor ORDER BY nombre";
        List<Proveedor> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar proveedores", e);
        }
        return result;
    }

    public Optional<Proveedor> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM proveedor WHERE id_proveedor = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar proveedor por ID", e);
        }
        return Optional.empty();
    }

    public void save(Connection conn, Proveedor proveedor) {
        String sql = "INSERT INTO proveedor (nombre, telefono, correo) VALUES (?, ?, ?) RETURNING id_proveedor";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getTelefono());
            stmt.setString(3, proveedor.getCorreo());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    proveedor.setIdProveedor(rs.getInt("id_proveedor"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar proveedor", e);
        }
    }

    public void update(Connection conn, Proveedor proveedor) {
        String sql = "UPDATE proveedor SET nombre = ?, telefono = ?, correo = ? WHERE id_proveedor = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getTelefono());
            stmt.setString(3, proveedor.getCorreo());
            stmt.setInt(4, proveedor.getIdProveedor());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar proveedor", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM proveedor WHERE id_proveedor = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar proveedor", e);
        }
    }

    private Proveedor mapRow(ResultSet rs) throws SQLException {
        Proveedor p = new Proveedor();
        p.setIdProveedor(rs.getInt("id_proveedor"));
        p.setNombre(rs.getString("nombre"));
        p.setTelefono(rs.getString("telefono"));
        p.setCorreo(rs.getString("correo"));
        return p;
    }
}

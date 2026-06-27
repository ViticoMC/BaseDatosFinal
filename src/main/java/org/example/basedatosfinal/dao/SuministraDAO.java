package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Suministra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SuministraDAO {

    public List<Suministra> findAll(Connection conn) {
        String sql = "SELECT * FROM suministra ORDER BY id_proveedor, id_material";
        List<Suministra> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar suministros", e);
        }
        return result;
    }

    public Optional<Suministra> findById(Connection conn, Integer idProveedor, Integer idMaterial) {
        String sql = "SELECT * FROM suministra WHERE id_proveedor = ? AND id_material = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProveedor);
            stmt.setInt(2, idMaterial);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar suministro", e);
        }
        return Optional.empty();
    }

    public List<Suministra> findByProveedorId(Connection conn, Integer idProveedor) {
        String sql = "SELECT * FROM suministra WHERE id_proveedor = ? ORDER BY id_material";
        List<Suministra> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProveedor);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar suministros por proveedor", e);
        }
        return result;
    }

    public List<Suministra> findByMaterialId(Connection conn, Integer idMaterial) {
        String sql = "SELECT * FROM suministra WHERE id_material = ? ORDER BY id_proveedor";
        List<Suministra> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMaterial);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar suministros por material", e);
        }
        return result;
    }

    public void save(Connection conn, Suministra suministra) {
        String sql = "INSERT INTO suministra (id_proveedor, id_material, precio_suministro) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, suministra.getIdProveedor());
            stmt.setInt(2, suministra.getIdMaterial());
            stmt.setBigDecimal(3, suministra.getPrecioSuministro());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar suministro", e);
        }
    }

    public void update(Connection conn, Suministra suministra) {
        String sql = "UPDATE suministra SET precio_suministro = ? WHERE id_proveedor = ? AND id_material = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, suministra.getPrecioSuministro());
            stmt.setInt(2, suministra.getIdProveedor());
            stmt.setInt(3, suministra.getIdMaterial());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar suministro", e);
        }
    }

    public void delete(Connection conn, Integer idProveedor, Integer idMaterial) {
        String sql = "DELETE FROM suministra WHERE id_proveedor = ? AND id_material = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProveedor);
            stmt.setInt(2, idMaterial);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar suministro", e);
        }
    }

    private Suministra mapRow(ResultSet rs) throws SQLException {
        Suministra s = new Suministra();
        s.setIdProveedor(rs.getInt("id_proveedor"));
        s.setIdMaterial(rs.getInt("id_material"));
        s.setPrecioSuministro(rs.getBigDecimal("precio_suministro"));
        return s;
    }
}

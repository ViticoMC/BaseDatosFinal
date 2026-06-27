package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.FacturaCompra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FacturaCompraDAO {

    public List<FacturaCompra> findAll(Connection conn) {
        String sql = "SELECT * FROM factura_compra ORDER BY fecha_emision DESC";
        List<FacturaCompra> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar facturas de compra", e);
        }
        return result;
    }

    public Optional<FacturaCompra> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM factura_compra WHERE id_factura_compra = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar factura de compra por ID", e);
        }
        return Optional.empty();
    }

    public void save(Connection conn, FacturaCompra factura) {
        String sql = "INSERT INTO factura_compra (numero, fecha_emision, monto_total) " +
                     "VALUES (?, ?, ?) RETURNING id_factura_compra";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, factura.getNumero());
            stmt.setDate(2, java.sql.Date.valueOf(factura.getFechaEmision()));
            stmt.setBigDecimal(3, factura.getMontoTotal());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    factura.setIdFacturaCompra(rs.getInt("id_factura_compra"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar factura de compra", e);
        }
    }

    public void update(Connection conn, FacturaCompra factura) {
        String sql = "UPDATE factura_compra SET numero = ?, fecha_emision = ?, monto_total = ? WHERE id_factura_compra = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, factura.getNumero());
            stmt.setDate(2, java.sql.Date.valueOf(factura.getFechaEmision()));
            stmt.setBigDecimal(3, factura.getMontoTotal());
            stmt.setInt(4, factura.getIdFacturaCompra());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar factura de compra", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM factura_compra WHERE id_factura_compra = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar factura de compra", e);
        }
    }

    private FacturaCompra mapRow(ResultSet rs) throws SQLException {
        FacturaCompra f = new FacturaCompra();
        f.setIdFacturaCompra(rs.getInt("id_factura_compra"));
        f.setNumero(rs.getString("numero"));
        f.setFechaEmision(rs.getDate("fecha_emision").toLocalDate());
        f.setMontoTotal(rs.getBigDecimal("monto_total"));
        return f;
    }
}

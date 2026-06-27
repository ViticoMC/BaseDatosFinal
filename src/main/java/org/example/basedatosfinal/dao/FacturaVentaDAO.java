package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.FacturaVenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FacturaVentaDAO {

    public List<FacturaVenta> findAll(Connection conn) {
        String sql = "SELECT * FROM factura_venta ORDER BY fecha DESC";
        List<FacturaVenta> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar facturas de venta", e);
        }
        return result;
    }

    public Optional<FacturaVenta> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM factura_venta WHERE id_factura_venta = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar factura de venta por ID", e);
        }
        return Optional.empty();
    }

    public List<FacturaVenta> findByClienteId(Connection conn, Integer clienteId) {
        String sql = "SELECT * FROM factura_venta WHERE id_cliente = ? ORDER BY fecha DESC";
        List<FacturaVenta> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar facturas por cliente", e);
        }
        return result;
    }

    public void save(Connection conn, FacturaVenta factura) {
        String sql = "INSERT INTO factura_venta (numero, fecha, monto_total, id_cliente, id_lote_salida) " +
                     "VALUES (?, ?, ?, ?, ?) RETURNING id_factura_venta";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, factura.getNumero());
            stmt.setDate(2, java.sql.Date.valueOf(factura.getFecha()));
            stmt.setBigDecimal(3, factura.getMontoTotal());
            stmt.setInt(4, factura.getIdCliente());
            stmt.setInt(5, factura.getIdLoteSalida());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    factura.setIdFacturaVenta(rs.getInt("id_factura_venta"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar factura de venta", e);
        }
    }

    public void update(Connection conn, FacturaVenta factura) {
        String sql = "UPDATE factura_venta SET numero = ?, fecha = ?, monto_total = ?, " +
                     "id_cliente = ?, id_lote_salida = ? WHERE id_factura_venta = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, factura.getNumero());
            stmt.setDate(2, java.sql.Date.valueOf(factura.getFecha()));
            stmt.setBigDecimal(3, factura.getMontoTotal());
            stmt.setInt(4, factura.getIdCliente());
            stmt.setInt(5, factura.getIdLoteSalida());
            stmt.setInt(6, factura.getIdFacturaVenta());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar factura de venta", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM factura_venta WHERE id_factura_venta = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar factura de venta", e);
        }
    }

    private FacturaVenta mapRow(ResultSet rs) throws SQLException {
        FacturaVenta f = new FacturaVenta();
        f.setIdFacturaVenta(rs.getInt("id_factura_venta"));
        f.setNumero(rs.getString("numero"));
        f.setFecha(rs.getDate("fecha").toLocalDate());
        f.setMontoTotal(rs.getBigDecimal("monto_total"));
        f.setIdCliente(rs.getInt("id_cliente"));
        f.setIdLoteSalida(rs.getInt("id_lote_salida"));
        return f;
    }
}

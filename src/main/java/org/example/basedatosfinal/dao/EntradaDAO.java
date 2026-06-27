package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Entrada;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EntradaDAO {

    public List<Entrada> findAll(Connection conn) {
        String sql = "SELECT * FROM entrada ORDER BY fecha_recepcion DESC";
        List<Entrada> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar entradas", e);
        }
        return result;
    }

    public Optional<Entrada> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM entrada WHERE id_entrada = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar entrada por ID", e);
        }
        return Optional.empty();
    }

    public List<Entrada> findByMaterialId(Connection conn, Integer materialId) {
        String sql = "SELECT * FROM entrada WHERE id_material = ? ORDER BY fecha_recepcion DESC";
        List<Entrada> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, materialId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar entradas por material", e);
        }
        return result;
    }

    public List<Entrada> findByFacturaCompraId(Connection conn, Integer facturaCompraId) {
        String sql = "SELECT * FROM entrada WHERE id_factura_compra = ? ORDER BY id_material";
        List<Entrada> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, facturaCompraId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar entradas por factura", e);
        }
        return result;
    }

    public void save(Connection conn, Entrada entrada) {
        String sql = "INSERT INTO entrada (fecha_recepcion, cantidad_recibida, costo_unitario, " +
                     "fecha_caducidad, id_factura_compra, id_proveedor, id_material, id_cliente_propietario) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_entrada";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(entrada.getFechaRecepcion()));
            stmt.setBigDecimal(2, entrada.getCantidadRecibida());
            stmt.setBigDecimal(3, entrada.getCostoUnitario());
            stmt.setDate(4, entrada.getFechaCaducidad() != null
                    ? java.sql.Date.valueOf(entrada.getFechaCaducidad()) : null);
            stmt.setInt(5, entrada.getIdFacturaCompra());
            stmt.setObject(6, entrada.getIdProveedor());
            stmt.setInt(7, entrada.getIdMaterial());
            stmt.setObject(8, entrada.getIdClientePropietario());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    entrada.setIdEntrada(rs.getInt("id_entrada"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar entrada", e);
        }
    }

    public void update(Connection conn, Entrada entrada) {
        String sql = "UPDATE entrada SET fecha_recepcion = ?, cantidad_recibida = ?, costo_unitario = ?, " +
                     "fecha_caducidad = ?, id_factura_compra = ?, id_proveedor = ?, id_material = ?, " +
                     "id_cliente_propietario = ? WHERE id_entrada = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(entrada.getFechaRecepcion()));
            stmt.setBigDecimal(2, entrada.getCantidadRecibida());
            stmt.setBigDecimal(3, entrada.getCostoUnitario());
            stmt.setDate(4, entrada.getFechaCaducidad() != null
                    ? java.sql.Date.valueOf(entrada.getFechaCaducidad()) : null);
            stmt.setInt(5, entrada.getIdFacturaCompra());
            stmt.setObject(6, entrada.getIdProveedor());
            stmt.setInt(7, entrada.getIdMaterial());
            stmt.setObject(8, entrada.getIdClientePropietario());
            stmt.setInt(9, entrada.getIdEntrada());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar entrada", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM entrada WHERE id_entrada = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar entrada", e);
        }
    }

    private Entrada mapRow(ResultSet rs) throws SQLException {
        Entrada e = new Entrada();
        e.setIdEntrada(rs.getInt("id_entrada"));
        e.setFechaRecepcion(rs.getDate("fecha_recepcion").toLocalDate());
        e.setCantidadRecibida(rs.getBigDecimal("cantidad_recibida"));
        e.setCostoUnitario(rs.getBigDecimal("costo_unitario"));
        java.sql.Date cad = rs.getDate("fecha_caducidad");
        if (cad != null) e.setFechaCaducidad(cad.toLocalDate());
        e.setIdFacturaCompra(rs.getInt("id_factura_compra"));
        int prov = rs.getInt("id_proveedor");
        if (!rs.wasNull()) e.setIdProveedor(prov);
        e.setIdMaterial(rs.getInt("id_material"));
        int cli = rs.getInt("id_cliente_propietario");
        if (!rs.wasNull()) e.setIdClientePropietario(cli);
        return e;
    }
}

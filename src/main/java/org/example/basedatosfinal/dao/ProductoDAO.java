package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoDAO {

    public List<Producto> findAll(Connection conn) {
        String sql = "SELECT * FROM producto ORDER BY fecha_produccion DESC";
        List<Producto> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar productos", e);
        }
        return result;
    }

    public Optional<Producto> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM producto WHERE id_producto = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar producto por ID", e);
        }
        return Optional.empty();
    }

    public List<Producto> findByProyectoId(Connection conn, Integer proyectoId) {
        String sql = "SELECT * FROM producto WHERE id_proyecto = ? ORDER BY nombre";
        List<Producto> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, proyectoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar productos por proyecto", e);
        }
        return result;
    }

    public List<Producto> findByLoteSalidaId(Connection conn, Integer loteSalidaId) {
        String sql = "SELECT * FROM producto WHERE id_lote_salida = ? ORDER BY nombre";
        List<Producto> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, loteSalidaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar productos por lote de salida", e);
        }
        return result;
    }

    public void save(Connection conn, Producto producto) {
        String sql = "INSERT INTO producto (nombre, cantidad_producida, fecha_produccion, " +
                     "precio_venta_unitario, id_proyecto, id_lote_salida) " +
                     "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_producto";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, producto.getNombre());
            stmt.setInt(2, producto.getCantidadProducida());
            stmt.setDate(3, java.sql.Date.valueOf(producto.getFechaProduccion()));
            stmt.setBigDecimal(4, producto.getPrecioVentaUnitario());
            stmt.setInt(5, producto.getIdProyecto());
            stmt.setObject(6, producto.getIdLoteSalida());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    producto.setIdProducto(rs.getInt("id_producto"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar producto", e);
        }
    }

    public void update(Connection conn, Producto producto) {
        String sql = "UPDATE producto SET nombre = ?, cantidad_producida = ?, fecha_produccion = ?, " +
                     "precio_venta_unitario = ?, id_proyecto = ?, id_lote_salida = ? WHERE id_producto = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, producto.getNombre());
            stmt.setInt(2, producto.getCantidadProducida());
            stmt.setDate(3, java.sql.Date.valueOf(producto.getFechaProduccion()));
            stmt.setBigDecimal(4, producto.getPrecioVentaUnitario());
            stmt.setInt(5, producto.getIdProyecto());
            stmt.setObject(6, producto.getIdLoteSalida());
            stmt.setInt(7, producto.getIdProducto());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar producto", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar producto", e);
        }
    }

    private Producto mapRow(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setNombre(rs.getString("nombre"));
        p.setCantidadProducida(rs.getInt("cantidad_producida"));
        p.setFechaProduccion(rs.getDate("fecha_produccion").toLocalDate());
        p.setPrecioVentaUnitario(rs.getBigDecimal("precio_venta_unitario"));
        p.setIdProyecto(rs.getInt("id_proyecto"));
        int lote = rs.getInt("id_lote_salida");
        if (!rs.wasNull()) p.setIdLoteSalida(lote);
        return p;
    }
}

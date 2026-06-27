package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Salida;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SalidaDAO {

    public List<Salida> findAll(Connection conn) {
        String sql = "SELECT * FROM salida ORDER BY fecha DESC";
        List<Salida> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar salidas", e);
        }
        return result;
    }

    public Optional<Salida> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM salida WHERE id_salida = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar salida por ID", e);
        }
        return Optional.empty();
    }

    public List<Salida> findByProyectoId(Connection conn, Integer proyectoId) {
        String sql = "SELECT * FROM salida WHERE id_proyecto = ? ORDER BY fecha DESC";
        List<Salida> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, proyectoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar salidas por proyecto", e);
        }
        return result;
    }

    public List<Salida> findByEntradaId(Connection conn, Integer entradaId) {
        String sql = "SELECT * FROM salida WHERE id_entrada = ? ORDER BY fecha";
        List<Salida> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, entradaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar salidas por entrada", e);
        }
        return result;
    }

    public void save(Connection conn, Salida salida) {
        String sql = "INSERT INTO salida (fecha, cantidad, id_entrada, id_proyecto) " +
                     "VALUES (?, ?, ?, ?) RETURNING id_salida";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(salida.getFecha()));
            stmt.setBigDecimal(2, salida.getCantidad());
            stmt.setInt(3, salida.getIdEntrada());
            stmt.setInt(4, salida.getIdProyecto());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    salida.setIdSalida(rs.getInt("id_salida"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar salida", e);
        }
    }

    public void update(Connection conn, Salida salida) {
        String sql = "UPDATE salida SET fecha = ?, cantidad = ?, id_entrada = ?, id_proyecto = ? WHERE id_salida = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(salida.getFecha()));
            stmt.setBigDecimal(2, salida.getCantidad());
            stmt.setInt(3, salida.getIdEntrada());
            stmt.setInt(4, salida.getIdProyecto());
            stmt.setInt(5, salida.getIdSalida());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar salida", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM salida WHERE id_salida = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar salida", e);
        }
    }

    private Salida mapRow(ResultSet rs) throws SQLException {
        Salida s = new Salida();
        s.setIdSalida(rs.getInt("id_salida"));
        s.setFecha(rs.getDate("fecha").toLocalDate());
        s.setCantidad(rs.getBigDecimal("cantidad"));
        s.setIdEntrada(rs.getInt("id_entrada"));
        s.setIdProyecto(rs.getInt("id_proyecto"));
        return s;
    }
}

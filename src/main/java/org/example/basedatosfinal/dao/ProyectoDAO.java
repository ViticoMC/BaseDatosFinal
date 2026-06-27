package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.Proyecto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProyectoDAO {

    public List<Proyecto> findAll(Connection conn) {
        String sql = "SELECT * FROM proyecto ORDER BY fecha_inicio DESC";
        List<Proyecto> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar proyectos", e);
        }
        return result;
    }

    public Optional<Proyecto> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM proyecto WHERE id_proyecto = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar proyecto por ID", e);
        }
        return Optional.empty();
    }

    public List<Proyecto> findByClienteId(Connection conn, Integer clienteId) {
        String sql = "SELECT * FROM proyecto WHERE id_cliente = ? ORDER BY fecha_inicio DESC";
        List<Proyecto> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar proyectos por cliente", e);
        }
        return result;
    }

    public void save(Connection conn, Proyecto proyecto) {
        String sql = "INSERT INTO proyecto (codigo_nombre, fecha_inicio, fecha_fin_prevista, id_cliente) " +
                     "VALUES (?, ?, ?, ?) RETURNING id_proyecto";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, proyecto.getCodigoNombre());
            stmt.setDate(2, java.sql.Date.valueOf(proyecto.getFechaInicio()));
            stmt.setDate(3, proyecto.getFechaFinPrevista() != null
                    ? java.sql.Date.valueOf(proyecto.getFechaFinPrevista()) : null);
            stmt.setInt(4, proyecto.getIdCliente());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    proyecto.setIdProyecto(rs.getInt("id_proyecto"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar proyecto", e);
        }
    }

    public void update(Connection conn, Proyecto proyecto) {
        String sql = "UPDATE proyecto SET codigo_nombre = ?, fecha_inicio = ?, fecha_fin_prevista = ?, " +
                     "id_cliente = ? WHERE id_proyecto = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, proyecto.getCodigoNombre());
            stmt.setDate(2, java.sql.Date.valueOf(proyecto.getFechaInicio()));
            stmt.setDate(3, proyecto.getFechaFinPrevista() != null
                    ? java.sql.Date.valueOf(proyecto.getFechaFinPrevista()) : null);
            stmt.setInt(4, proyecto.getIdCliente());
            stmt.setInt(5, proyecto.getIdProyecto());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar proyecto", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM proyecto WHERE id_proyecto = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar proyecto", e);
        }
    }

    private Proyecto mapRow(ResultSet rs) throws SQLException {
        Proyecto p = new Proyecto();
        p.setIdProyecto(rs.getInt("id_proyecto"));
        p.setCodigoNombre(rs.getString("codigo_nombre"));
        p.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        java.sql.Date fin = rs.getDate("fecha_fin_prevista");
        if (fin != null) p.setFechaFinPrevista(fin.toLocalDate());
        p.setIdCliente(rs.getInt("id_cliente"));
        return p;
    }
}

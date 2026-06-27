package org.example.basedatosfinal.dao;

import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.model.LoteSalida;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoteSalidaDAO {

    public List<LoteSalida> findAll(Connection conn) {
        String sql = "SELECT * FROM lote_salida ORDER BY fecha_envio DESC";
        List<LoteSalida> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar lotes de salida", e);
        }
        return result;
    }

    public Optional<LoteSalida> findById(Connection conn, Integer id) {
        String sql = "SELECT * FROM lote_salida WHERE id_lote_salida = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar lote de salida por ID", e);
        }
        return Optional.empty();
    }

    public void save(Connection conn, LoteSalida lote) {
        String sql = "INSERT INTO lote_salida (fecha_envio, destino) VALUES (?, ?) RETURNING id_lote_salida";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(lote.getFechaEnvio()));
            stmt.setString(2, lote.getDestino());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    lote.setIdLoteSalida(rs.getInt("id_lote_salida"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar lote de salida", e);
        }
    }

    public void update(Connection conn, LoteSalida lote) {
        String sql = "UPDATE lote_salida SET fecha_envio = ?, destino = ? WHERE id_lote_salida = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(lote.getFechaEnvio()));
            stmt.setString(2, lote.getDestino());
            stmt.setInt(3, lote.getIdLoteSalida());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar lote de salida", e);
        }
    }

    public void delete(Connection conn, Integer id) {
        String sql = "DELETE FROM lote_salida WHERE id_lote_salida = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar lote de salida", e);
        }
    }

    private LoteSalida mapRow(ResultSet rs) throws SQLException {
        LoteSalida l = new LoteSalida();
        l.setIdLoteSalida(rs.getInt("id_lote_salida"));
        l.setFechaEnvio(rs.getDate("fecha_envio").toLocalDate());
        l.setDestino(rs.getString("destino"));
        return l;
    }
}

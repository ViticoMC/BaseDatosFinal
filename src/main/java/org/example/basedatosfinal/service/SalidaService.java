package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.*;
import org.example.basedatosfinal.exception.*;
import org.example.basedatosfinal.model.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SalidaService {

    private final DatabaseConnection dbConnection;
    private final SalidaDAO salidaDAO;
    private final EntradaDAO entradaDAO;
    private final ProyectoDAO proyectoDAO;

    public SalidaService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.salidaDAO = new SalidaDAO();
        this.entradaDAO = new EntradaDAO();
        this.proyectoDAO = new ProyectoDAO();
    }

    SalidaService(DatabaseConnection dbConnection, SalidaDAO salidaDAO,
                  EntradaDAO entradaDAO, ProyectoDAO proyectoDAO) {
        this.dbConnection = dbConnection;
        this.salidaDAO = salidaDAO;
        this.entradaDAO = entradaDAO;
        this.proyectoDAO = proyectoDAO;
    }

    public List<Salida> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return salidaDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar salidas", e);
        }
    }

    public Salida findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Salida> opt = salidaDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Salida no encontrada con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar salida", e);
        }
    }

    public List<Salida> findByProyectoId(Integer proyectoId) {
        try (Connection conn = dbConnection.getConnection()) {
            return salidaDAO.findByProyectoId(conn, proyectoId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar salidas por proyecto", e);
        }
    }

    public void save(Salida salida) {
        validate(salida);
        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Entrada entrada = entradaDAO.findById(conn, salida.getIdEntrada())
                        .orElseThrow(() -> new ValidacionException(
                                "La entrada especificada no existe"));

                if (proyectoDAO.findById(conn, salida.getIdProyecto()).isEmpty()) {
                    throw new ValidacionException("El proyecto especificado no existe");
                }

                BigDecimal stockActual = obtenerStockActual(conn, entrada.getIdMaterial());
                List<Salida> salidasPrevias = salidaDAO.findByEntradaId(conn, salida.getIdEntrada());
                BigDecimal totalSalido = salidasPrevias.stream()
                        .map(Salida::getCantidad)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal disponible = entrada.getCantidadRecibida().subtract(totalSalido);

                if (salida.getCantidad().compareTo(disponible) > 0) {
                    throw new StockInsuficienteException(
                            String.format("Stock insuficiente. Disponible: %.2f, solicitado: %.2f",
                                    disponible, salida.getCantidad()));
                }

                salidaDAO.save(conn, salida);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (ValidacionException | StockInsuficienteException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar salida", e);
        }
    }

    public void update(Salida salida) {
        validate(salida);
        if (salida.getIdSalida() == null) {
            throw new ValidacionException("ID de salida es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            salidaDAO.update(conn, salida);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar salida", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            salidaDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar salida", e);
        }
    }

    public BigDecimal obtenerStockActual(Integer materialId) {
        try (Connection conn = dbConnection.getConnection()) {
            return obtenerStockActual(conn, materialId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al calcular stock actual", e);
        }
    }

    private BigDecimal obtenerStockActual(Connection conn, Integer materialId) {
        List<Entrada> entradas = entradaDAO.findByMaterialId(conn, materialId);
        BigDecimal totalEntradas = entradas.stream()
                .map(Entrada::getCantidadRecibida)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSalidas = BigDecimal.ZERO;
        for (Entrada e : entradas) {
            List<Salida> salidas = salidaDAO.findByEntradaId(conn, e.getIdEntrada());
            totalSalidas = totalSalidas.add(salidas.stream()
                    .map(Salida::getCantidad)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        return totalEntradas.subtract(totalSalidas);
    }

    private void validate(Salida salida) {
        if (salida.getFecha() == null) {
            throw new ValidacionException("La fecha es obligatoria");
        }
        if (salida.getCantidad() == null ||
            salida.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacionException("La cantidad debe ser mayor a 0");
        }
        if (salida.getIdEntrada() == null) {
            throw new ValidacionException("La entrada es obligatoria");
        }
        if (salida.getIdProyecto() == null) {
            throw new ValidacionException("El proyecto es obligatorio");
        }
    }
}

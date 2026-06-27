package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.ClienteDAO;
import org.example.basedatosfinal.dao.ProyectoDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.Proyecto;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProyectoService {

    private final DatabaseConnection dbConnection;
    private final ProyectoDAO proyectoDAO;
    private final ClienteDAO clienteDAO;

    public ProyectoService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.proyectoDAO = new ProyectoDAO();
        this.clienteDAO = new ClienteDAO();
    }

    ProyectoService(DatabaseConnection dbConnection, ProyectoDAO proyectoDAO, ClienteDAO clienteDAO) {
        this.dbConnection = dbConnection;
        this.proyectoDAO = proyectoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Proyecto> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return proyectoDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar proyectos", e);
        }
    }

    public Proyecto findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Proyecto> opt = proyectoDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Proyecto no encontrado con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar proyecto", e);
        }
    }

    public List<Proyecto> findByClienteId(Integer clienteId) {
        try (Connection conn = dbConnection.getConnection()) {
            return proyectoDAO.findByClienteId(conn, clienteId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar proyectos por cliente", e);
        }
    }

    public void save(Proyecto proyecto) {
        validate(proyecto);
        try (Connection conn = dbConnection.getConnection()) {
            if (clienteDAO.findById(conn, proyecto.getIdCliente()).isEmpty()) {
                throw new ValidacionException("El cliente especificado no existe");
            }
            proyectoDAO.save(conn, proyecto);
        } catch (ValidacionException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar proyecto", e);
        }
    }

    public void update(Proyecto proyecto) {
        validate(proyecto);
        if (proyecto.getIdProyecto() == null) {
            throw new ValidacionException("ID de proyecto es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            proyectoDAO.update(conn, proyecto);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar proyecto", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            proyectoDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar proyecto", e);
        }
    }

    private void validate(Proyecto proyecto) {
        if (proyecto.getCodigoNombre() == null || proyecto.getCodigoNombre().trim().isEmpty()) {
            throw new ValidacionException("El código o nombre del proyecto es obligatorio");
        }
        if (proyecto.getCodigoNombre().length() > 150) {
            throw new ValidacionException("El código no puede exceder 150 caracteres");
        }
        if (proyecto.getFechaInicio() == null) {
            throw new ValidacionException("La fecha de inicio es obligatoria");
        }
        if (proyecto.getIdCliente() == null) {
            throw new ValidacionException("El cliente es obligatorio");
        }
    }
}

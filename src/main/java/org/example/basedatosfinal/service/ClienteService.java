package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.ClienteDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.Cliente;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClienteService {

    private final DatabaseConnection dbConnection;
    private final ClienteDAO clienteDAO;

    public ClienteService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.clienteDAO = new ClienteDAO();
    }

    ClienteService(DatabaseConnection dbConnection, ClienteDAO clienteDAO) {
        this.dbConnection = dbConnection;
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return clienteDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar clientes", e);
        }
    }

    public Cliente findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Cliente> opt = clienteDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Cliente no encontrado con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar cliente", e);
        }
    }

    public void save(Cliente cliente) {
        validate(cliente);
        try (Connection conn = dbConnection.getConnection()) {
            clienteDAO.save(conn, cliente);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar cliente", e);
        }
    }

    public void update(Cliente cliente) {
        validate(cliente);
        if (cliente.getIdCliente() == null) {
            throw new ValidacionException("ID de cliente es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            clienteDAO.update(conn, cliente);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar cliente", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            clienteDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar cliente", e);
        }
    }

    private void validate(Cliente cliente) {
        if (cliente.getNombre() == null || cliente.getNombre().trim().isEmpty()) {
            throw new ValidacionException("El nombre del cliente es obligatorio");
        }
        if (cliente.getNombre().length() > 150) {
            throw new ValidacionException("El nombre no puede exceder 150 caracteres");
        }
    }
}

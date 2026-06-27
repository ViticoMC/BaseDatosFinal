package org.example.basedatosfinal.service;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.dao.LoteSalidaDAO;
import org.example.basedatosfinal.dao.ProductoDAO;
import org.example.basedatosfinal.dao.ProyectoDAO;
import org.example.basedatosfinal.exception.DatabaseAccessException;
import org.example.basedatosfinal.exception.EntidadNoEncontradaException;
import org.example.basedatosfinal.exception.ValidacionException;
import org.example.basedatosfinal.model.LoteSalida;
import org.example.basedatosfinal.model.Producto;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductoService {

    private final DatabaseConnection dbConnection;
    private final ProductoDAO productoDAO;
    private final ProyectoDAO proyectoDAO;
    private final LoteSalidaDAO loteSalidaDAO;

    public ProductoService() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.productoDAO = new ProductoDAO();
        this.proyectoDAO = new ProyectoDAO();
        this.loteSalidaDAO = new LoteSalidaDAO();
    }

    ProductoService(DatabaseConnection dbConnection, ProductoDAO productoDAO,
                    ProyectoDAO proyectoDAO, LoteSalidaDAO loteSalidaDAO) {
        this.dbConnection = dbConnection;
        this.productoDAO = productoDAO;
        this.proyectoDAO = proyectoDAO;
        this.loteSalidaDAO = loteSalidaDAO;
    }

    public List<Producto> findAll() {
        try (Connection conn = dbConnection.getConnection()) {
            return productoDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al listar productos", e);
        }
    }

    public Producto findById(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            Optional<Producto> opt = productoDAO.findById(conn, id);
            return opt.orElseThrow(() -> new EntidadNoEncontradaException(
                    "Producto no encontrado con ID: " + id));
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar producto", e);
        }
    }

    public List<Producto> findByProyectoId(Integer proyectoId) {
        try (Connection conn = dbConnection.getConnection()) {
            return productoDAO.findByProyectoId(conn, proyectoId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar productos por proyecto", e);
        }
    }

    public List<Producto> findByLoteSalidaId(Integer loteSalidaId) {
        try (Connection conn = dbConnection.getConnection()) {
            return productoDAO.findByLoteSalidaId(conn, loteSalidaId);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al buscar productos por lote", e);
        }
    }

    public void save(Producto producto) {
        validate(producto);
        try (Connection conn = dbConnection.getConnection()) {
            if (proyectoDAO.findById(conn, producto.getIdProyecto()).isEmpty()) {
                throw new ValidacionException("El proyecto especificado no existe");
            }
            productoDAO.save(conn, producto);
        } catch (ValidacionException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al guardar producto", e);
        }
    }

    public void update(Producto producto) {
        validate(producto);
        if (producto.getIdProducto() == null) {
            throw new ValidacionException("ID de producto es obligatorio para actualizar");
        }
        try (Connection conn = dbConnection.getConnection()) {
            productoDAO.update(conn, producto);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al actualizar producto", e);
        }
    }

    public void asignarALote(Integer productoId, Integer loteSalidaId) {
        if (productoId == null || loteSalidaId == null) {
            throw new ValidacionException("Producto y lote son obligatorios");
        }
        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Producto producto = productoDAO.findById(conn, productoId)
                        .orElseThrow(() -> new EntidadNoEncontradaException(
                                "Producto no encontrado con ID: " + productoId));
                if (loteSalidaDAO.findById(conn, loteSalidaId).isEmpty()) {
                    throw new ValidacionException("El lote de salida especificado no existe");
                }
                producto.setIdLoteSalida(loteSalidaId);
                productoDAO.update(conn, producto);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (ValidacionException | EntidadNoEncontradaException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al asignar producto a lote", e);
        }
    }

    public void delete(Integer id) {
        try (Connection conn = dbConnection.getConnection()) {
            productoDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al eliminar producto", e);
        }
    }

    private void validate(Producto producto) {
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new ValidacionException("El nombre del producto es obligatorio");
        }
        if (producto.getNombre().length() > 150) {
            throw new ValidacionException("El nombre no puede exceder 150 caracteres");
        }
        if (producto.getCantidadProducida() == null || producto.getCantidadProducida() <= 0) {
            throw new ValidacionException("La cantidad producida debe ser mayor a 0");
        }
        if (producto.getFechaProduccion() == null) {
            throw new ValidacionException("La fecha de producción es obligatoria");
        }
        if (producto.getPrecioVentaUnitario() == null ||
            producto.getPrecioVentaUnitario().signum() < 0) {
            throw new ValidacionException("El precio de venta unitario debe ser >= 0");
        }
        if (producto.getIdProyecto() == null) {
            throw new ValidacionException("El proyecto es obligatorio");
        }
    }
}

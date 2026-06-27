package org.example.basedatosfinal.config;

import org.example.basedatosfinal.exception.DatabaseAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnection() {
        this.url = DatabaseConfig.getJdbcUrl();
        this.user = DatabaseConfig.getDbUser();
        this.password = DatabaseConfig.getDbPass();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseAccessException("Error al conectar a la base de datos: " + url, e);
        }
    }
}

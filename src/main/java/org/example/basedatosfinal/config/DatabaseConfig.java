package org.example.basedatosfinal.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.stream.Stream;

public class DatabaseConfig {

    private static final Properties props = new Properties();

    static {
        Path envPath = Paths.get(".env");
        if (Files.exists(envPath)) {
            try (Stream<String> lines = Files.lines(envPath)) {
                lines.filter(line -> line.contains("=") && !line.startsWith("#"))
                        .forEach(line -> {
                            int idx = line.indexOf("=");
                            String key = line.substring(0, idx).trim();
                            String value = line.substring(idx + 1).trim();
                            if (!value.isEmpty()) {
                                props.setProperty(key, value);
                            }
                        });
            } catch (IOException e) {
                System.err.println("No se pudo leer .env: " + e.getMessage());
            }
        } else {
            System.err.println("Archivo .env no encontrado en " + envPath.toAbsolutePath());
        }
    }

    private static String get(String key) {
        return props.getProperty(key, System.getenv(key));
    }

    public static String getDbHost() {
        return get("DB_HOST");
    }

    public static String getDbPort() {
        return get("DB_PORT");
    }

    public static String getDbName() {
        return get("DB_NAME");
    }

    public static String getDbUser() {
        return get("DB_USER");
    }

    public static String getDbPass() {
        return get("DB_PASS");
    }

    public static String getDbSchema() {
        return get("DB_SCHEMA");
    }

    public static String getJdbcUrl() {
        return "jdbc:postgresql://" + getDbHost() + ":" + getDbPort() + "/" + getDbName();
    }

    private DatabaseConfig() {}
}

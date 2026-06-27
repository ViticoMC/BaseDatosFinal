module org.example.basedatosfinal {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    opens org.example.basedatosfinal to javafx.fxml;
    opens org.example.basedatosfinal.model to javafx.base;

    exports org.example.basedatosfinal;
    exports org.example.basedatosfinal.config;
    exports org.example.basedatosfinal.model;
    exports org.example.basedatosfinal.dao;
    exports org.example.basedatosfinal.service;
    exports org.example.basedatosfinal.exception;
}

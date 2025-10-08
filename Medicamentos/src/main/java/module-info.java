module org.medicamentos {

    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base;
    requires javafx.graphics;
    requires javafx.web;
    requires javafx.media;
    requires javafx.swing;
    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    exports org.medicamentos;
    exports org.medicamentos.Controller;
    exports org.medicamentos.Model;
    exports org.medicamentos.Util;

    opens org.medicamentos to javafx.fxml;
    opens org.medicamentos.Controller to javafx.fxml;
    opens org.medicamentos.Model to javafx.fxml;
}
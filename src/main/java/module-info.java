module cl.sellocraft.sellocraft {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.sellocraft.sellocraft to javafx.fxml;
    opens cl.sellocraft.sellocraft.controller to javafx.fxml;

    exports cl.sellocraft.sellocraft;
    exports cl.sellocraft.sellocraft.controller;
    exports cl.sellocraft.sellocraft.model;
}
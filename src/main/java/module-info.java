module cl.duoc.socketcero {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.socketcero to javafx.fxml;
    exports cl.duoc.socketcero;
    opens cl.duoc.socketcero.controller to javafx.fxml;
    exports cl.duoc.socketcero.controller;
    opens cl.duoc.socketcero.model to javafx.base;
}
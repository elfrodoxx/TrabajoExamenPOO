module maquinaria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    exports cl.duoc.maquinaria to javafx.graphics;
    opens cl.duoc.maquinaria.controller to javafx.fxml;
}
module compiler {
    requires javafx.base;
    requires javafx.controls;
    requires javafx.web;
    requires javafx.graphics;
    requires javafx.fxml;
    requires lombok;
    requires automaton;
    opens org.compiler.gui to javafx.graphics ;
}
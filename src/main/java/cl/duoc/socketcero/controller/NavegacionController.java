package cl.duoc.socketcero.controller;

import cl.duoc.socketcero.model.Componente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.io.IOException;
import java.util.List;

public abstract class NavegacionController {

    @FXML
    protected void irAInicio(ActionEvent e) {
        navegar(e, "inicio-view.fxml");
    }

    @FXML
    protected void irAComponentes(ActionEvent e) {
        navegar(e, "componentes-view.fxml");
    }

    @FXML
    protected void irAProveedores(ActionEvent e) {
        navegar(e, "proveedores-view.fxml");
    }

    // Carga una pantalla (FXML) en la misma ventana y devuelve el loader,
    // para poder pedirle el controller de la pantalla nueva si hace falta.
    protected FXMLLoader cambiarPantalla(Node origen, String vista) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/socketcero/view/" + vista));
        origen.getScene().setRoot(loader.load());
        return loader;
    }

    protected void actualizarIndicadores(List<Componente> componentes, Label labelStock, Label labelValorTotal) {
        int stockTotal = 0;
        double valorTotal = 0;
        for (Componente componente : componentes) {
            stockTotal += componente.getStock();
            if (componente.getStock() > 0) {
                valorTotal += componente.calcularPrecioFinal(componente.getStock());
            }
        }
        labelStock.setText("Stock - " + stockTotal);
        labelValorTotal.setText(String.format("Valor Total - $%,.0f", valorTotal));
    }

    private void navegar(ActionEvent e, String vista) {
        try {
            cambiarPantalla((Node) e.getSource(), vista);
        } catch (IOException ex) {
            mostrarError("No se pudo abrir la pantalla: " + ex.getMessage());
        }
    }

    // Los formularios la sobrescriben para mostrar el error en su label
    protected void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).show();
    }

    protected void alerta(Alert.AlertType tipo, String mensaje) {
        Alert a = new Alert(tipo, mensaje);
        a.setHeaderText(null);
        a.show();
    }

    protected boolean confirmar(String mensaje) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmar eliminación");
        a.setHeaderText(null);
        a.showAndWait();
        return a.getResult() == ButtonType.YES;
    }
}

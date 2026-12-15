package cl.duoc.socketcero.controller;

import cl.duoc.socketcero.model.Componente;
import cl.duoc.socketcero.model.Proveedor;
import cl.duoc.socketcero.repository.ComponenteRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class ProveedorController extends NavegacionController {

    private final ComponenteRepository repo = new ComponenteRepository();
    private boolean modoEdicion = false;

    @FXML
    private Button buttonInicioProveedor;
    @FXML
    private Button buttonComponentesProveedor;
    @FXML
    private Button buttonProveedoresProveedor;
    @FXML
    private Label lblTituloFormulario;
    @FXML
    private TextField textFieldRutEmpresa;
    @FXML
    private TextField textFieldRazonSocial;
    @FXML
    private TextField textFieldTelefonoContacto;
    @FXML
    private Label buttonError;
    @FXML
    private Button buttonCancelarProveedor;
    @FXML
    private Button buttonRegistrarProveedor;
    @FXML
    private Label labelStockProveedor;
    @FXML
    private Label labelValorTotalProveedor;

    private Parent vistaComponente;
    private ComponenteController componenteController;

    @FXML
    public void initialize() {
        buttonError.setText("");
        labelStockProveedor.setText("Stock - 0");
        labelValorTotalProveedor.setText("Valor Total - $0");
    }

    @FXML
    private void guardarProveedor(ActionEvent event) {
        buttonError.setText("");

        try {
            String rut = textFieldRutEmpresa.getText().trim();
            String razonSocial = textFieldRazonSocial.getText().trim();
            String telefonoTexto = textFieldTelefonoContacto.getText().trim();
            /*
             * Se valida como texto antes de convertirlo: parsear directamente a int
             * acepta longitudes distintas y no permite distinguir una entrada
             * incompleta de un teléfono válido.
             */
            if (!telefonoTexto.matches("[0-9]{9}")) {
                throw new IllegalArgumentException("El teléfono debe ser un número de 9 dígitos.");
            }
            int telefono = Integer.parseInt(telefonoTexto);

            Proveedor proveedor = new Proveedor(rut, razonSocial, telefono);

            boolean ok = modoEdicion ? repo.modificarProveedor(proveedor) : repo.registrarProveedor(proveedor);
            if (ok) {
                if (!modoEdicion && componenteController != null) {
                    volverAlFormularioComponente(event, proveedor);
                } else {
                    irAProveedores(event);
                }
            } else {
                buttonError.setText("No se pudo guardar el proveedor.");
            }

        } catch (NumberFormatException e) {
            buttonError.setText("El teléfono debe ser un número de 9 dígitos.");
        } catch (IllegalArgumentException e) {
            buttonError.setText(e.getMessage());
        } catch (SQLException e) {
            buttonError.setText(e.getMessage());
        } catch (Exception e) {
            buttonError.setText("Error inesperado: " + e.getMessage());
        }
    }
    @FXML
    private void cancelar(ActionEvent event) {
        if (componenteController != null) {
            volverAlFormularioComponente(event, null);
        } else {
            irAProveedores(event);
        }
    }

    public void configurarRetornoComponente(Parent vistaComponente, ComponenteController componenteController) {
        // Estos datos solo se configuran al abrir el alta desde componentes; desde proveedores se mantiene la navegación normal.
        this.vistaComponente = vistaComponente;
        this.componenteController = componenteController;
    }

    private void volverAlFormularioComponente(ActionEvent event, Proveedor proveedor) {
        if (proveedor != null) {
            componenteController.seleccionarProveedor(proveedor);
        }
        ((Node) event.getSource()).getScene().setRoot(vistaComponente);
    }

    public void cargarParaEditar(Proveedor p) {
        modoEdicion = true;
        lblTituloFormulario.setText("Modificar proveedor");
        buttonRegistrarProveedor.setText("Guardar cambios");

        textFieldRutEmpresa.setText(p.getRut());
        textFieldRazonSocial.setText(p.getRazonSocial());
        textFieldTelefonoContacto.setText(String.valueOf(p.getTelefono()));
        textFieldRutEmpresa.setDisable(true);

        actualizarResumen(p.getRut());
    }

    private void actualizarResumen(String rut) {
        int stockTotal = 0;
        double valorTotal = 0;
        try {
            for (Componente c : repo.obtenerComponentes("todos")) {
                if (c.getProveedor().getRut().equals(rut)) {
                    stockTotal += c.getStock();
                    if (c.getStock() > 0) {
                        valorTotal += c.calcularPrecioFinal(c.getStock());
                    }
                }
            }
        } catch (Exception e) {
            buttonError.setText("No se pudo calcular el stock: " + e.getMessage());
        }
        labelStockProveedor.setText("Stock - " + stockTotal);
        labelValorTotalProveedor.setText(String.format("Valor Total - $%,.0f", valorTotal));
    }

    @Override
    protected void mostrarError(String mensaje) {
        buttonError.setText(mensaje);
    }
}
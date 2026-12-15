package cl.duoc.socketcero.controller;

import cl.duoc.socketcero.model.*;
import cl.duoc.socketcero.repository.ComponenteRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class ComponenteController extends NavegacionController {

    private final ComponenteRepository repo = new ComponenteRepository();

    @FXML
    private ComboBox<String> comboBoxTipo;
    @FXML
    private TextField textFieldCodigo;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private TextField textFieldMarca;
    @FXML
    private TextField textFieldPrecioBase;
    @FXML
    private TextField textFieldStock;
    @FXML
    private DatePicker datePickerFechaLanzamiento;
    @FXML
    private ComboBox<String> comboBoxEstado;
    @FXML
    private ComboBox<Proveedor> comboBoxProveedor;
    @FXML
    private Pane paneProcesador;
    @FXML
    private TextField textFieldFrecuencia;
    @FXML
    private TextField textFieldCantidadNucleo;
    @FXML
    private TextField textFieldSocketCpu;

    @FXML
    private Pane panePlacaMadre;
    @FXML
    private TextField textFieldSocketPlaca;
    @FXML
    private ComboBox<String> comboBoxTipoMemoriaPlacaMadre;
    @FXML
    private ComboBox<String> comboBoxTamanioPlacaMadre;
    @FXML
    private Pane paneTarjetaGrafica;
    @FXML
    private TextField textFieldVram;
    @FXML
    private TextField textfieldConsumo;
    @FXML
    private ComboBox<String> comboBoxInterfaz;

    @FXML
    private Pane paneMemoriaRam;
    @FXML
    private TextField textFieldCapacidadRam;
    @FXML
    private TextField textFieldVelocidadRam;
    @FXML
    private ComboBox<String> comboBoxTipoMemoriaRam;
    @FXML
    private Label lblErrorComponente;
    @FXML
    private Label labelStockComponente;
    @FXML
    private Label labelValorTotalComponente;
    @FXML
    private Label lblTituloFormulario;
    @FXML
    private Button buttonRegistrar;

    private boolean modoEdicion = false;

    @FXML
    public void initialize() {
        comboBoxTipo.getItems().addAll("Procesador", "Placa Madre", "Tarjeta Gráfica", "Memoria RAM");
        comboBoxEstado.getItems().addAll("INGRESADO", "REVISION", "DISPONIBLE", "VENDIDO");
        comboBoxEstado.setValue("INGRESADO");
        /*
         * La regla del modelo exige registrar en el primer estado. Se bloquea
         * el selector en altas y se habilita solo al cargar un elemento existente
         * para modificarlo.
         */
        comboBoxEstado.setDisable(true);
        comboBoxTipoMemoriaPlacaMadre.getItems().addAll("DDR1", "DDR2", "DDR3", "DDR4", "DDR5");
        comboBoxTamanioPlacaMadre.getItems().addAll("ATX", "MICRO-ATX", "MINI-ITX", "E-ATX");
        comboBoxInterfaz.getItems().addAll("PCIe 3.0 x16", "PCIe 4.0 x16", "PCIe 5.0 x16");
        comboBoxTipoMemoriaRam.getItems().addAll("DDR1", "DDR2", "DDR3", "DDR4", "DDR5");

        comboBoxProveedor.setConverter(new StringConverter<Proveedor>() {
            @Override
            public String toString(Proveedor p) {
                return p == null ? "" : p.getRazonSocial() + " (" + p.getRut() + ")";
            }
            @Override
            public Proveedor fromString(String s) { return null; }
        });

        ocultarTodosLosPaneles();
        lblErrorComponente.setText("");

        try {
            comboBoxProveedor.getItems().addAll(repo.obtenerProveedores());
        } catch (SQLException e) {
            lblErrorComponente.setText(e.getMessage());
        }

        textFieldPrecioBase.textProperty().addListener((obs, viejo, nuevo) -> actualizarResumen());
        textFieldStock.textProperty().addListener((obs, viejo, nuevo) -> actualizarResumen());
    }

    public void cargarParaEditar(Componente c) {
        modoEdicion = true;
        lblTituloFormulario.setText("Modifica componente");
        buttonRegistrar.setText("Guardar cambio");

        textFieldCodigo.setText(c.getCodigo());
        textFieldNombre.setText(c.getNombre());
        textFieldMarca.setText(c.getMarca());
        textFieldPrecioBase.setText(String.valueOf(c.getPrecio()));
        textFieldStock.setText(String.valueOf(c.getStock()));
        datePickerFechaLanzamiento.setValue(c.getFechaLanzamiento());
        comboBoxEstado.setValue(c.getEstado());

        for (Proveedor p : comboBoxProveedor.getItems()) {
            if (p.getRut().equals(c.getProveedor().getRut())) {
                comboBoxProveedor.setValue(p);
                break;
            }
        }

        if (c instanceof Procesador p) {
            comboBoxTipo.setValue("Procesador");
            textFieldFrecuencia.setText(String.valueOf(p.getFrecuencia()));
            textFieldCantidadNucleo.setText(String.valueOf(p.getCantidadNucleos()));
            textFieldSocketCpu.setText(p.getSocket());
        } else if (c instanceof PlacaMadre p) {
            comboBoxTipo.setValue("Placa Madre");
            textFieldSocketPlaca.setText(p.getSocket());
            comboBoxTipoMemoriaPlacaMadre.setValue(p.getTipoMemoria());
            comboBoxTamanioPlacaMadre.setValue(p.getTamanio());
        } else if (c instanceof TarjetaGrafica t) {
            comboBoxTipo.setValue("Tarjeta Gráfica");
            textFieldVram.setText(String.valueOf(t.getVram()));
            textfieldConsumo.setText(String.valueOf(t.getConsumo()));
            comboBoxInterfaz.setValue(t.getInterfaz());
        } else if (c instanceof MemoriaRam r) {
            comboBoxTipo.setValue("Memoria RAM");
            textFieldCapacidadRam.setText(String.valueOf(r.getCapacidad()));
            textFieldVelocidadRam.setText(String.valueOf(r.getVelocidadMhz()));
            comboBoxTipoMemoriaRam.setValue(r.getTipoMemoriaRam());
        }

        onTipoSeleccionado(null);

        textFieldCodigo.setDisable(true);
        comboBoxTipo.setDisable(true);
        comboBoxEstado.setDisable(false);
    }

    public void seleccionarProveedor(Proveedor proveedor) {
        /*
         * La vista de componente se conserva como raíz anterior de la escena.
         * Al volver se añade el proveedor recién guardado y se selecciona aquí,
         * sin reconstruir el formulario ni perder los datos que ya se ingresaron.
         */
        comboBoxProveedor.getItems().add(proveedor);
        comboBoxProveedor.setValue(proveedor);
    }

    @Override
    protected void mostrarError(String mensaje) {
        lblErrorComponente.setText(mensaje);
    }

    @FXML
    private void onTipoSeleccionado(ActionEvent event) {
        ocultarTodosLosPaneles();
        String tipo = comboBoxTipo.getValue();
        if (tipo == null)
            return;

        if (tipo.equals("Procesador")) {
            mostrarPane(paneProcesador, true);
        } else if (tipo.equals("Placa Madre")) {
            mostrarPane(panePlacaMadre, true);
        } else if (tipo.equals("Tarjeta Gráfica")) {
            mostrarPane(paneTarjetaGrafica, true);
        } else if (tipo.equals("Memoria RAM")) {
            mostrarPane(paneMemoriaRam, true);
        }
    }

    private void ocultarTodosLosPaneles() {
        mostrarPane(paneProcesador, false);
        mostrarPane(panePlacaMadre, false);
        mostrarPane(paneTarjetaGrafica, false);
        mostrarPane(paneMemoriaRam, false);
    }

    private void mostrarPane(Pane pane, boolean activo) {
        pane.setDisable(!activo);
    }

    @FXML
    private void abrirFormularioProveedor(ActionEvent event) {
        try {
            Node origen = (Node) event.getSource();
            // Se guarda la raíz actual antes de navegar; el formulario proveedor la devolverá al terminar o cancelar.
            Parent vistaComponente = origen.getScene().getRoot();
            FXMLLoader loader = cambiarPantalla(origen, "proveedor-formView.fxml");
            ProveedorController formulario = loader.getController();
            formulario.configurarRetornoComponente(vistaComponente, this);
        } catch (IOException e) {
            lblErrorComponente.setText("No se pudo abrir el formulario " + e.getMessage());
        }
    }

    @FXML
    private void guardarComponente(ActionEvent event) {
        lblErrorComponente.setText("");

        String tipo = comboBoxTipo.getValue();
        if (tipo == null) {
            lblErrorComponente.setText("Selecciona el tipo de componente.");
            return;
        }

        try {
            String codigo = textFieldCodigo.getText().trim().toUpperCase();
            String nombre = textFieldNombre.getText().trim();
            String marca = textFieldMarca.getText().trim();
            double precio = Double.parseDouble(textFieldPrecioBase.getText().trim());
            int stock = Integer.parseInt(textFieldStock.getText().trim());
            LocalDate fecha = datePickerFechaLanzamiento.getValue();
            String estado = modoEdicion ? comboBoxEstado.getValue() : "INGRESADO";
            Proveedor proveedor = comboBoxProveedor.getValue();

            Componente nuevo;
            if (tipo.equals("Procesador")) {
                nuevo = new Procesador(codigo, nombre, marca, precio, stock, fecha, estado, proveedor,
                        Double.parseDouble(textFieldFrecuencia.getText().trim()),
                        Integer.parseInt(textFieldCantidadNucleo.getText().trim()),
                        textFieldSocketCpu.getText().trim().toUpperCase());
            } else if (tipo.equals("Placa Madre")) {
                nuevo = new PlacaMadre(codigo, nombre, marca, precio, stock, fecha, estado, proveedor,
                        textFieldSocketPlaca.getText().trim().toUpperCase(),
                        comboBoxTipoMemoriaPlacaMadre.getValue(),
                        comboBoxTamanioPlacaMadre.getValue());
            } else if (tipo.equals("Tarjeta Gráfica")) {
                nuevo = new TarjetaGrafica(codigo, nombre, marca, precio, stock, fecha, estado, proveedor,
                        Double.parseDouble(textFieldVram.getText().trim()),
                        Double.parseDouble(textfieldConsumo.getText().trim()),
                        comboBoxInterfaz.getValue());
            } else if (tipo.equals("Memoria RAM")) {
                nuevo = new MemoriaRam(codigo, nombre, marca, precio, stock, fecha, estado, proveedor,
                        Double.parseDouble(textFieldCapacidadRam.getText().trim()),
                        Double.parseDouble(textFieldVelocidadRam.getText().trim()),
                        comboBoxTipoMemoriaRam.getValue());
            } else {
                return;
            }

            boolean ok = modoEdicion ? repo.modificarComponente(nuevo) : repo.agregarComponente(nuevo);
            if (ok) {
                irAComponentes(event);
            } else {
                lblErrorComponente.setText("No se pudo guardar el componente.");
            }

        } catch (NumberFormatException e) {
            lblErrorComponente.setText("Precio, stock y los datos técnicos deben ser números válidos.");
        } catch (IllegalArgumentException e) {
            lblErrorComponente.setText(e.getMessage());
        } catch (SQLException e) {
            lblErrorComponente.setText(e.getMessage());
        } catch (Exception e) {
        lblErrorComponente.setText("Error inesperado: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar(ActionEvent event) {
        irAComponentes(event);
    }

    private void actualizarResumen() {
        int stock = 0;
        double precio = 0;
        try { stock = Integer.parseInt(textFieldStock.getText().trim()); } catch (NumberFormatException e) { }
        try { precio = Double.parseDouble(textFieldPrecioBase.getText().trim()); } catch (NumberFormatException e) { }
        labelStockComponente.setText("Stock - " + stock);
        labelValorTotalComponente.setText(String.format("Valor Total - $%,.0f", precio * stock));
    }
}
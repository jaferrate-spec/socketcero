package cl.duoc.socketcero.controller;

import cl.duoc.socketcero.model.*;
import cl.duoc.socketcero.repository.ComponenteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ComponentesController extends NavegacionController {

    private final ComponenteRepository repo = new ComponenteRepository();

    private static final String[] ETIQUETAS = {"Todos", "Procesador", "Placa Madre", "Tarjeta Gráfica", "Memoria RAM"};

    @FXML
    private ComboBox<String> comboBoxTipos;
    @FXML
    private TextField textFieldBusqueda;
    @FXML
    private TableView<Componente> tableViewComponentes;
    @FXML
    private TableColumn<Componente, String> tableColumnCodigo;
    @FXML
    private TableColumn<Componente, String> tableColumnTipo;
    @FXML
    private TableColumn<Componente, String> tableColumNombre;
    @FXML
    private TableColumn<Componente, String> tableColumMarca;
    @FXML
    private TableColumn<Componente, String> tableColumnProveedor;
    @FXML
    private TableColumn<Componente, String> tableColumStock;
    @FXML
    private TableColumn<Componente, String> tableColumnEstado;
    @FXML
    private TableColumn<Componente, String> tableColumnPrecioCalculado;
    @FXML
    private TableColumn<Componente, String> tableColumnFrecuencia;
    @FXML
    private TableColumn<Componente, String> tableColumnCantidadNucleos;
    @FXML
    private TableColumn<Componente, String> tableColumnSocketCpu;
    @FXML
    private TableColumn<Componente, String> tableColumnSocketPlacaMadre;
    @FXML
    private TableColumn<Componente, String> tableColumnPlacaMadre;
    @FXML
    private TableColumn<Componente, String> tablecolumnTamanio;
    @FXML
    private TableColumn<Componente, String> tableColumnVram;
    @FXML
    private TableColumn<Componente, String> tableColumnConsumo;
    @FXML
    private TableColumn<Componente, String> tableConlumnInterfaz;
    @FXML
    private TableColumn<Componente, String> tableColumnCapacidad;
    @FXML
    private TableColumn<Componente, String> tableColumnVelocidadMhz;
    @FXML
    private TableColumn<Componente, String> tableColumnTipoMemoriaRam;
    @FXML
    private Button buttonRegistrarNuevo;
    @FXML
    private Button buttonModificar;
    @FXML
    private Label labelNumeroComponentes;
    @FXML
    private Label labelValorTotal;

    private List<List<TableColumn<Componente, String>>> columnasPorTipo;
    private List<Componente> componentes = new ArrayList<>();

    @FXML
    public void initialize() {
        configurarColumnas();

        columnasPorTipo = List.of(
                List.of(),
                List.of(tableColumnFrecuencia, tableColumnCantidadNucleos, tableColumnSocketCpu),
                List.of(tableColumnSocketPlacaMadre, tableColumnPlacaMadre, tablecolumnTamanio),
                List.of(tableColumnVram, tableColumnConsumo, tableConlumnInterfaz),
                List.of(tableColumnCapacidad, tableColumnVelocidadMhz, tableColumnTipoMemoriaRam)
        );
        comboBoxTipos.getItems().addAll(ETIQUETAS);
        comboBoxTipos.setValue("Todos");
        comboBoxTipos.setOnAction(e -> aplicarFiltro());
        textFieldBusqueda.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        cargarComponentes();
        aplicarFiltro();
    }

    private SimpleStringProperty texto(Object valor) {
        return new SimpleStringProperty(String.valueOf(valor));
    }

    private void configurarColumnas() {
        tableColumnCodigo.setCellValueFactory(fila -> texto(fila.getValue().getCodigo()));
        tableColumnTipo.setCellValueFactory(fila -> texto(nombreDelTipo(fila.getValue())));
        tableColumNombre.setCellValueFactory(fila -> texto(fila.getValue().getNombre()));
        tableColumMarca.setCellValueFactory(fila -> texto(fila.getValue().getMarca()));

        tableColumnProveedor.setCellValueFactory(fila -> texto(fila.getValue().getProveedor().getRut()));
        tableColumStock.setCellValueFactory(fila -> texto(fila.getValue().getStock()));
        tableColumnEstado.setCellValueFactory(fila -> texto(fila.getValue().getEstado()));
        tableColumnPrecioCalculado.setCellValueFactory(fila ->
                texto(String.format("$%,.0f", fila.getValue().calcularPrecioFinal())));

        tableColumnFrecuencia.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof Procesador) {
                Procesador p = (Procesador) fila.getValue();
                return texto(p.getFrecuencia());
            }
            return texto("");
        });
        tableColumnCantidadNucleos.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof Procesador) {
                Procesador p = (Procesador) fila.getValue();
                return texto(p.getCantidadNucleos());
            }
            return texto("");
        });
        tableColumnSocketCpu.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof Procesador) {
                Procesador p = (Procesador) fila.getValue();
                return texto(p.getSocket());
            }
            return texto("");
        });

        tableColumnSocketPlacaMadre.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof PlacaMadre) {
                PlacaMadre p = (PlacaMadre) fila.getValue();
                return texto(p.getSocket());
            }
            return texto("");
        });
        tableColumnPlacaMadre.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof PlacaMadre) {
                PlacaMadre p = (PlacaMadre) fila.getValue();
                return texto(p.getTipoMemoria());
            }
            return texto("");
        });
        tablecolumnTamanio.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof PlacaMadre) {
                PlacaMadre p = (PlacaMadre) fila.getValue();
                return texto(p.getTamanio());
            }
            return texto("");
        });

        tableColumnVram.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof TarjetaGrafica) {
                TarjetaGrafica t = (TarjetaGrafica) fila.getValue();
                return texto(t.getVram());
            }
            return texto("");
        });
        tableColumnConsumo.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof TarjetaGrafica) {
                TarjetaGrafica t = (TarjetaGrafica) fila.getValue();
                return texto(t.getConsumo());
            }
            return texto("");
        });
        tableConlumnInterfaz.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof TarjetaGrafica) {
                TarjetaGrafica t = (TarjetaGrafica) fila.getValue();
                return texto(t.getInterfaz());
            }
            return texto("");
        });
        tableColumnCapacidad.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof MemoriaRam) {
                MemoriaRam r = (MemoriaRam) fila.getValue();
                return texto(r.getCapacidad());
            }
            return texto("");
        });
        tableColumnVelocidadMhz.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof MemoriaRam) {
                MemoriaRam r = (MemoriaRam) fila.getValue();
                return texto(r.getVelocidadMhz());
            }
            return texto("");
        });
        tableColumnTipoMemoriaRam.setCellValueFactory(fila -> {
            if (fila.getValue() instanceof MemoriaRam) {
                MemoriaRam r = (MemoriaRam) fila.getValue();
                return texto(r.getTipoMemoriaRam());
            }
            return texto("");
        });
    }

    private String nombreDelTipo(Componente c) {
        if (c instanceof Procesador)
            return "Procesador";
        if (c instanceof PlacaMadre)
            return "Placa Madre";
        if (c instanceof TarjetaGrafica)
            return "Tarjeta Gráfica";
        if (c instanceof MemoriaRam)
            return "Memoria RAM";
        return "Desconocido.";
    }

    private void aplicarFiltro() {
        int i = comboBoxTipos.getSelectionModel().getSelectedIndex();
        if (i < 0) i = 0;
        String busqueda = textFieldBusqueda.getText().trim().toLowerCase(Locale.ROOT);

        for (List<TableColumn<Componente, String>> grupo : columnasPorTipo) {
            for (TableColumn<Componente, String> col : grupo) col.setVisible(false);
        }
        for (TableColumn<Componente, String> col : columnasPorTipo.get(i)) col.setVisible(true);

        List<Componente> componentesFiltrados = new ArrayList<>();
        for (Componente componente : componentes) {
            boolean coincideTipo = i == 0 || nombreDelTipo(componente).equals(ETIQUETAS[i]);
            boolean coincideBusqueda = componente.getCodigo().toLowerCase(Locale.ROOT).contains(busqueda) || componente.getProveedor().getRut().toLowerCase(Locale.ROOT).contains(busqueda) || componente.getProveedor().getRazonSocial().toLowerCase(Locale.ROOT).contains(busqueda);
            if (coincideTipo && coincideBusqueda) {
                componentesFiltrados.add(componente);
            }
        }
        tableViewComponentes.setItems(FXCollections.observableArrayList(componentesFiltrados));
        actualizarResumen(componentes);
    }

    private void cargarComponentes() {
        try {
            componentes = repo.obtenerComponentes("todos");
        } catch (Exception e) {
            componentes.clear();
            alerta(Alert.AlertType.ERROR, "No se pudo cargar los componentes " + e.getMessage());
        }
    }

    private void actualizarResumen(List<Componente> componentes) {
        double valorTotal = 0;
        for (Componente componente : componentes) {
            if (componente.getStock() > 0) {
                valorTotal += componente.calcularPrecioFinal(componente.getStock());
            }
        }
        labelNumeroComponentes.setText("Componentes - " + componentes.size());
        labelValorTotal.setText(String.format("Valor Total - $%,.0f", valorTotal));
    }

    @FXML
    private void registrarNuevo() {
        try {
            cambiarPantalla(buttonRegistrarNuevo, "componente-formView.fxml");
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void modificar() {
        Componente c = tableViewComponentes.getSelectionModel().getSelectedItem();
        if (c == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione un componente de la tabla.");
            return;
        }
        try {
            FXMLLoader loader = cambiarPantalla(buttonModificar, "componente-formView.fxml");
            ComponenteController form = loader.getController();
            form.cargarParaEditar(c);
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Componente c = tableViewComponentes.getSelectionModel().getSelectedItem();
        if (c == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione un componente de la tabla.");
            return;
        }

        if (confirmar("¿Eliminar el componente " + c.getCodigo() + " - " + c.getNombre() + "?")) {
            try {
                if (repo.eliminarComponente(c.getCodigo())) {
                    cargarComponentes();
                    aplicarFiltro();
                } else {
                    alerta(Alert.AlertType.WARNING, "No se pudo eliminar el componente");
                }
            } catch (Exception e) {
                alerta(Alert.AlertType.ERROR, e.getMessage());
            }
        }
    }
}

package cl.duoc.socketcero.controller;

import cl.duoc.socketcero.model.*;
import cl.duoc.socketcero.repository.ComponenteRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class InicioController extends navegacionController {

    private final ComponenteRepository repo = new ComponenteRepository();

    private static final int LIMITE_PROCESADORES = 10;
    private static final int LIMITE_PLACAS_MADRE = 10;
    private static final int LIMITE_TARJETAS_GRAFICAS = 10;
    private static final int LIMITE_MEMORIAS_RAM = 15;

    @FXML
    private Button buttonInicio;
    @FXML
    private Button buttonComponentes;
    @FXML
    private Button buttonProveedores;
    @FXML
    private Label labelNumeroProveedores;
    @FXML
    private Label labelNumeroComponentes;
    @FXML
    private Label labelNumeroValorTotal;
    @FXML
    private ProgressBar progressBarProcesadores;
    @FXML
    private ProgressBar progressBarPlacaMadre;
    @FXML
    private ProgressBar progressBarTarjetaGrafica;
    @FXML
    private ProgressBar progressBarMemoriaRam;
    @FXML
    private Label labelStock;
    @FXML
    private Label labelValorTotal;

    @FXML
    public void initialize() {
        try {
            List<Proveedor> proveedores = repo.obtenerProveedores();
            List<Componente> componentes = repo.obtenerComponentes("todos");

            int stockTotal = 0;
            double valorTotal = 0;
            int procesadores = 0, placas = 0, tarjetas = 0, memorias = 0;

            for (Componente c : componentes) {
                stockTotal += c.getStock();
                if (c.getStock() > 0) {
                    valorTotal += c.calcularPrecioFinal(c.getStock());
                }

                // para las barras solo cuentan los componentes activos (no vendidos)
                if (!"VENDIDO".equalsIgnoreCase(c.getEstado())) {
                    if (c instanceof Procesador) procesadores++;
                    else if (c instanceof PlacaMadre) placas++;
                    else if (c instanceof TarjetaGrafica) tarjetas++;
                    else if (c instanceof MemoriaRam) memorias++;
                }
            }

            String valor = String.format("$%,.0f", valorTotal);

            labelNumeroProveedores.setText(String.valueOf(proveedores.size()));
            labelNumeroComponentes.setText(String.valueOf(componentes.size()));
            labelNumeroValorTotal.setText(valor);
            labelStock.setText("Stock - " + stockTotal);
            labelValorTotal.setText("Valor Total - " + valor);

            llenarBarra(progressBarProcesadores, procesadores, LIMITE_PROCESADORES);
            llenarBarra(progressBarPlacaMadre, placas, LIMITE_PLACAS_MADRE);
            llenarBarra(progressBarTarjetaGrafica, tarjetas, LIMITE_TARJETAS_GRAFICAS);
            llenarBarra(progressBarMemoriaRam, memorias, LIMITE_MEMORIAS_RAM);

        } catch (Exception e) {
            mostrarError("No se pudieron cargar los datos del inventario: " + e.getMessage());
        }
    }

    private void llenarBarra(ProgressBar barra, int activos, int limite) {
        barra.setProgress(Math.min(1.0, (double) activos / limite));
        barra.setTooltip(new Tooltip(activos + " de " + limite));
    }
}
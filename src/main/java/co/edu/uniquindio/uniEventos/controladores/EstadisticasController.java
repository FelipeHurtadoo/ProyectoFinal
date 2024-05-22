package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.Compra;
import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class EstadisticasController {

    private final UniEventos uniEventos = UniEventos.getInstance();
    private ArrayList<Compra> compras = uniEventos.enviarCompras();

    @FXML
    private StackedBarChart<String, Number> tablaTotal;

    @FXML
    private StackedBarChart<String, Number> tablaVentas;

    @FXML
    void initialize() {
        calcularEstadisticas();
    }

    @FXML
    void volver(ActionEvent event) {
        uniEventos.loadStage("/ventanas/admin.fxml", event);
    }

    private void calcularEstadisticas() {
        Map<String, Map<String, Integer>> ventasPorLocalidad = new HashMap<>();
        Map<String, Double> totalVentasPorEvento = new HashMap<>();

        for (Compra compra : compras) {
            String eventoNombre = compra.getEvento().getNombre();
            String localidadNombre = compra.getLocalidad().getNombre();
            int cantidad = compra.getCantidad();
            double precio = compra.getLocalidad().getPrecio() * cantidad;

            ventasPorLocalidad.putIfAbsent(eventoNombre, new HashMap<>());
            ventasPorLocalidad.get(eventoNombre).merge(localidadNombre, cantidad, Integer::sum);

            totalVentasPorEvento.merge(eventoNombre, precio, Double::sum);
        }

        llenarTablaTotal(ventasPorLocalidad);
        llenarTablaVentas(totalVentasPorEvento);
    }

    private void llenarTablaTotal(Map<String, Map<String, Integer>> ventasPorLocalidad) {
        tablaTotal.getData().clear();

        for (String evento : ventasPorLocalidad.keySet()) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(evento);

            Map<String, Integer> localidades = ventasPorLocalidad.get(evento);
            int totalVendido = localidades.values().stream().mapToInt(Integer::intValue).sum();

            for (String localidad : localidades.keySet()) {
                int cantidadVendida = localidades.get(localidad);
                double porcentaje = (double) cantidadVendida / totalVendido * 100;
                series.getData().add(new XYChart.Data<>(localidad, porcentaje));
            }

            tablaTotal.getData().add(series);
        }
    }

    private void llenarTablaVentas(Map<String, Double> totalVentasPorEvento) {
        tablaVentas.getData().clear();

        for (String evento : totalVentasPorEvento.keySet()) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(evento);

            double totalVentas = totalVentasPorEvento.get(evento);
            series.getData().add(new XYChart.Data<>(evento, totalVentas));

            tablaVentas.getData().add(series);
        }
    }
}

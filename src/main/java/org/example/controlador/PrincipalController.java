
package org.example.controlador;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableCell;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.Modality;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import org.example.modelo.Envio;
import org.example.repository.EnvioRepository;
import org.example.repository.RemitenteRepository;

import java.sql.SQLException;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class PrincipalController {

    @FXML
    private Label lblCantidad;

    @FXML
    private Label lblCostoTotal;

    @FXML
    private Label lblPesoTotal;

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TableView<Envio> tblEnvios;

    @FXML
    private TableColumn<Envio, String> colCodigo;

    @FXML
    private TableColumn<Envio, String> colTipo;

    @FXML
    private TableColumn<Envio, String> colRemitente;

    @FXML
    private TableColumn<Envio, String> colZona;

    @FXML
    private TableColumn<Envio, String> colEstado;

    @FXML
    private TableColumn<Envio, Integer> colCosto;

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    private EnvioRepository repository;

    private RemitenteRepository remitenteRepository;

    private ObservableList<Envio> envios =
            FXCollections.observableArrayList();

    private FilteredList<Envio> enviosFiltrados;

    @FXML
    public void initialize() {

        cmbTipo.getItems().addAll(
                "Todos", "Sobre", "Paquete", "Carga");

        cmbTipo.setValue("Todos");

        configurarColumnas();

        configurarFiltros();

        configurarColoresFilas();
    }

    private void configurarColumnas() {

        colCodigo.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getCodigo()));

        colTipo.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getClass().getSimpleName()));

        colRemitente.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getRemitente().getNombre()));

        colZona.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getZona()));

        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getEstado()));

        colCosto.setCellValueFactory(dato -> {

            Envio envio = dato.getValue();

            int cantidad = 0;

            for (Envio e : envios) {

                if (e.getRemitente().getRut().equals(
                        envio.getRemitente().getRut())) {

                    cantidad++;
                }
            }

            int costo = repository.calcularCosto(
                    envio, cantidad);

            return new SimpleIntegerProperty(costo).asObject();
        });

        colCosto.setCellFactory(columna ->
                new TableCell<Envio, Integer>() {

                    @Override
                    protected void updateItem(
                            Integer costo, boolean empty) {

                        super.updateItem(costo, empty);

                        if (empty || costo == null) {

                            setText(null);

                        } else {

                            setText(formatearMoneda(costo));
                        }
                    }
                });
    }

    private void configurarFiltros() {

        enviosFiltrados = new FilteredList<>(
                envios, envio -> true);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) ->
                        aplicarFiltros());

        cmbTipo.valueProperty().addListener(
                (observable, anterior, nuevo) ->
                        aplicarFiltros());

        SortedList<Envio> enviosOrdenados =
                new SortedList<>(enviosFiltrados);

        enviosOrdenados.comparatorProperty().bind(
                tblEnvios.comparatorProperty());

        tblEnvios.setItems(enviosOrdenados);
    }

    private void aplicarFiltros() {

        String busqueda =
                txtBuscar.getText().trim().toLowerCase();

        String tipo = cmbTipo.getValue();

        enviosFiltrados.setPredicate(envio -> {

            boolean coincideBusqueda =
                    envio.getCodigo().toLowerCase()
                            .contains(busqueda)

                            || envio.getRemitente().getRut().toLowerCase()
                            .contains(busqueda)

                            || envio.getRemitente().getNombre().toLowerCase()
                            .contains(busqueda);

            boolean coincideTipo =
                    tipo == null
                            || "Todos".equals(tipo)
                            || envio.getClass().getSimpleName().equals(tipo);

            return coincideBusqueda && coincideTipo;
        });
    }

    public void setRepository(EnvioRepository repository) {

        this.repository = repository;

        cargarDatos();
    }

    public void setRemitenteRepository(
            RemitenteRepository remitenteRepository) {

        this.remitenteRepository = remitenteRepository;
    }

    private void cargarDatos() {

        try {

            envios.setAll(repository.listar());

            lblCantidad.setText(
                    String.valueOf(
                            repository.calcularCantidadTotal()));

            lblCostoTotal.setText(
                    formatearMoneda(
                            repository.calcularCostoTotal()));

            lblPesoTotal.setText(
                    repository.calcularPesoTotal() + " kg");

            tblEnvios.refresh();

        } catch (SQLException | IllegalArgumentException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Error");

            alerta.setHeaderText(
                    "No se pudieron cargar los datos");

            alerta.setContentText(e.getMessage());

            alerta.showAndWait();
        }
    }

    @FXML
    private void registrarEnvio() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/vistas/formulario.fxml"));

            Scene escena = new Scene(loader.load());

            escena.getStylesheets().add(
                    getClass().getResource(
                                    "/estilos/formulario.css")
                            .toExternalForm());

            FormularioController controlador =
                    loader.getController();

            controlador.setRepositories(
                    repository, remitenteRepository);

            Stage ventana = new Stage();

            ventana.setTitle("Registrar envío");

            ventana.initModality(Modality.WINDOW_MODAL);

            ventana.initOwner(
                    tblEnvios.getScene().getWindow());

            ventana.setScene(escena);

            ventana.showAndWait();

            cargarDatos();

        } catch (IOException e) {

            mostrarAlerta(Alert.AlertType.ERROR,
                    "No se pudo abrir el formulario: "
                            + e.getMessage());
        }
    }

    @FXML
    private void editarEnvio() {

        Envio seleccionado =
                tblEnvios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {

            mostrarAlerta(Alert.AlertType.WARNING,
                    "Debe seleccionar un envío para editar");

            return;
        }

        if ("Entregado".equals(seleccionado.getEstado())) {

            mostrarAlerta(Alert.AlertType.WARNING,
                    "Un envío entregado no puede editarse");

            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/vistas/formulario.fxml"));

            Scene escena = new Scene(loader.load());

            escena.getStylesheets().add(
                    getClass().getResource(
                                    "/estilos/formulario.css")
                            .toExternalForm());

            FormularioController controlador =
                    loader.getController();

            controlador.setRepositories(
                    repository, remitenteRepository);

            controlador.prepararEdicion(seleccionado);

            Stage ventana = new Stage();

            ventana.setTitle("Editar envío");

            ventana.initModality(Modality.WINDOW_MODAL);

            ventana.initOwner(
                    tblEnvios.getScene().getWindow());

            ventana.setScene(escena);

            ventana.showAndWait();

            cargarDatos();

        } catch (IOException e) {

            mostrarAlerta(Alert.AlertType.ERROR,
                    "No se pudo abrir el formulario: "
                            + e.getMessage());
        }
    }

    @FXML
    private void eliminarEnvio() {

        Envio seleccionado =
                tblEnvios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {

            mostrarAlerta(Alert.AlertType.WARNING,
                    "Debe seleccionar un envío");

            return;
        }

        if ("Entregado".equals(seleccionado.getEstado())) {

            mostrarAlerta(Alert.AlertType.WARNING,
                    "Un envío entregado no puede eliminarse");

            return;
        }

        Alert confirmacion =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");

        confirmacion.setHeaderText("Eliminar envío");

        confirmacion.setContentText(
                "¿Está seguro de eliminar el envío "
                        + seleccionado.getCodigo() + "?");

        if (confirmacion.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK) {

            try {

                if (repository.eliminar(
                        seleccionado.getCodigo())) {

                    cargarDatos();

                    mostrarAlerta(
                            Alert.AlertType.INFORMATION,
                            "Envío eliminado correctamente");

                } else {

                    mostrarAlerta(
                            Alert.AlertType.ERROR,
                            "No se pudo eliminar el envío");
                }

            } catch (SQLException | IllegalArgumentException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        e.getMessage());
            }
        }
    }

    private void configurarColoresFilas() {

        tblEnvios.setRowFactory(tabla -> new TableRow<Envio>() {

            @Override
            protected void updateItem(
                    Envio envio, boolean empty) {

                super.updateItem(envio, empty);

                getStyleClass().removeAll(
                        "estado-admitido",
                        "estado-bodega",
                        "estado-ruta",
                        "estado-entregado");

                if (!empty && envio != null) {

                    switch (envio.getEstado()) {

                        case "Admitido":

                            getStyleClass().add(
                                    "estado-admitido");

                            break;

                        case "En bodega":

                            getStyleClass().add(
                                    "estado-bodega");

                            break;

                        case "En ruta":

                            getStyleClass().add(
                                    "estado-ruta");

                            break;

                        case "Entregado":

                            getStyleClass().add(
                                    "estado-entregado");

                            break;
                    }
                }
            }
        });
    }

    private String formatearMoneda(int monto) {

        NumberFormat formato =
                NumberFormat.getIntegerInstance(
                        Locale.forLanguageTag("es-CL"));

        formato.setGroupingUsed(true);

        return "$" + formato.format(monto);
    }

    private void mostrarAlerta(
            Alert.AlertType tipo, String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle("Copihue Express");

        alerta.setHeaderText(null);

        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}

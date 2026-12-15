
package org.example.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import org.example.modelo.Remitente;
import org.example.modelo.Envio;
import org.example.modelo.Sobre;
import org.example.modelo.Paquete;
import org.example.modelo.Carga;

import org.example.repository.EnvioRepository;
import org.example.repository.RemitenteRepository;

import java.sql.SQLException;

public class FormularioController {

    @FXML
    private Label lblTitulo;

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtDestinatario;

    @FXML
    private TextField txtCiudad;

    @FXML
    private ComboBox<String> cmbZona;

    @FXML
    private ComboBox<Remitente> cmbRemitente;

    @FXML
    private CheckBox chkNuevoRemitente;

    @FXML
    private HBox hboxNuevoRemitente;

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCantidadHojas;

    @FXML
    private ComboBox<String> cmbServicio;

    @FXML
    private TextField txtPeso;

    @FXML
    private ComboBox<String> cmbTamanio;

    @FXML
    private TextField txtCantidadBultos;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    private EnvioRepository envioRepository;

    private RemitenteRepository remitenteRepository;

    private Envio envioEnEdicion;

    @FXML
    public void initialize() {

        cmbTipo.getItems().addAll(
                "Sobre", "Paquete", "Carga");

        cmbZona.getItems().addAll(
                "Local", "Regional", "Nacional");

        cmbServicio.getItems().addAll(
                "Normal", "Certificado");

        cmbTamanio.getItems().addAll(
                "Pequeño", "Mediano", "Grande");

        cmbEstado.getItems().addAll(
                "Admitido", "En bodega", "En ruta", "Entregado");

        cmbEstado.setValue("Admitido");

        cmbEstado.setDisable(true);

        cmbTipo.valueProperty().addListener(
                (observable, anterior, nuevo) ->
                        configurarCamposPorTipo());

        chkNuevoRemitente.selectedProperty().addListener(
                (observable, anterior, nuevo) ->
                        configurarNuevoRemitente());

        configurarCamposPorTipo();

        configurarNuevoRemitente();
    }

    public void setRepositories(
            EnvioRepository envioRepository,
            RemitenteRepository remitenteRepository) {

        this.envioRepository = envioRepository;

        this.remitenteRepository = remitenteRepository;

        cargarRemitentes();
    }

    private void cargarRemitentes() {

        try {

            cmbRemitente.getItems().setAll(
                    remitenteRepository.listar());

        } catch (SQLException e) {

            mostrarAlerta(Alert.AlertType.ERROR,
                    "No se pudieron cargar los remitentes: "
                            + e.getMessage());
        }
    }

    private void configurarCamposPorTipo() {

        String tipo = cmbTipo.getValue();

        boolean esSobre = "Sobre".equals(tipo);

        boolean esPaquete = "Paquete".equals(tipo);

        boolean esCarga = "Carga".equals(tipo);

        txtCantidadHojas.setDisable(!esSobre);

        cmbServicio.setDisable(!esSobre);

        txtPeso.setDisable(!(esPaquete || esCarga));

        cmbTamanio.setDisable(!esPaquete);

        txtCantidadBultos.setDisable(!esCarga);
    }

    private void configurarNuevoRemitente() {

        boolean nuevo = chkNuevoRemitente.isSelected();

        hboxNuevoRemitente.setDisable(!nuevo);

        cmbRemitente.setDisable(nuevo);
    }

    private int leerEntero(TextField campo, String nombre) {

        String valor = campo.getText().trim();

        if (valor.isEmpty()) {

            throw new IllegalArgumentException(
                    "Debe ingresar " + nombre);
        }

        try {

            return Integer.parseInt(valor);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Debe ingresar un número entero válido para "
                            + nombre);
        }
    }

    private Envio construirEnvio(Remitente remitente) {

        String codigo = txtCodigo.getText().trim();

        String descripcion = txtDescripcion.getText().trim();

        String destinatario = txtDestinatario.getText().trim();

        String ciudad = txtCiudad.getText().trim();

        String zona = cmbZona.getValue();

        String tipo = cmbTipo.getValue();

        if (tipo == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un tipo de envío");
        }

        if (zona == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una zona");
        }

        switch (tipo) {

            case "Sobre":

                if (cmbServicio.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Debe seleccionar un servicio");
                }

                return new Sobre(
                        codigo,
                        descripcion,
                        destinatario,
                        ciudad,
                        zona,
                        remitente,
                        leerEntero(
                                txtCantidadHojas,
                                "la cantidad de hojas"),
                        cmbServicio.getValue());

            case "Paquete":

                if (cmbTamanio.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Debe seleccionar un tamaño");
                }

                return new Paquete(
                        codigo,
                        descripcion,
                        destinatario,
                        ciudad,
                        zona,
                        remitente,
                        leerEntero(txtPeso, "el peso"),
                        cmbTamanio.getValue());

            case "Carga":

                return new Carga(
                        codigo,
                        descripcion,
                        destinatario,
                        ciudad,
                        zona,
                        remitente,
                        leerEntero(txtPeso, "el peso"),
                        leerEntero(
                                txtCantidadBultos,
                                "la cantidad de bultos"));

            default:

                throw new IllegalArgumentException(
                        "Tipo de envío inválido");
        }
    }

    @FXML
    private void guardarEnvio() {

        try {

            if (envioEnEdicion != null) {

                guardarCambios();

                return;
            }

            Remitente remitente;

            boolean nuevoRemitente =
                    chkNuevoRemitente.isSelected();

            if (nuevoRemitente) {

                remitente = new Remitente(
                        txtRut.getText().trim(),
                        txtNombre.getText().trim(),
                        txtTelefono.getText().trim());

            } else {

                remitente = cmbRemitente.getValue();

                if (remitente == null) {

                    mostrarAlerta(Alert.AlertType.WARNING,
                            "Debe seleccionar un remitente");

                    return;
                }
            }

            Envio envio = construirEnvio(remitente);

            if (nuevoRemitente) {

                if (!remitenteRepository.registrar(remitente)) {

                    mostrarAlerta(Alert.AlertType.ERROR,
                            "No se pudo registrar el remitente");

                    return;
                }

                cargarRemitentes();

                chkNuevoRemitente.setSelected(false);

                cmbRemitente.setValue(remitente);
            }

            if (envioRepository.registrar(envio)) {

                mostrarAlerta(Alert.AlertType.INFORMATION,
                        "Envío registrado correctamente");

                Stage ventana =
                        (Stage) btnGuardar.getScene().getWindow();

                ventana.close();

            } else {

                mostrarAlerta(Alert.AlertType.ERROR,
                        "No se pudo registrar el envío");
            }

        } catch (SQLException | IllegalArgumentException e) {

            mostrarAlerta(Alert.AlertType.ERROR,
                    e.getMessage());
        }
    }

    public void prepararEdicion(Envio envio) {

        envioEnEdicion = envio;

        lblTitulo.setText("Editar envío");

        txtCodigo.setText(envio.getCodigo());

        cmbTipo.setValue(
                envio.getClass().getSimpleName());

        txtDescripcion.setText(
                envio.getDescripcion());

        txtDestinatario.setText(
                envio.getDestinatario());

        txtCiudad.setText(
                envio.getCiudad());

        cmbZona.setValue(envio.getZona());

        cmbRemitente.setValue(envio.getRemitente());

        for (Remitente remitente : cmbRemitente.getItems()) {

            if (remitente.getRut().equals(
                    envio.getRemitente().getRut())) {

                cmbRemitente.setValue(remitente);

                break;
            }
        }

        chkNuevoRemitente.setSelected(false);

        txtCodigo.setDisable(true);

        cmbTipo.setDisable(true);

        cmbRemitente.setDisable(true);

        chkNuevoRemitente.setDisable(true);

        hboxNuevoRemitente.setDisable(true);

        if (envio instanceof Sobre sobre) {

            txtCantidadHojas.setText(
                    String.valueOf(sobre.getCantidadHojas()));

            cmbServicio.setValue(
                    sobre.getServicio());

        } else if (envio instanceof Paquete paquete) {

            txtPeso.setText(
                    String.valueOf(paquete.getPeso()));

            cmbTamanio.setValue(
                    paquete.getTamanio());

        } else if (envio instanceof Carga carga) {

            txtPeso.setText(
                    String.valueOf(carga.getPeso()));

            txtCantidadBultos.setText(
                    String.valueOf(carga.getCantidadBultos()));
        }

        configurarCamposPorTipo();

        configurarEstadosEdicion(envio.getEstado());

        btnGuardar.setText("Guardar cambios");

        btnGuardar.setDisable(
                "Entregado".equals(envio.getEstado()));
    }

    private void configurarEstadosEdicion(String estado) {

        cmbEstado.getItems().clear();

        switch (estado) {

            case "Admitido":

                cmbEstado.getItems().addAll(
                        "Admitido", "En bodega");

                break;

            case "En bodega":

                cmbEstado.getItems().addAll(
                        "En bodega", "En ruta");

                break;

            case "En ruta":

                cmbEstado.getItems().addAll(
                        "En ruta", "Entregado");

                break;

            case "Entregado":

                cmbEstado.getItems().add("Entregado");

                break;
        }

        cmbEstado.setValue(estado);

        cmbEstado.setDisable(
                "Entregado".equals(estado));
    }

    private void guardarCambios() throws SQLException {

        if ("Entregado".equals(envioEnEdicion.getEstado())) {

            throw new IllegalArgumentException(
                    "Un envío entregado no puede editarse");
        }

        Envio actualizado = construirEnvio(
                envioEnEdicion.getRemitente());

        String estado = cmbEstado.getValue();

        if (estado == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un estado");
        }

        if (!"Admitido".equals(estado)) {

            actualizado.setEstado("En bodega");
        }

        if ("En ruta".equals(estado)
                || "Entregado".equals(estado)) {

            actualizado.setEstado("En ruta");
        }

        if ("Entregado".equals(estado)) {

            actualizado.setEstado("Entregado");
        }

        if (envioRepository.actualizar(actualizado)) {

            mostrarAlerta(Alert.AlertType.INFORMATION,
                    "Envío actualizado correctamente");

            Stage ventana =
                    (Stage) btnGuardar.getScene().getWindow();

            ventana.close();

        } else {

            mostrarAlerta(Alert.AlertType.ERROR,
                    "No se pudo actualizar el envío");
        }
    }

    @FXML
    private void cancelar() {

        Stage ventana =
                (Stage) btnCancelar.getScene().getWindow();

        ventana.close();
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

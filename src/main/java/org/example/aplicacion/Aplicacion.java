
package org.example.aplicacion;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.example.controlador.PrincipalController;

import org.example.dao.EnvioDAOImpl;
import org.example.dao.RemitenteDAOImpl;

import org.example.repository.EnvioRepository;
import org.example.repository.RemitenteRepository;

public class Aplicacion extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/vistas/principal.fxml"));

        Scene escena = new Scene(loader.load());

        escena.getStylesheets().add(
                getClass().getResource("/estilos/principal.css")
                        .toExternalForm());

        PrincipalController controlador =
                loader.getController();

        EnvioRepository repository =
                new EnvioRepository(new EnvioDAOImpl());

        RemitenteRepository remitenteRepository =
                new RemitenteRepository(new RemitenteDAOImpl());

        controlador.setRepository(repository);

        controlador.setRemitenteRepository(remitenteRepository);

        stage.setTitle("Copihue Express");

        stage.setScene(escena);

        stage.show();
    }
}

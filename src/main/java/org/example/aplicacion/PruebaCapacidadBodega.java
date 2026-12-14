
package org.example.aplicacion;

import org.example.dao.EnvioDAOImpl;
import org.example.dao.RemitenteDAOImpl;
import org.example.modelo.Envio;
import org.example.modelo.Remitente;
import org.example.modelo.Sobre;
import org.example.modelo.Paquete;
import org.example.modelo.Carga;
import org.example.repository.EnvioRepository;
import org.example.repository.RemitenteRepository;

import java.sql.SQLException;

public class PruebaCapacidadBodega {

    public static void main(String[] args) {

        EnvioRepository repository =
                new EnvioRepository(new EnvioDAOImpl());

        RemitenteRepository remitenteRepository =
                new RemitenteRepository(new RemitenteDAOImpl());

        try {

            if (!repository.listar().isEmpty()) {
                System.out.println("La tabla envios debe estar vacía");
                return;
            }

            Remitente r1 = new Remitente(
                    "99999999-K", "Remitente de Prueba", "912345678");

            Remitente r2 = new Remitente(
                    "99999998-K", "Remitente de Prueba 2", "923456789");

            Remitente r3 = new Remitente(
                    "99999997-K", "Remitente de Prueba 3", "934567890");

            Remitente[] remitentes = {r1, r2, r3};

            for (Remitente r : remitentes) {
                if (remitenteRepository.buscarPorRut(r.getRut()) == null) {
                    remitenteRepository.registrar(r);
                }
            }

            probarCapacidad(repository, remitentes, "Sobre", 10);
            probarCapacidad(repository, remitentes, "Paquete", 6);
            probarCapacidad(repository, remitentes, "Carga", 3);

            System.out.println("\nPruebas finalizadas correctamente");

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void probarCapacidad(
            EnvioRepository repository,
            Remitente[] remitentes,
            String tipo,
            int limite) throws SQLException {

        System.out.println("\n--- PRUEBA DE " + tipo.toUpperCase() + " ---");

        for (int i = 1; i <= limite; i++) {

            Remitente remitente =
                    remitentes[(i - 1) % remitentes.length];

            Envio envio = crearEnvio(tipo, i, remitente);

            if (!repository.registrar(envio)) {
                throw new IllegalStateException("Error al registrar");
            }

            System.out.println(envio.getCodigo() + ": true");
        }

        Envio adicional = crearEnvio(
                tipo, limite + 1, remitentes[0]);

        try {

            if (repository.registrar(adicional)) {
                throw new IllegalStateException(
                        "Se permitió superar la capacidad");
            }

            throw new IllegalStateException(
                    "Registro rechazado sin excepción");

        } catch (IllegalArgumentException e) {

            if (!e.getMessage().contains("capacidad máxima")) {
                throw e;
            }

            System.out.println("Rechazado: " + e.getMessage());
        }

        if ("Carga".equals(tipo)) {

            System.out.println("\n--- LIBERAR CAPACIDAD ---");

            Envio entregado =
                    repository.buscarPorCodigo("CG-920001");

            entregado.setEstado("En bodega");
            repository.actualizar(entregado);

            entregado.setEstado("En ruta");
            repository.actualizar(entregado);

            entregado.setEstado("Entregado");
            repository.actualizar(entregado);

            System.out.println("Primera carga: "
                    + entregado.getEstado());

            if (!repository.registrar(adicional)) {
                throw new IllegalStateException(
                        "No se pudo registrar la nueva carga");
            }

            System.out.println("Nueva carga registrada: true");
        }

        for (Envio envio : repository.listar()) {

            if (!"Entregado".equals(envio.getEstado())) {
                repository.eliminar(envio.getCodigo());
            }
        }
    }

    private static Envio crearEnvio(
            String tipo, int numero, Remitente remitente) {

        String sufijo = String.format("%06d", 920000 + numero);

        switch (tipo) {

            case "Sobre":
                return new Sobre(
                        "SB-" + sufijo,
                        "Documentos de prueba",
                        "Juan Pérez",
                        "Concepción",
                        "Local",
                        remitente,
                        20,
                        "Normal"
                );

            case "Paquete":
                return new Paquete(
                        "PQ-" + sufijo,
                        "Ropa de prueba",
                        "Pedro Soto",
                        "Concepción",
                        "Local",
                        remitente,
                        10,
                        "Mediano"
                );

            case "Carga":
                return new Carga(
                        "CG-" + sufijo,
                        "Muebles de prueba",
                        "María Torres",
                        "Concepción",
                        "Local",
                        remitente,
                        100,
                        2
                );

            default:
                throw new IllegalArgumentException(
                        "Tipo de envío no válido");
        }
    }
}

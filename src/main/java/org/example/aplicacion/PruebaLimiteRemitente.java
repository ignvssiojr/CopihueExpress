package org.example.aplicacion;

import org.example.dao.EnvioDAOImpl;
import org.example.dao.RemitenteDAOImpl;
import org.example.modelo.Envio;
import org.example.modelo.Remitente;
import org.example.modelo.Sobre;
import org.example.repository.EnvioRepository;
import org.example.repository.RemitenteRepository;

import java.sql.SQLException;

public class PruebaLimiteRemitente {

    public static void main(String[] args) {

        EnvioRepository repository =
                new EnvioRepository(new EnvioDAOImpl());

        RemitenteRepository remitenteRepository =
                new RemitenteRepository(new RemitenteDAOImpl());

        try {

            Remitente remitente =
                    remitenteRepository.buscarPorRut("99999999-K");

            if (remitente == null) {
                System.out.println("Remitente no encontrado");
                return;
            }

            if (!repository.listar().isEmpty()) {
                System.out.println("La tabla envios debe estar vacía");
                return;
            }

            System.out.println("--- REGISTRAR CINCO ENVÍOS ---");

            for (int i = 1; i <= 5; i++) {

                String codigo = String.format("SB-%06d", 910000 + i);

                Envio sobre = new Sobre(
                        codigo,
                        "Documentos de prueba",
                        "Juan Pérez",
                        "Concepción",
                        "Local",
                        remitente,
                        20,
                        "Normal"
                );

                System.out.println(codigo + ": "
                        + repository.registrar(sobre));
            }

            Envio entregado =
                    repository.buscarPorCodigo("SB-910001");

            entregado.setEstado("En bodega");
            repository.actualizar(entregado);

            entregado.setEstado("En ruta");
            repository.actualizar(entregado);

            entregado.setEstado("Entregado");
            repository.actualizar(entregado);

            System.out.println("\nPrimer envío: "
                    + entregado.getEstado());

            System.out.println("Cantidad de envíos del remitente: "
                    + repository.contarEnviosRemitente(remitente.getRut()));

            System.out.println("\n--- INTENTAR SEXTO ENVÍO ---");

            Envio sexto = new Sobre(
                    "SB-910006",
                    "Sexto envío de prueba",
                    "Pedro Soto",
                    "Concepción",
                    "Local",
                    remitente,
                    30,
                    "Normal"
            );

            try {

                if (repository.registrar(sexto)) {
                    System.out.println("ERROR: Se permitió registrar el sexto envío");
                    repository.eliminar(sexto.getCodigo());
                } else {
                    System.out.println("ERROR: Registro fallido sin excepción");
                }

            } catch (IllegalArgumentException e) {

                System.out.println("Rechazado: " + e.getMessage());
            }

            System.out.println("\nCantidad final: "
                    + repository.contarEnviosRemitente(remitente.getRut()));

            for (int i = 2; i <= 5; i++) {
                String codigo = String.format("SB-%06d", 910000 + i);
                repository.eliminar(codigo);
            }

            System.out.println("Prueba finalizada");

        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
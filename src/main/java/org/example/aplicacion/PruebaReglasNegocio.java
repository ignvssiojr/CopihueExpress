package org.example.aplicacion;

import org.example.dao.EnvioDAOImpl;
import org.example.dao.RemitenteDAOImpl;
import org.example.modelo.Envio;
import org.example.modelo.Paquete;
import org.example.modelo.Remitente;
import org.example.repository.EnvioRepository;
import org.example.repository.RemitenteRepository;

import java.sql.SQLException;

public class PruebaReglasNegocio {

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

            Envio paquete = new Paquete(
                    "PQ-900002",
                    "Prueba de estados",
                    "Juan Pérez",
                    "Concepción",
                    "Local",
                    remitente,
                    10,
                    "Mediano"
            );

            System.out.println("Registro exitoso: "
                    + repository.registrar(paquete));

            System.out.println("Estado inicial: "
                    + paquete.getEstado());

            System.out.println("\n--- CAMBIO INCORRECTO ---");

            try {
                paquete.setEstado("En ruta");
                System.out.println("ERROR: Se permitió saltar un estado");
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Rechazado: " + e.getMessage());
            }

            System.out.println("\n--- CAMBIOS CORRECTOS ---");

            paquete.setEstado("En bodega");
            System.out.println("En bodega: "
                    + repository.actualizar(paquete));

            paquete.setEstado("En ruta");
            System.out.println("En ruta: "
                    + repository.actualizar(paquete));

            paquete.setEstado("Entregado");
            System.out.println("Entregado: "
                    + repository.actualizar(paquete));

            Envio entregado =
                    repository.buscarPorCodigo("PQ-900002");

            System.out.println("Estado guardado: "
                    + entregado.getEstado());

            System.out.println("\n--- RESTRICCIONES ---");

            try {
                repository.actualizar(entregado);
                System.out.println("ERROR: Se permitió modificar");
            } catch (IllegalArgumentException e) {
                System.out.println("Rechazado: " + e.getMessage());
            }

            try {
                repository.eliminar("PQ-900002");
                System.out.println("ERROR: Se permitió eliminar");
            } catch (IllegalArgumentException e) {
                System.out.println("Rechazado: " + e.getMessage());
            }

            System.out.println("\n--- INDICADORES ---");

            System.out.println("Cantidad total: "
                    + repository.calcularCantidadTotal());

            System.out.println("Peso pendiente: "
                    + repository.calcularPesoTotal() + " kg");

            System.out.println("Prueba finalizada");

        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
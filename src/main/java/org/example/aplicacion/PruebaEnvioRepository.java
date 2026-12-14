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

public class PruebaEnvioRepository {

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
                System.out.println("La tabla envios debe estar vacía para esta prueba");
                return;
            }

            Envio sobre = new Sobre(
                    "SB-900001",
                    "Documentos de prueba",
                    "Juan Pérez",
                    "Los Ángeles",
                    "Regional",
                    remitente,
                    60,
                    "Certificado"
            );

            Envio paquete = new Paquete(
                    "PQ-900001",
                    "Ropa de prueba",
                    "Pedro Soto",
                    "Concepción",
                    "Local",
                    remitente,
                    8,
                    "Mediano"
            );

            Envio carga = new Carga(
                    "CG-900001",
                    "Muebles de prueba",
                    "María Torres",
                    "Santiago",
                    "Nacional",
                    remitente,
                    120,
                    3
            );

            System.out.println("Sobre registrado: "
                    + repository.registrar(sobre));

            System.out.println("Paquete registrado: "
                    + repository.registrar(paquete));

            System.out.println("Costo antes del descuento: $"
                    + repository.calcularCostoTotal());

            System.out.println("Carga registrada: "
                    + repository.registrar(carga));

            System.out.println("\n--- COSTOS CON DESCUENTO ---");

            for (Envio envio : repository.listar()) {
                System.out.println(envio.getCodigo() + ": $"
                        + repository.calcularCosto(envio));
            }

            System.out.println("\n--- INDICADORES ---");

            System.out.println("Cantidad total: "
                    + repository.calcularCantidadTotal());

            System.out.println("Costo total: $"
                    + repository.calcularCostoTotal());

            System.out.println("Peso total: "
                    + repository.calcularPesoTotal() + " kg");

            System.out.println("\n--- ELIMINAR CARGA ---");

            System.out.println("Carga eliminada: "
                    + repository.eliminar("CG-900001"));

            System.out.println("Costo sin descuento: $"
                    + repository.calcularCostoTotal());

            repository.eliminar("SB-900001");
            repository.eliminar("PQ-900001");

            System.out.println("Prueba finalizada");

        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
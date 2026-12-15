package org.example.modelo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

public class EnvioTest {

    private Remitente remitente;

    @BeforeEach
    public void prepararDatos() {

        remitente = new Remitente(
                "99999999-K",
                "Remitente de Prueba",
                "912345678");
    }

    @Test
    public void calcularCostoSobre() {

        Sobre sobre = new Sobre(
                "SB-000001",
                "Documentos",
                "Juan Perez",
                "Los Angeles",
                "Regional",
                remitente,
                60,
                "Certificado");

        assertEquals(7200, sobre.calcularCosto());
    }

    @Test
    public void calcularCostoPaquete() {

        Paquete paquete = new Paquete(
                "PQ-000001",
                "Ropa",
                "Pedro Soto",
                "Concepcion",
                "Local",
                remitente,
                8,
                "Mediano");

        assertEquals(10800, paquete.calcularCosto());
    }

    @Test
    public void calcularCostoCarga() {

        Carga carga = new Carga(
                "CG-000001",
                "Mercaderia",
                "Carlos Perez",
                "Santiago",
                "Nacional",
                remitente,
                120,
                3);

        assertEquals(102000, carga.calcularCosto());
    }

    @Test
    public void rechazarPesoInvalidoPaquete() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Paquete(
                    "PQ-000002",
                    "Prueba",
                    "Juan Perez",
                    "Concepcion",
                    "Local",
                    remitente,
                    31,
                    "Mediano");
        });
    }

    @Test
    public void rechazarPesoInvalidoCarga() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Carga(
                    "CG-000002",
                    "Prueba",
                    "Juan Perez",
                    "Concepcion",
                    "Local",
                    remitente,
                    30,
                    3);
        });
    }

    @Test
    public void rechazarCantidadHojasInvalida() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Sobre(
                    "SB-000002",
                    "Prueba",
                    "Juan Perez",
                    "Concepcion",
                    "Local",
                    remitente,
                    101,
                    "Normal");
        });
    }

    @Test
    public void rechazarCantidadBultosInvalida() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Carga(
                    "CG-000003",
                    "Prueba",
                    "Juan Perez",
                    "Concepcion",
                    "Local",
                    remitente,
                    50,
                    11);
        });
    }

    @Test
    public void permitirCambioEstadoValido() {

        Sobre sobre = new Sobre(
                "SB-000003",
                "Documentos",
                "Juan Perez",
                "Concepcion",
                "Local",
                remitente,
                20,
                "Normal");

        assertEquals("Admitido", sobre.getEstado());

        sobre.setEstado("En bodega");

        assertEquals("En bodega", sobre.getEstado());

        sobre.setEstado("En ruta");

        assertEquals("En ruta", sobre.getEstado());

        sobre.setEstado("Entregado");

        assertEquals("Entregado", sobre.getEstado());
    }

    @Test
    public void rechazarSaltoDeEstado() {

        Sobre sobre = new Sobre(
                "SB-000004",
                "Documentos",
                "Juan Perez",
                "Concepcion",
                "Local",
                remitente,
                20,
                "Normal");

        assertThrows(IllegalArgumentException.class, () -> {

            sobre.setEstado("En ruta");
        });

        assertEquals("Admitido", sobre.getEstado());
    }

    @Test
    public void rechazarRetrocesoDeEstado() {

        Sobre sobre = new Sobre(
                "SB-000005",
                "Documentos",
                "Juan Perez",
                "Concepcion",
                "Local",
                remitente,
                20,
                "Normal");

        sobre.setEstado("En bodega");

        assertThrows(IllegalArgumentException.class, () -> {

            sobre.setEstado("Admitido");
        });

        assertEquals("En bodega", sobre.getEstado());
    }
}

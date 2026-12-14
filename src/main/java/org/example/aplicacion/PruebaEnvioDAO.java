package org.example.aplicacion;

import org.example.dao.EnvioDAO;
import org.example.dao.EnvioDAOImpl;
import org.example.dao.RemitenteDAO;
import org.example.dao.RemitenteDAOImpl;
import org.example.modelo.Envio;
import org.example.modelo.Remitente;
import org.example.modelo.Sobre;

import java.sql.SQLException;

public class PruebaEnvioDAO {

    public static void main(String[] args) {

        EnvioDAO envioDAO = new EnvioDAOImpl();
        RemitenteDAO remitenteDAO = new RemitenteDAOImpl();

        try {

            Remitente remitente =
                    remitenteDAO.buscarPorRut("99999999-K");

            if (remitente == null) {
                System.out.println("Remitente no encontrado");
                return;
            }

            if (envioDAO.buscarPorCodigo("SB-900001") != null) {
                System.out.println("El código de prueba ya existe");
                return;
            }

            Envio sobre = new Sobre(
                    "SB-900001",
                    "Documentos de prueba",
                    "Destinatario de Prueba",
                    "Los Ángeles",
                    "Regional",
                    remitente,
                    60,
                    "Certificado"
            );

            System.out.println("Registro exitoso: "
                    + envioDAO.insertar(sobre));

            Envio encontrado =
                    envioDAO.buscarPorCodigo("SB-900001");

            if (encontrado == null) {
                System.out.println("Envío no encontrado");
                return;
            }

            System.out.println("Envío encontrado: " + encontrado);

            System.out.println("Costo: $"
                    + encontrado.calcularCosto());

            encontrado.setEstado("En bodega");

            System.out.println("Actualización exitosa: "
                    + envioDAO.actualizar(encontrado));

            System.out.println("Estado actualizado: "
                    + envioDAO.buscarPorCodigo("SB-900001").getEstado());

            System.out.println("Lista de envíos: "
                    + envioDAO.listar());

            System.out.println("Eliminación exitosa: "
                    + envioDAO.eliminar("SB-900001"));

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
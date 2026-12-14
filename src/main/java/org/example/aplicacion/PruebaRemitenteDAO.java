package org.example.aplicacion;

import org.example.dao.RemitenteDAO;
import org.example.dao.RemitenteDAOImpl;
import org.example.modelo.Remitente;

import java.sql.SQLException;

public class PruebaRemitenteDAO {

    public static void main(String[] args) {

        RemitenteDAO dao = new RemitenteDAOImpl();

        try {

            Remitente remitente = new Remitente(
                    "99999999-K",
                    "Remitente de Prueba",
                    "912345678"
            );

            if (dao.buscarPorRut(remitente.getRut()) == null) {
                System.out.println("Registro exitoso: "
                        + dao.insertar(remitente));
            }

            System.out.println("Remitente encontrado: "
                    + dao.buscarPorRut("99999999-K"));

            System.out.println("Lista de remitentes: "
                    + dao.listar());

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
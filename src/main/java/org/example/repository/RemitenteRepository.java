package org.example.repository;

import org.example.dao.RemitenteDAO;
import org.example.modelo.Remitente;

import java.sql.SQLException;
import java.util.List;

public class RemitenteRepository {

    private RemitenteDAO remitenteDAO;

    public RemitenteRepository(RemitenteDAO remitenteDAO) {
        this.remitenteDAO = remitenteDAO;
    }
    public boolean registrar(Remitente remitente) throws SQLException {

        if (remitenteDAO.buscarPorRut(remitente.getRut()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un remitente con ese RUT");
        }

        return remitenteDAO.insertar(remitente);
    }
    public Remitente buscarPorRut(String rut) throws SQLException {
        return remitenteDAO.buscarPorRut(rut);
    }
    public List<Remitente> listar() throws SQLException {
        return remitenteDAO.listar();
    }
}
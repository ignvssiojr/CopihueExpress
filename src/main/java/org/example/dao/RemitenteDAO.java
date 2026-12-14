package org.example.dao;

import org.example.modelo.Remitente;
import java.util.List;
import java.sql.SQLException;

public interface RemitenteDAO {

    boolean insertar(Remitente remitente) throws SQLException;

    Remitente buscarPorRut(String rut) throws SQLException;

    List<Remitente> listar() throws SQLException;

}
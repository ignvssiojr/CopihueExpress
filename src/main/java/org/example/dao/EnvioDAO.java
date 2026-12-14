package org.example.dao;

import org.example.modelo.Envio;
import java.sql.SQLException;
import java.util.List;

public interface EnvioDAO {

    boolean insertar(Envio envio) throws SQLException;

    boolean actualizar(Envio envio) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;

    Envio buscarPorCodigo(String codigo) throws SQLException;

    List<Envio> listar() throws SQLException;

}
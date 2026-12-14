package org.example.dao;

import org.example.config.Conexion;
import org.example.modelo.Remitente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RemitenteDAOImpl implements RemitenteDAO {

    @Override
    public boolean insertar(Remitente remitente) throws SQLException {

        String sql = "INSERT INTO remitentes (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, remitente.getRut());
            ps.setString(2, remitente.getNombre());
            ps.setString(3, remitente.getTelefono());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Remitente buscarPorRut(String rut) throws SQLException {

        String sql = "SELECT * FROM remitentes WHERE rut = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Remitente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    );
                }
            }
        }

        return null;
    }

    @Override
    public List<Remitente> listar() throws SQLException {

        List<Remitente> remitentes = new ArrayList<>();

        String sql = "SELECT * FROM remitentes";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Remitente remitente = new Remitente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );

                remitentes.add(remitente);
            }
        }

        return remitentes;
    }
}
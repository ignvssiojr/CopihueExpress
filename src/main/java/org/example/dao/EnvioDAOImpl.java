package org.example.dao;

import org.example.config.Conexion;
import org.example.modelo.Envio;
import org.example.modelo.Sobre;
import org.example.modelo.Paquete;
import org.example.modelo.Carga;
import org.example.modelo.Remitente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EnvioDAOImpl implements EnvioDAO {

    private String obtenerTipo(Envio envio) {

        if (envio instanceof Sobre) {
            return "Sobre";
        } else if (envio instanceof Paquete) {
            return "Paquete";
        } else if (envio instanceof Carga) {
            return "Carga";
        }

        throw new IllegalArgumentException("Tipo de envío no válido");
    }
    @Override
    public boolean insertar(Envio envio) throws SQLException {

        String sql = "INSERT INTO envios (codigo, tipo, descripcion, "
                + "destinatario, ciudad, zona, estado, rut_remitente, "
                + "cantidad_hojas, servicio, peso, tamanio, cantidad_bultos) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, envio.getCodigo());
            ps.setString(2, obtenerTipo(envio));
            ps.setString(3, envio.getDescripcion());
            ps.setString(4, envio.getDestinatario());
            ps.setString(5, envio.getCiudad());
            ps.setString(6, envio.getZona());
            ps.setString(7, envio.getEstado());
            ps.setString(8, envio.getRemitente().getRut());

            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.INTEGER);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.INTEGER);

            if (envio instanceof Sobre) {

                Sobre sobre = (Sobre) envio;

                ps.setInt(9, sobre.getCantidadHojas());
                ps.setString(10, sobre.getServicio());

            } else if (envio instanceof Paquete) {

                Paquete paquete = (Paquete) envio;

                ps.setInt(11, paquete.getPeso());
                ps.setString(12, paquete.getTamanio());

            } else if (envio instanceof Carga) {

                Carga carga = (Carga) envio;

                ps.setInt(11, carga.getPeso());
                ps.setInt(13, carga.getCantidadBultos());
            }

            return ps.executeUpdate() > 0;
        }
    }
    @Override
    public boolean actualizar(Envio envio) throws SQLException {

        String sql = "UPDATE envios SET descripcion = ?, "
                + "destinatario = ?, ciudad = ?, zona = ?, estado = ?, "
                + "cantidad_hojas = ?, servicio = ?, peso = ?, "
                + "tamanio = ?, cantidad_bultos = ? "
                + "WHERE codigo = ? AND estado <> 'Entregado'";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, envio.getDescripcion());
            ps.setString(2, envio.getDestinatario());
            ps.setString(3, envio.getCiudad());
            ps.setString(4, envio.getZona());
            ps.setString(5, envio.getEstado());

            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);

            if (envio instanceof Sobre) {

                Sobre sobre = (Sobre) envio;

                ps.setInt(6, sobre.getCantidadHojas());
                ps.setString(7, sobre.getServicio());

            } else if (envio instanceof Paquete) {

                Paquete paquete = (Paquete) envio;

                ps.setInt(8, paquete.getPeso());
                ps.setString(9, paquete.getTamanio());

            } else if (envio instanceof Carga) {

                Carga carga = (Carga) envio;

                ps.setInt(8, carga.getPeso());
                ps.setInt(10, carga.getCantidadBultos());
            }

            ps.setString(11, envio.getCodigo());

            return ps.executeUpdate() > 0;
        }
    }
    @Override
    public boolean eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM envios "
                + "WHERE codigo = ? AND estado <> 'Entregado'";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            return ps.executeUpdate() > 0;
        }
    }
    private Envio convertirEnvio(ResultSet rs) throws SQLException {

        Remitente remitente = new Remitente(
                rs.getString("rut_remitente"),
                rs.getString("nombre_remitente"),
                rs.getString("telefono_remitente")
        );

        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        String destinatario = rs.getString("destinatario");
        String ciudad = rs.getString("ciudad");
        String zona = rs.getString("zona");
        String tipo = rs.getString("tipo");
        String estado = rs.getString("estado");

        Envio envio;

        switch (tipo) {

            case "Sobre":
                envio = new Sobre(codigo, descripcion,
                        destinatario, ciudad, zona, remitente,
                        rs.getInt("cantidad_hojas"),
                        rs.getString("servicio"));
                break;

            case "Paquete":
                envio = new Paquete(codigo, descripcion,
                        destinatario, ciudad, zona, remitente,
                        rs.getInt("peso"),
                        rs.getString("tamanio"));
                break;

            case "Carga":
                envio = new Carga(codigo, descripcion,
                        destinatario, ciudad, zona, remitente,
                        rs.getInt("peso"),
                        rs.getInt("cantidad_bultos"));
                break;

            default:
                throw new SQLException("Tipo de envío no válido");
        }

        recuperarEstado(envio, estado);

        return envio;
    }
    private void recuperarEstado(Envio envio, String estado)
            throws SQLException {

        switch (estado) {

            case "Admitido":
                break;

            case "En bodega":
                envio.setEstado("En bodega");
                break;

            case "En ruta":
                envio.setEstado("En bodega");
                envio.setEstado("En ruta");
                break;

            case "Entregado":
                envio.setEstado("En bodega");
                envio.setEstado("En ruta");
                envio.setEstado("Entregado");
                break;

            default:
                throw new SQLException("Estado de envío no válido");
        }
    }
    @Override
    public Envio buscarPorCodigo(String codigo) throws SQLException {

        String sql = "SELECT e.*, r.nombre AS nombre_remitente, "
                + "r.telefono AS telefono_remitente "
                + "FROM envios e "
                + "INNER JOIN remitentes r ON e.rut_remitente = r.rut "
                + "WHERE e.codigo = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return convertirEnvio(rs);
                }
            }
        }

        return null;
    }
    @Override
    public List<Envio> listar() throws SQLException {

        List<Envio> envios = new ArrayList<>();

        String sql = "SELECT e.*, r.nombre AS nombre_remitente, "
                + "r.telefono AS telefono_remitente "
                + "FROM envios e "
                + "INNER JOIN remitentes r ON e.rut_remitente = r.rut";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                envios.add(convertirEnvio(rs));
            }
        }

        return envios;
    }
}
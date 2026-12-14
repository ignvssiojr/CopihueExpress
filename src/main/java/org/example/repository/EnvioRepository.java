package org.example.repository;

import org.example.dao.EnvioDAO;
import org.example.modelo.Envio;
import org.example.modelo.Sobre;
import org.example.modelo.Paquete;
import org.example.modelo.Carga;
import org.example.modelo.Pesable;

import java.sql.SQLException;
import java.util.List;

public class EnvioRepository {

    private EnvioDAO envioDAO;

    public EnvioRepository(EnvioDAO envioDAO) {
        this.envioDAO = envioDAO;
    }

    public List<Envio> listar() throws SQLException {
        return envioDAO.listar();
    }

    public Envio buscarPorCodigo(String codigo) throws SQLException {
        return envioDAO.buscarPorCodigo(codigo);
    }

    private void validarLimiteRemitente(Envio envio) throws SQLException {
        int cantidad = 0;
        for (Envio e : envioDAO.listar()) {
            if (e.getRemitente().getRut().equals(
                    envio.getRemitente().getRut())) {

                cantidad++;
            }
        }
        if (cantidad >= 5) {
            throw new IllegalArgumentException(
                    "El remitente ya tiene 5 envíos registrados");
        }
    }

    private void validarCapacidadBodega(Envio envio) throws SQLException {

        int sobres = 0;
        int paquetes = 0;
        int cargas = 0;

        for (Envio e : envioDAO.listar()) {

            if (!"Entregado".equals(e.getEstado())) {

                if (e instanceof Sobre) {
                    sobres++;

                } else if (e instanceof Paquete) {
                    paquetes++;

                } else if (e instanceof Carga) {
                    cargas++;
                }
            }
        }

        if (envio instanceof Sobre && sobres >= 10) {
            throw new IllegalArgumentException(
                    "La bodega alcanzó su capacidad máxima de sobres");
        }

        if (envio instanceof Paquete && paquetes >= 6) {
            throw new IllegalArgumentException(
                    "La bodega alcanzó su capacidad máxima de paquetes");
        }

        if (envio instanceof Carga && cargas >= 3) {
            throw new IllegalArgumentException(
                    "La bodega alcanzó su capacidad máxima de cargas");
        }
    }

    public boolean registrar(Envio envio) throws SQLException {

        if (envioDAO.buscarPorCodigo(envio.getCodigo()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un envío con ese código");
        }

        if (!"Admitido".equals(envio.getEstado())) {
            throw new IllegalArgumentException(
                    "Un envío nuevo debe estar en estado Admitido");
        }

        validarLimiteRemitente(envio);
        validarCapacidadBodega(envio);

        return envioDAO.insertar(envio);
    }

    public boolean actualizar(Envio envio) throws SQLException {

        Envio existente = envioDAO.buscarPorCodigo(envio.getCodigo());

        if (existente == null) {
            throw new IllegalArgumentException(
                    "El envío no existe");
        }

        if ("Entregado".equals(existente.getEstado())) {
            throw new IllegalArgumentException(
                    "Un envío entregado no puede modificarse");
        }

        if (!existente.getClass().equals(envio.getClass())) {
            throw new IllegalArgumentException(
                    "No se puede modificar el tipo de envío");
        }

        if (!existente.getRemitente().getRut().equals(
                envio.getRemitente().getRut())) {
            throw new IllegalArgumentException(
                    "No se puede modificar el remitente");
        }

        existente.setEstado(envio.getEstado());

        return envioDAO.actualizar(envio);
    }

    public boolean eliminar(String codigo) throws SQLException {

        Envio existente = envioDAO.buscarPorCodigo(codigo);

        if (existente == null) {
            throw new IllegalArgumentException(
                    "El envío no existe");
        }

        if ("Entregado".equals(existente.getEstado())) {
            throw new IllegalArgumentException(
                    "Un envío entregado no puede eliminarse");
        }

        return envioDAO.eliminar(codigo);
    }

    public int contarEnviosRemitente(String rut) throws SQLException {

        int cantidad = 0;

        for (Envio envio : envioDAO.listar()) {

            if (envio.getRemitente().getRut().equals(rut)) {
                cantidad++;
            }
        }

        return cantidad;
    }

    public int calcularCosto(Envio envio) throws SQLException {

        int cantidad = contarEnviosRemitente(
                envio.getRemitente().getRut());

        return calcularCosto(envio, cantidad);
    }

    public int calcularCosto(Envio envio, int cantidad) {

        int costo = envio.calcularCosto();

        if (cantidad >= 3) {
            costo = (int) Math.round(costo * 0.90);
        }

        return costo;
    }

    public int calcularCantidadTotal() throws SQLException {
        return envioDAO.listar().size();
    }

    public int calcularCostoTotal() throws SQLException {

        int total = 0;

        List<Envio> envios = envioDAO.listar();

        for (Envio envio : envios) {

            int cantidad = 0;

            for (Envio e : envios) {
                if (e.getRemitente().getRut().equals(
                        envio.getRemitente().getRut())) {
                    cantidad++;
                }
            }

            total += calcularCosto(envio, cantidad);
        }

        return total;
    }

    public int calcularPesoTotal() throws SQLException {

        int pesoTotal = 0;

        for (Envio envio : envioDAO.listar()) {

            if (!"Entregado".equals(envio.getEstado())
                    && envio instanceof Pesable) {

                Pesable pesable = (Pesable) envio;

                pesoTotal += pesable.getPeso();
            }
        }

        return pesoTotal;
    }
}
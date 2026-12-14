package org.example.modelo;

public class Sobre extends Envio {

    private int cantidadHojas;
    private String servicio;

    public Sobre(String codigo, String descripcion, String destinatario, String ciudad, String zona, Remitente remitente, int cantidadHojas, String servicio) {
        super(codigo, descripcion, destinatario, ciudad, zona, remitente);
        if (!codigo.startsWith("SB-")) {
            throw new IllegalArgumentException(
                    "El código de un sobre debe comenzar con SB-");
        }
        setCantidadHojas(cantidadHojas);
        setServicio(servicio);
    }

    public int getCantidadHojas() {
        return cantidadHojas;
    }

    public void setCantidadHojas(int cantidadHojas) {
        if (cantidadHojas < 1 || cantidadHojas > 100) {
            throw new IllegalArgumentException(
                    "La cantidad de hojas debe estar entre 1 y 100");
        }
        this.cantidadHojas = cantidadHojas;
    }

    public String getServicio() {
        return servicio;
    }

    public void setServicio(String servicio) {
        if (!"Normal".equals(servicio) &&
                !"Certificado".equals(servicio)) {
            throw new IllegalArgumentException(
                    "El servicio debe ser Normal o Certificado");
        }
        this.servicio = servicio;
    }

    @Override
    public int calcularCostoBase() {
        int costo = 3000;

        if ("Certificado".equals(servicio)) {
            costo += 2000;
        }

        if (cantidadHojas > 50) {
            costo += 1000;
        }

        return costo;
    }
}
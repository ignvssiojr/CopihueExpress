package org.example.modelo;

public class Carga extends Envio implements Pesable {

    private int peso;
    private int cantidadBultos;

    public Carga(String codigo, String descripcion,
                 String destinatario, String ciudad,
                 String zona, Remitente remitente,
                 int peso, int cantidadBultos) {

        super(codigo, descripcion, destinatario, ciudad, zona, remitente);

        if (!codigo.startsWith("CG-")) {
            throw new IllegalArgumentException(
                    "El código de una carga debe comenzar con CG-");
        }

        setPeso(peso);
        setCantidadBultos(cantidadBultos);
    }
    @Override
    public int getPeso() {
        return peso;
    }
    public void setPeso(int peso) {
        if (peso < 31 || peso > 1000) {
            throw new IllegalArgumentException(
                    "El peso debe estar entre 31 y 1000 kilos");
        }
        this.peso = peso;
    }
    public int getCantidadBultos() {
        return cantidadBultos;
    }
    public void setCantidadBultos(int cantidadBultos) {
        if (cantidadBultos < 1 || cantidadBultos > 10) {
            throw new IllegalArgumentException(
                    "La cantidad de bultos debe estar entre 1 y 10");
        }
        this.cantidadBultos = cantidadBultos;
    }
    @Override
    public int calcularCostoBase() {
        int costo = 20000 + (300 * peso) + (4000 * cantidadBultos);
        return costo;
    }
}
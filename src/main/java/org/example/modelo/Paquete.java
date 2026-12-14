package org.example.modelo;

public class Paquete extends Envio implements Pesable {

    private int peso;
    private String tamanio;

    public Paquete(String codigo, String descripcion,
                   String destinatario, String ciudad,
                   String zona, Remitente remitente,
                   int peso, String tamanio) {

        super(codigo, descripcion, destinatario, ciudad, zona, remitente);

        if (!codigo.startsWith("PQ-")) {
            throw new IllegalArgumentException(
                    "El código de un paquete debe comenzar con PQ-");
        }

        setPeso(peso);
        setTamanio(tamanio);
    }
    @Override
    public int getPeso() {
        return peso;
    }
    public void setPeso(int peso) {
        if (peso < 1 || peso > 30) {
            throw new IllegalArgumentException(
                    "El peso debe estar entre 1 y 30 kilos");
        }
        this.peso = peso;
    }
    public String getTamanio() {
        return tamanio;
    }
    public void setTamanio(String tamanio) {
        if (!"Pequeño".equals(tamanio) &&
                !"Mediano".equals(tamanio) &&
                !"Grande".equals(tamanio)) {

            throw new IllegalArgumentException(
                    "El tamaño debe ser Pequeño, Mediano o Grande");
        }
        this.tamanio = tamanio;
    }
    @Override
    public int calcularCostoBase() {
        int costo = 4500 + (600 * peso);

        if ("Mediano".equals(tamanio)) {
            costo += 1500;
        } else if ("Grande".equals(tamanio)) {
            costo += 3000;
        }

        return costo;
    }
}

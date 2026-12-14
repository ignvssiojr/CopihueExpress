
package org.example.modelo;

public abstract class Envio {

    private String codigo;
    private String descripcion;
    private String destinatario;
    private String ciudad;
    private String zona;
    private String estado;
    private Remitente remitente;

    public Envio(String codigo, String descripcion,
                 String destinatario, String ciudad,
                 String zona, Remitente remitente) {

        setCodigo(codigo);
        setDescripcion(descripcion);
        setDestinatario(destinatario);
        setCiudad(ciudad);
        setZona(zona);
        setRemitente(remitente);
        this.estado = "Admitido";
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("(SB|PQ|CG)-[0-9]{6}")) {
            throw new IllegalArgumentException(
                    "El código de seguimiento no es válido");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()
                || descripcion.length() > 60) {
            throw new IllegalArgumentException(
                    "La descripción debe tener entre 1 y 60 caracteres");
        }
        this.descripcion = descripcion;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El destinatario no puede estar vacío");
        }
        this.destinatario = destinatario;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        if (ciudad == null || ciudad.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La ciudad no puede estar vacía");
        }
        this.ciudad = ciudad;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        if (!"Local".equals(zona) &&
                !"Regional".equals(zona) &&
                !"Nacional".equals(zona)) {

            throw new IllegalArgumentException(
                    "La zona no es válida");
        }
        this.zona = zona;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {

        if ("Entregado".equals(this.estado)) {
            throw new IllegalArgumentException(
                    "Un envío entregado no puede modificarse");
        }

        if (this.estado.equals(estado)) {
            return;
        }

        if (this.estado.equals("Admitido") && "En bodega".equals(estado)) {
            this.estado = estado;

        } else if (this.estado.equals("En bodega") && "En ruta".equals(estado)) {
            this.estado = estado;

        } else if (this.estado.equals("En ruta") && "Entregado".equals(estado)) {
            this.estado = estado;

        } else {
            throw new IllegalArgumentException(
                    "El cambio de estado no está permitido");
        }
    }

    public Remitente getRemitente() {
        return remitente;
    }

    private void setRemitente(Remitente remitente) {
        if (remitente == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar un remitente");
        }
        this.remitente = remitente;
    }

    public abstract int calcularCostoBase();

    public double calcularFactorZona() {
        switch (zona) {
            case "Local":
                return 1.0;

            case "Regional":
                return 1.2;

            case "Nacional":
                return 1.5;

            default:
                throw new IllegalArgumentException(
                        "Zona no válida");
        }
    }

    public int calcularCosto() {
        return (int) Math.round(calcularCostoBase() * calcularFactorZona());
    }

    @Override
    public String toString() {
        return codigo + " - " + descripcion;
    }
}

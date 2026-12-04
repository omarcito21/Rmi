package org.example.rmi.lib;

import java.io.Serial;
import java.io.Serializable;

/** Datos de entrada y resultado intercambiados por el cliente y el servidor. */
public class DatosIMC implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final double pesoKg;
    private final double alturaMetros;
    private double indice;
    private String categoria;

    public DatosIMC(double pesoKg, double alturaMetros) {
        this.pesoKg = pesoKg;
        this.alturaMetros = alturaMetros;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public double getAlturaMetros() {
        return alturaMetros;
    }

    public double getIndice() {
        return indice;
    }

    public void setIndice(double indice) {
        this.indice = indice;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}

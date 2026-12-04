package org.example.servidor;

import org.example.rmi.lib.DatosIMC;
import org.example.rmi.lib.IRemotaCalculoIMC;

/** Lógica de negocio ejecutada en el servidor. */
public class CalculoRmiIMCImplem implements IRemotaCalculoIMC {

    @Override
    public DatosIMC calcularIMC(DatosIMC datos) {
        if (datos == null) {
            throw new IllegalArgumentException("No se recibieron los datos para calcular el IMC.");
        }

        double peso = datos.getPesoKg();
        double altura = datos.getAlturaMetros();
        if (!Double.isFinite(peso) || peso <= 0) {
            throw new IllegalArgumentException("El peso debe ser un número finito mayor que cero.");
        }
        if (!Double.isFinite(altura) || altura <= 0) {
            throw new IllegalArgumentException("La altura debe ser un número finito mayor que cero.");
        }

        double indice = peso / (altura * altura);
        datos.setIndice(indice);
        datos.setCategoria(clasificar(indice));

        System.out.printf("Solicitud IMC: %.2f kg, %.2f m -> %.2f (%s)%n",
                peso, altura, indice, datos.getCategoria());
        return datos;
    }

    static String clasificar(double indice) {
        if (indice < 18.5) {
            return "Bajo peso";
        }
        if (indice < 25.0) {
            return "Peso normal";
        }
        if (indice < 30.0) {
            return "Sobrepeso";
        }
        return "Obesidad";
    }
}

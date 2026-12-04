package org.example.servidor;

import org.example.rmi.lib.DatosIMC;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class CalculoRmiIMCImplemTest {

    private final CalculoRmiIMCImplem servicio = new CalculoRmiIMCImplem();

    @Test
    public void calculaIndiceYClasificaPesoNormal() {
        DatosIMC resultado = servicio.calcularIMC(new DatosIMC(68.0, 1.70));

        assertEquals(68.0 / (1.70 * 1.70), resultado.getIndice(), 0.000001);
        assertEquals("Peso normal", resultado.getCategoria());
    }

    @Test
    public void clasificaLosLimitesDeCadaRango() {
        assertEquals("Bajo peso", CalculoRmiIMCImplem.clasificar(18.49));
        assertEquals("Peso normal", CalculoRmiIMCImplem.clasificar(18.5));
        assertEquals("Sobrepeso", CalculoRmiIMCImplem.clasificar(25.0));
        assertEquals("Obesidad", CalculoRmiIMCImplem.clasificar(30.0));
    }

    @Test
    public void rechazaDatosNulos() {
        assertThrows(IllegalArgumentException.class, () -> servicio.calcularIMC(null));
    }

    @Test
    public void rechazaPesoNoPositivoONoFinito() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.calcularIMC(new DatosIMC(0, 1.70)));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.calcularIMC(new DatosIMC(Double.NaN, 1.70)));
    }

    @Test
    public void rechazaAlturaNoPositivaONoFinita() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.calcularIMC(new DatosIMC(68, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.calcularIMC(new DatosIMC(68, Double.POSITIVE_INFINITY)));
    }
}

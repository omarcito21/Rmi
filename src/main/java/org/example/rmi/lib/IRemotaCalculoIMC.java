package org.example.rmi.lib;

/** Contrato compartido para calcular el IMC de forma remota. */
public interface IRemotaCalculoIMC {

    DatosIMC calcularIMC(DatosIMC datos);
}

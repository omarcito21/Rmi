package org.example.servidor;

import net.sf.lipermi.handler.CallHandler;
import net.sf.lipermi.net.Server;
import org.example.rmi.lib.IRemotaCalculoIMC;

/** Inicia el servidor remoto de cálculo de IMC. */
public class Servidor {

    public static final int PUERTO_PREDETERMINADO = 9007;

    private Servidor() {
    }

    public static void main(String[] args) {
        int puerto;
        try {
            puerto = args.length == 0 ? PUERTO_PREDETERMINADO : Integer.parseInt(args[0]);
            if (puerto < 1 || puerto > 65_535) {
                throw new NumberFormatException("El puerto está fuera de rango.");
            }
        } catch (NumberFormatException e) {
            System.err.println("Uso: Servidor [puerto entre 1 y 65535]");
            return;
        }

        try {
            CallHandler manejador = new CallHandler();
            manejador.registerGlobal(IRemotaCalculoIMC.class, new CalculoRmiIMCImplem());

            Server servidor = new Server();
            servidor.bind(puerto, manejador);

            System.out.printf("Servidor de cálculo de IMC iniciado en el puerto %d.%n", puerto);
            System.out.println("Esperando solicitudes de clientes...");
        } catch (Exception e) {
            System.err.printf("No se pudo iniciar el servidor en el puerto %d: %s%n",
                    puerto, e.getMessage());
            e.printStackTrace(System.err);
        }
    }
}

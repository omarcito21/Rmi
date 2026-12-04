package org.example.cliente;

import javax.swing.SwingUtilities;

/** Inicia la interfaz gráfica cliente del servicio IMC. */
public final class IMCCliente {

    private IMCCliente() {
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int puerto;
        try {
            puerto = args.length > 1 ? Integer.parseInt(args[1]) : 9007;
            if (puerto < 1 || puerto > 65_535) {
                throw new NumberFormatException("Puerto fuera de rango");
            }
        } catch (NumberFormatException e) {
            System.err.println("Uso: IMCCliente [host] [puerto entre 1 y 65535]");
            return;
        }

        SwingUtilities.invokeLater(() -> new VentanaPrincipal(host, puerto).setVisible(true));
    }
}

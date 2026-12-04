package org.example.cliente;

import net.sf.lipermi.handler.CallHandler;
import net.sf.lipermi.net.Client;
import org.example.rmi.lib.DatosIMC;
import org.example.rmi.lib.IRemotaCalculoIMC;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

/** Ventana cliente para enviar peso y altura al servidor remoto. */
public class VentanaPrincipal extends JFrame {

    private final String host;
    private final int puerto;
    private final JTextField txtPeso = new JTextField();
    private final JTextField txtAltura = new JTextField();
    private final JLabel lblIndice = new JLabel("—");
    private final JLabel lblCategoria = new JLabel("—");
    private final JButton btnCalcular = new JButton("CALCULAR IMC");

    public VentanaPrincipal(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;
        setTitle("Calculadora de IMC - Cliente RMI");
        setSize(480, 330);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        crearInterfaz();
    }

    private void crearInterfaz() {
        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel titulo = new JLabel("CÁLCULO DEL ÍNDICE DE MASA CORPORAL", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        principal.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 10, 12));
        formulario.add(new JLabel("Peso (kg):"));
        formulario.add(txtPeso);
        formulario.add(new JLabel("Altura (m):"));
        formulario.add(txtAltura);
        formulario.add(btnCalcular);

        JButton btnLimpiar = new JButton("LIMPIAR");
        formulario.add(btnLimpiar);
        formulario.add(new JLabel("Índice calculado:"));
        lblIndice.setFont(new Font("Arial", Font.BOLD, 16));
        formulario.add(lblIndice);
        formulario.add(new JLabel("Clasificación general:"));
        lblCategoria.setFont(new Font("Arial", Font.BOLD, 16));
        formulario.add(lblCategoria);
        principal.add(formulario, BorderLayout.CENTER);

        JLabel nota = new JLabel("Orientativo para adultos; no sustituye una valoración médica.",
                SwingConstants.CENTER);
        nota.setFont(new Font("Arial", Font.PLAIN, 11));
        principal.add(nota, BorderLayout.SOUTH);

        btnCalcular.addActionListener(e -> calcular());
        btnLimpiar.addActionListener(e -> limpiar());
        add(principal);
    }

    private void calcular() {
        final double peso;
        final double altura;
        try {
            peso = leerNumero(txtPeso.getText());
            altura = leerNumero(txtAltura.getText());
            if (!Double.isFinite(peso) || peso <= 0) {
                throw new IllegalArgumentException("El peso debe ser mayor que cero.");
            }
            if (!Double.isFinite(altura) || altura <= 0) {
                throw new IllegalArgumentException("La altura debe ser mayor que cero.");
            }
        } catch (NumberFormatException e) {
            mostrarError("Ingrese valores numéricos válidos. Puede usar coma o punto decimal.", "Datos incorrectos");
            return;
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage(), "Validación");
            return;
        }

        btnCalcular.setEnabled(false);
        btnCalcular.setText("CALCULANDO...");
        new SwingWorker<DatosIMC, Void>() {
            @Override
            protected DatosIMC doInBackground() throws Exception {
                CallHandler manejador = new CallHandler();
                Client cliente = new Client(host, puerto, manejador);
                try {
                    IRemotaCalculoIMC remoto = (IRemotaCalculoIMC)
                            cliente.getGlobal(IRemotaCalculoIMC.class);
                    return remoto.calcularIMC(new DatosIMC(peso, altura));
                } finally {
                    try {
                        cliente.close();
                    } catch (IOException e) {
                        System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
                    }
                }
            }

            @Override
            protected void done() {
                btnCalcular.setEnabled(true);
                btnCalcular.setText("CALCULAR IMC");
                try {
                    DatosIMC resultado = get();
                    NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"));
                    formato.setMinimumFractionDigits(2);
                    formato.setMaximumFractionDigits(2);
                    lblIndice.setText(formato.format(resultado.getIndice()));
                    lblCategoria.setText(resultado.getCategoria());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    mostrarError("La solicitud fue interrumpida.", "Error");
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    mostrarError("No se pudo calcular el IMC. Verifique que el servidor esté activo en "
                            + host + ":" + puerto + ".\nDetalle: "
                            + (causa == null ? e.getMessage() : causa.getMessage()), "Error de conexión");
                }
            }
        }.execute();
    }

    private static double leerNumero(String valor) {
        return Double.parseDouble(valor.trim().replace(',', '.'));
    }

    private void limpiar() {
        txtPeso.setText("");
        txtAltura.setText("");
        lblIndice.setText("—");
        lblCategoria.setText("—");
        txtPeso.requestFocusInWindow();
    }

    private void mostrarError(String mensaje, String titulo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }
}

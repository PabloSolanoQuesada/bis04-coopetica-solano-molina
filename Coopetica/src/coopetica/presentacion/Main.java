/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package coopetica.presentacion;

import coopetica.logica.GestionAsociados;
import coopetica.logica.GestionAportes;
import coopetica.logica.GestionCuentas;
import coopetica.logica.GestionPrestamos;
import coopetica.logica.GestionReportes;
import coopetica.logica.GestionSucursales;
import coopetica.logica.GestorPersistencia;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;

/**
 * Clase principal del sistema CoopeTica R.L.
 */
public class Main {

    /**
     * Inicia la aplicacion.
     *
     * @param args Argumentos de ejecucion.
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            GestionSucursales gestionSucursales = new GestionSucursales();
            GestionAsociados gestionAsociados = new GestionAsociados();
            GestionAportes gestionAportes = new GestionAportes();
            GestionCuentas gestionCuentas = new GestionCuentas();
            GestionPrestamos gestionPrestamos = new GestionPrestamos();

            GestorPersistencia persistencia = GestorPersistencia.getInstance();
            try {
                persistencia.cargarTodo(
                        gestionSucursales,
                        gestionAsociados,
                        gestionAportes,
                        gestionCuentas,
                        gestionPrestamos);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "No se pudieron cargar los datos previos: " + ex.getMessage(),
                        "Persistencia", JOptionPane.WARNING_MESSAGE);
            }

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    persistencia.guardarTodo(
                            gestionSucursales,
                            gestionAsociados,
                            gestionAportes,
                            gestionCuentas,
                            gestionPrestamos);
                } catch (IOException ex) {
                    System.err.println("Error al guardar datos al cerrar: " + ex.getMessage());
                }
            }));

            GestionReportes gestionReportes = new GestionReportes(
                    gestionAsociados,
                    gestionAportes,
                    gestionPrestamos);

            VentanaSucursales ventanaSucursales =
                    new VentanaSucursales(gestionSucursales);

            VentanaAsociados ventanaAsociados =
                    new VentanaAsociados(gestionAsociados, gestionSucursales);

            VentanaAportes ventanaAportes =
                    new VentanaAportes(gestionAportes, gestionAsociados);

            VentanaCuentas ventanaCuentas =
                    new VentanaCuentas(gestionCuentas, gestionAsociados);

            VentanaPrestamos ventanaPrestamos =
                    new VentanaPrestamos(gestionPrestamos, gestionAsociados);

            VentanaReportes ventanaReportes =
                    new VentanaReportes(gestionReportes);

            JFrame ventanaPrincipal = new JFrame("CoopeTica R.L. - Menú principal");

            ventanaPrincipal.setSize(500, 400);
            ventanaPrincipal.setLocationRelativeTo(null);
            ventanaPrincipal.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

            JButton btnSucursales = new JButton("Sucursales");
            JButton btnAsociados = new JButton("Asociados");
            JButton btnAportes = new JButton("Aportes");
            JButton btnCuentas = new JButton("Cuentas");
            JButton btnPrestamos = new JButton("Préstamos");
            JButton btnReportes = new JButton("Reportes");

            panel.add(btnSucursales);
            panel.add(btnAsociados);
            panel.add(btnAportes);
            panel.add(btnCuentas);
            panel.add(btnPrestamos);
            panel.add(btnReportes);

            btnSucursales.addActionListener(e -> ventanaSucursales.setVisible(true));
            btnAsociados.addActionListener(e -> ventanaAsociados.setVisible(true));
            btnAportes.addActionListener(e -> ventanaAportes.setVisible(true));
            btnCuentas.addActionListener(e -> ventanaCuentas.setVisible(true));
            btnPrestamos.addActionListener(e -> ventanaPrestamos.setVisible(true));
            btnReportes.addActionListener(e -> ventanaReportes.setVisible(true));

            ventanaPrincipal.add(panel);
            ventanaPrincipal.setVisible(true);
        });
    }
}
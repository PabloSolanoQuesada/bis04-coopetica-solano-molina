/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.presentacion;

import coopetica.logica.GestionReportes;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Ventana para generar, consultar y guardar los reportes
 * del sistema CoopeTica R.L.
 * @author Pablo Solano
 */
public class VentanaReportes extends JFrame {

    private final GestionReportes gestionReportes;
    private final JTextArea areaReporte;

    /**
     * Inicializa la ventana de reportes.
     *
     * @param gestionReportes Gestor que genera los reportes.
     */
    public VentanaReportes(GestionReportes gestionReportes) {

        if (gestionReportes == null) {
            throw new IllegalArgumentException(
                    "Debe proporcionar un gestor de reportes.");
        }

        this.gestionReportes = gestionReportes;

        setTitle("CoopeTica R.L. - Reportes");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelBotones = new JPanel(new FlowLayout());

        JButton btnAsociados = new JButton(
                "Asociados por sucursal");

        JButton btnPrestamos = new JButton(
                "Prestamos activos");

        JButton btnGuardar = new JButton(
                "Guardar reporte");

        panelBotones.add(btnAsociados);
        panelBotones.add(btnPrestamos);
        panelBotones.add(btnGuardar);

        add(panelBotones, BorderLayout.NORTH);

        areaReporte = new JTextArea();
        areaReporte.setEditable(false);
        areaReporte.setLineWrap(true);

        JScrollPane scroll = new JScrollPane(areaReporte);
        add(scroll, BorderLayout.CENTER);

        btnAsociados.addActionListener(e ->
                mostrarReporteAsociados());

        btnPrestamos.addActionListener(e ->
                mostrarReportePrestamos());

        btnGuardar.addActionListener(e ->
                guardarReporte());
    }

    /**
     * Muestra el reporte de asociados por sucursal.
     */
    private void mostrarReporteAsociados() {

        areaReporte.setText(
                gestionReportes.reporteAsociadosPorSucursal());
    }

    /**
     * Muestra el reporte de prestamos activos.
     */
    private void mostrarReportePrestamos() {

        areaReporte.setText(
                gestionReportes.reportePrestamosActivos());
    }

    /**
     * Guarda el reporte mostrado en un archivo de texto.
     */
    private void guardarReporte() {

        if (areaReporte.getText().isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Primero debe generar un reporte.");

            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte");

        selector.setFileFilter(
                new FileNameExtensionFilter(
                        "Archivos de texto (*.txt)", "txt"));

        int resultado = selector.showSaveDialog(this);

        if (resultado != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();

        if (!archivo.getName().toLowerCase().endsWith(".txt")) {

            archivo = new File(
                    archivo.getParentFile(),
                    archivo.getName() + ".txt");
        }

        if (archivo.exists()) {

            int confirmar = JOptionPane.showConfirmDialog(
                    this,
                    "El archivo ya existe. ¿Desea reemplazarlo?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);

            if (confirmar != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (BufferedWriter escritor =
                new BufferedWriter(new FileWriter(archivo))) {

            escritor.write(areaReporte.getText());

            JOptionPane.showMessageDialog(
                    this,
                    "Reporte guardado correctamente.");

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al guardar el reporte: "
                            + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}



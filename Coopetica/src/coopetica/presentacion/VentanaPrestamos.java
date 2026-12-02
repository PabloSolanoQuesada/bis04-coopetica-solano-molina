/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.presentacion;

import coopetica.logica.GestionAsociados;
import coopetica.logica.GestionPrestamos;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstrategiaInteres;
import coopetica.modelo.InteresPorPlazo;
import coopetica.modelo.InteresTasaFija;
import coopetica.modelo.Prestamo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Interfaz grafica para solicitud de prestamos, pago de cuotas y anulacion.
 *
 * @author Gabriel Molina
 */
public class VentanaPrestamos extends JFrame {

    private final GestionPrestamos gestionPrestamos;
    private final GestionAsociados gestionAsociados;

    private JComboBox<Asociado> cmbAsociados;
    private JTextField txtCodigoPrestamo;
    private JTextField txtMonto;
    private JTextField txtPlazo;
    private JComboBox<String> cmbEstrategia;
    private JTextField txtTasaFija;

    private JTextField txtCodigoConsulta;
    private JTextField txtNumeroCuota;
    private JTextArea areaDetalle;
    
    /**
    * Construye la ventana de gestion de prestamos y cuotas.
    *
    * @param gestionPrestamos Gestor de prestamos de la cooperativa.
    * @param gestionAsociados Gestor de asociados registrados.
    */

    public VentanaPrestamos(GestionPrestamos gestionPrestamos, GestionAsociados gestionAsociados) {
        this.gestionPrestamos = gestionPrestamos;
        this.gestionAsociados = gestionAsociados;

        setTitle("CoopeTica R.L. - Gestion de Prestamos y Cuotas");
        setSize(760, 560);
        setLocation(160, 160);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        inicializarComponentes();
        cargarAsociados();
        mostrarTodosLosPrestamos();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));

        // Panel superior: Solicitud de prestamo
        JPanel panelSolicitud = new JPanel(new GridLayout(7, 2, 8, 6));
        panelSolicitud.setBorder(BorderFactory.createTitledBorder("Solicitar Nuevo Prestamo"));

        cmbAsociados = new JComboBox<>();
        txtCodigoPrestamo = new JTextField();
        txtMonto = new JTextField();
        txtPlazo = new JTextField();
        cmbEstrategia = new JComboBox<>(new String[]{"Tasa Fija Anual", "Escalonada por Plazo"});
        txtTasaFija = new JTextField("0.12");

        cmbEstrategia.addActionListener(e -> {
            boolean esFija = cmbEstrategia.getSelectedIndex() == 0;
            txtTasaFija.setEnabled(esFija);
        });

        JButton btnRefrescar = new JButton("Actualizar Asociados");
        btnRefrescar.addActionListener(e -> cargarAsociados());

        JButton btnSolicitar = new JButton("Aprobar Prestamo");
        btnSolicitar.addActionListener(e -> solicitarPrestamo());

        panelSolicitud.add(new JLabel("Asociado:"));
        panelSolicitud.add(cmbAsociados);
        panelSolicitud.add(new JLabel("Codigo Prestamo:"));
        panelSolicitud.add(txtCodigoPrestamo);
        panelSolicitud.add(new JLabel("Monto Principal:"));
        panelSolicitud.add(txtMonto);
        panelSolicitud.add(new JLabel("Plazo (meses):"));
        panelSolicitud.add(txtPlazo);
        panelSolicitud.add(new JLabel("Estrategia de Interes:"));
        panelSolicitud.add(cmbEstrategia);
        panelSolicitud.add(new JLabel("Tasa Fija (ej. 0.12 = 12%):"));
        panelSolicitud.add(txtTasaFija);
        panelSolicitud.add(btnRefrescar);
        panelSolicitud.add(btnSolicitar);

        // Panel medio: Gestion de cuotas y anulacion
        JPanel panelCuotas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelCuotas.setBorder(BorderFactory.createTitledBorder("Cuotas y Estado del Prestamo"));

        txtCodigoConsulta = new JTextField(8);
        txtNumeroCuota = new JTextField(4);

        JButton btnVerCuotas = new JButton("Ver Cuotas");
        JButton btnPagarCuota = new JButton("Pagar Cuota");
        JButton btnAnular = new JButton("Anular Prestamo");
        JButton btnVerTodos = new JButton("Listar Todos");

        btnVerCuotas.addActionListener(e -> verCuotasPrestamo());
        btnPagarCuota.addActionListener(e -> pagarCuota());
        btnAnular.addActionListener(e -> anularPrestamo());
        btnVerTodos.addActionListener(e -> mostrarTodosLosPrestamos());

        panelCuotas.add(new JLabel("Cod. Prestamo:"));
        panelCuotas.add(txtCodigoConsulta);
        panelCuotas.add(btnVerCuotas);
        panelCuotas.add(new JLabel("N° Cuota:"));
        panelCuotas.add(txtNumeroCuota);
        panelCuotas.add(btnPagarCuota);
        panelCuotas.add(btnAnular);
        panelCuotas.add(btnVerTodos);

        JPanel panelNorte = new JPanel(new BorderLayout(5, 5));
        panelNorte.add(panelSolicitud, BorderLayout.CENTER);
        panelNorte.add(panelCuotas, BorderLayout.SOUTH);

        areaDetalle = new JTextArea();
        areaDetalle.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaDetalle);
        scroll.setBorder(BorderFactory.createTitledBorder("Detalle de Prestamos y Cuotas"));

        add(panelNorte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void cargarAsociados() {
        cmbAsociados.removeAllItems();
        for (Asociado a : gestionAsociados.listarAsociados()) {
            cmbAsociados.addItem(a);
        }
    }

    private void solicitarPrestamo() {
        try {
            Asociado asociado = (Asociado) cmbAsociados.getSelectedItem();
            if (asociado == null) {
                throw new IllegalArgumentException("Debe seleccionar un asociado.");
            }
            String codigo = txtCodigoPrestamo.getText();
            double monto = Double.parseDouble(txtMonto.getText().trim());
            int plazo = Integer.parseInt(txtPlazo.getText().trim());

            EstrategiaInteres estrategia;
            if (cmbEstrategia.getSelectedIndex() == 0) {
                double tasa = Double.parseDouble(txtTasaFija.getText().trim());
                estrategia = new InteresTasaFija(tasa);
            } else {
                estrategia = new InteresPorPlazo();
            }

            Prestamo creado = gestionPrestamos.solicitarPrestamo(codigo, asociado, monto, plazo, estrategia);
            txtCodigoPrestamo.setText("");
            txtMonto.setText("");
            txtPlazo.setText("");
            txtCodigoConsulta.setText(creado.getCodigoPrestamo());
            verCuotasPrestamo();
            JOptionPane.showMessageDialog(this, "Prestamo aprobado y cuotas generadas.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Revise los valores numericos ingresados.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void verCuotasPrestamo() {
        String codigo = txtCodigoConsulta.getText();
        Prestamo p = gestionPrestamos.buscarPrestamo(codigo);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No se encontro el prestamo: " + codigo, "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(p.toString()).append("\n");
        sb.append("Estrategia: ").append(p.getEstrategiaInteres().getNombreEstrategia()).append("\n");
        sb.append("------------------------------------------------------------\n");
        for (Cuota c : p.getCuotas()) {
            sb.append(c.toString()).append("\n");
        }
        areaDetalle.setText(sb.toString());
    }

    private void pagarCuota() {
        try {
            String codigo = txtCodigoConsulta.getText();
            int numCuota = Integer.parseInt(txtNumeroCuota.getText().trim());
            gestionPrestamos.pagarCuota(codigo, numCuota);
            txtNumeroCuota.setText("");
            verCuotasPrestamo();
            JOptionPane.showMessageDialog(this, "Cuota #" + numCuota + " pagada correctamente.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un numero de cuota valido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void anularPrestamo() {
        try {
            String codigo = txtCodigoConsulta.getText();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Desea anular el prestamo " + codigo + " y sus cuotas pendientes?",
                    "Confirmar anulacion", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                gestionPrestamos.anularPrestamo(codigo);
                verCuotasPrestamo();
                JOptionPane.showMessageDialog(this, "Prestamo anulado.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarTodosLosPrestamos() {
        StringBuilder sb = new StringBuilder();
        for (Prestamo p : gestionPrestamos.listarTodos()) {
            sb.append(p.toString()).append("\n");
        }
        areaDetalle.setText(sb.toString());
    }
}
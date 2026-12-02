/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.presentacion;

import coopetica.logica.GestionAsociados;
import coopetica.logica.GestionCuentas;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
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
 * Interfaz grafica para la apertura y operacion de cuentas de ahorro y corrientes.
 *
 * @author Gabriel Molina
 */
public class VentanaCuentas extends JFrame {

    private final GestionCuentas gestionCuentas;
    private final GestionAsociados gestionAsociados;

    private JComboBox<Asociado> cmbAsociados;
    private JComboBox<String> cmbTipoCuenta;
    private JTextField txtNumeroCuenta;
    private JTextField txtSaldoInicial;
    private JTextField txtParametroExtra;
    private JLabel lblParametroExtra;

    private JTextField txtCuentaOperacion;
    private JTextField txtMontoOperacion;
    private JTextArea areaListado;

    
    /**
    * Construye la ventana de gestion de cuentas y carga los datos iniciales.
    *
    * @param gestionCuentas Gestor de cuentas de la cooperativa.
    * @param gestionAsociados Gestor de asociados registrados.
    */
    
    public VentanaCuentas(GestionCuentas gestionCuentas, GestionAsociados gestionAsociados) {
        this.gestionCuentas = gestionCuentas;
        this.gestionAsociados = gestionAsociados;

        setTitle("CoopeTica R.L. - Gestion de Cuentas");
        setSize(720, 520);
        setLocation(120, 120);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        inicializarComponentes();
        cargarAsociados();
        actualizarListado();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));

        // Panel superior: Apertura de cuenta
        JPanel panelApertura = new JPanel(new GridLayout(6, 2, 8, 6));
        panelApertura.setBorder(BorderFactory.createTitledBorder("Apertura de Cuenta"));

        cmbAsociados = new JComboBox<>();
        cmbTipoCuenta = new JComboBox<>(new String[]{"AHORRO", "CORRIENTE"});
        txtNumeroCuenta = new JTextField();
        txtSaldoInicial = new JTextField();
        lblParametroExtra = new JLabel("Tasa interes mensual (ej. 0.01):");
        txtParametroExtra = new JTextField("0.01");

        cmbTipoCuenta.addActionListener(e -> {
            if ("AHORRO".equals(cmbTipoCuenta.getSelectedItem())) {
                lblParametroExtra.setText("Tasa interes mensual (ej. 0.01):");
                txtParametroExtra.setText("0.01");
            } else {
                lblParametroExtra.setText("Comision mantenimiento (ej. 1500):");
                txtParametroExtra.setText("1500");
            }
        });

        JButton btnRefrescarAsociados = new JButton("Actualizar Asociados");
        btnRefrescarAsociados.addActionListener(e -> cargarAsociados());

        JButton btnAbrirCuenta = new JButton("Abrir Cuenta");
        btnAbrirCuenta.addActionListener(e -> abrirCuenta());

        panelApertura.add(new JLabel("Asociado:"));
        panelApertura.add(cmbAsociados);
        panelApertura.add(new JLabel("Tipo de Cuenta:"));
        panelApertura.add(cmbTipoCuenta);
        panelApertura.add(new JLabel("Numero de Cuenta:"));
        panelApertura.add(txtNumeroCuenta);
        panelApertura.add(new JLabel("Saldo Inicial:"));
        panelApertura.add(txtSaldoInicial);
        panelApertura.add(lblParametroExtra);
        panelApertura.add(txtParametroExtra);
        panelApertura.add(btnRefrescarAsociados);
        panelApertura.add(btnAbrirCuenta);

        // Panel central: Depositos y Retiros
        JPanel panelOperaciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelOperaciones.setBorder(BorderFactory.createTitledBorder("Depositos y Retiros"));

        txtCuentaOperacion = new JTextField(10);
        txtMontoOperacion = new JTextField(10);
        JButton btnDepositar = new JButton("Depositar");
        JButton btnRetirar = new JButton("Retirar");

        btnDepositar.addActionListener(e -> ejecutarMovimiento(true));
        btnRetirar.addActionListener(e -> ejecutarMovimiento(false));

        panelOperaciones.add(new JLabel("N° Cuenta:"));
        panelOperaciones.add(txtCuentaOperacion);
        panelOperaciones.add(new JLabel("Monto:"));
        panelOperaciones.add(txtMontoOperacion);
        panelOperaciones.add(btnDepositar);
        panelOperaciones.add(btnRetirar);

        JPanel panelNorte = new JPanel(new BorderLayout(5, 5));
        panelNorte.add(panelApertura, BorderLayout.CENTER);
        panelNorte.add(panelOperaciones, BorderLayout.SOUTH);

        // Panel inferior: Listado de cuentas
        areaListado = new JTextArea();
        areaListado.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaListado);
        scroll.setBorder(BorderFactory.createTitledBorder("Cuentas Registradas"));

        add(panelNorte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void cargarAsociados() {
        cmbAsociados.removeAllItems();
        for (Asociado a : gestionAsociados.listarAsociados()) {
            cmbAsociados.addItem(a);
        }
    }

    private void abrirCuenta() {
        try {
            Asociado seleccionado = (Asociado) cmbAsociados.getSelectedItem();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Debe seleccionar un asociado.");
            }
            String numero = txtNumeroCuenta.getText();
            double saldo = Double.parseDouble(txtSaldoInicial.getText().trim());
            double extra = Double.parseDouble(txtParametroExtra.getText().trim());

            if ("AHORRO".equals(cmbTipoCuenta.getSelectedItem())) {
                gestionCuentas.abrirCuentaAhorro(numero, seleccionado, saldo, extra);
            } else {
                gestionCuentas.abrirCuentaCorriente(numero, seleccionado, saldo, extra);
            }

            txtNumeroCuenta.setText("");
            txtSaldoInicial.setText("");
            actualizarListado();
            JOptionPane.showMessageDialog(this, "Cuenta creada correctamente.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numericos validos.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ejecutarMovimiento(boolean esDeposito) {
        try {
            String numero = txtCuentaOperacion.getText();
            double monto = Double.parseDouble(txtMontoOperacion.getText().trim());

            if (esDeposito) {
                gestionCuentas.depositar(numero, monto);
                JOptionPane.showMessageDialog(this, "Deposito realizado con exito.");
            } else {
                gestionCuentas.retirar(numero, monto);
                JOptionPane.showMessageDialog(this, "Retiro realizado con exito.");
            }
            txtMontoOperacion.setText("");
            actualizarListado();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El monto debe ser un numero valido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarListado() {
        StringBuilder sb = new StringBuilder();
        for (Cuenta c : gestionCuentas.listarTodas()) {
            sb.append(c.toString()).append("\n");
        }
        areaListado.setText(sb.toString());
    }
}
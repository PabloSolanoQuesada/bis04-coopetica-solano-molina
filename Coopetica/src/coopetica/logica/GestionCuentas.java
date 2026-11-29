/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Administra las cuentas de ahorro y corrientes de los asociados de CoopeTica R.L.
 *
 * @author Gabriel Molina
 */
public class GestionCuentas {

    private final ArrayList<Cuenta> cuentas;

    /**
     * Inicializa la lista de cuentas de la cooperativa.
     */
    public GestionCuentas() {
        this.cuentas = new ArrayList<>();
    }

    /**
     * Abre una nueva cuenta de ahorro para un asociado y la vincula a su perfil.
     *
     * @param numeroCuenta Numero unico de la cuenta.
     * @param asociado Asociado titular.
     * @param saldoInicial Saldo inicial de apertura.
     * @param tasaInteresMensual Tasa de interes mensual (ej. 0.01 para 1%).
     * @return Cuenta de ahorro creada.
     */
    public CuentaAhorro abrirCuentaAhorro(String numeroCuenta, Asociado asociado,
            double saldoInicial, double tasaInteresMensual) {
        if (buscarCuenta(numeroCuenta) != null) {
            throw new IllegalArgumentException("Ya existe una cuenta con el numero: " + numeroCuenta);
        }
        CuentaAhorro nueva = new CuentaAhorro(numeroCuenta, asociado, saldoInicial, tasaInteresMensual);
        cuentas.add(nueva);
        asociado.agregarCuenta(nueva);
        return nueva;
    }

    /**
     * Abre una nueva cuenta corriente para un asociado y la vincula a su perfil.
     *
     * @param numeroCuenta Numero unico de la cuenta.
     * @param asociado Asociado titular.
     * @param saldoInicial Saldo inicial de apertura.
     * @param comisionMantenimiento Comision mensual por administracion.
     * @return Cuenta corriente creada.
     */
    public CuentaCorriente abrirCuentaCorriente(String numeroCuenta, Asociado asociado,
            double saldoInicial, double comisionMantenimiento) {
        if (buscarCuenta(numeroCuenta) != null) {
            throw new IllegalArgumentException("Ya existe una cuenta con el numero: " + numeroCuenta);
        }
        CuentaCorriente nueva = new CuentaCorriente(numeroCuenta, asociado, saldoInicial, comisionMantenimiento);
        cuentas.add(nueva);
        asociado.agregarCuenta(nueva);
        return nueva;
    }

    /**
     * Agrega una cuenta previamente cargada desde persistencia.
     *
     * @param cuenta Cuenta recuperada de archivo.
     */
    public void agregarCuentaExistente(Cuenta cuenta) {
        if (cuenta != null && buscarCuenta(cuenta.getNumeroCuenta()) == null) {
            cuentas.add(cuenta);
            cuenta.getAsociado().agregarCuenta(cuenta);
        }
    }

    /**
     * Busca una cuenta por su numero unico utilizando un Iterator.
     *
     * @param numeroCuenta Numero de cuenta a buscar.
     * @return La cuenta encontrada o null si no existe.
     */
    public Cuenta buscarCuenta(String numeroCuenta) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            return null;
        }
        String buscado = numeroCuenta.trim();
        Iterator<Cuenta> it = cuentas.iterator();
        while (it.hasNext()) {
            Cuenta actual = it.next();
            if (actual.getNumeroCuenta().equalsIgnoreCase(buscado)) {
                return actual;
            }
        }
        return null;
    }

    /**
     * Realiza un deposito en la cuenta indicada.
     *
     * @param numeroCuenta Numero de cuenta destino.
     * @param monto Monto positivo a depositar.
     */
    public void depositar(String numeroCuenta, double monto) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        if (cuenta == null) {
            throw new IllegalArgumentException("No se encontro la cuenta: " + numeroCuenta);
        }
        cuenta.depositar(monto);
    }

    /**
     * Realiza un retiro de la cuenta indicada.
     *
     * @param numeroCuenta Numero de cuenta origen.
     * @param monto Monto positivo a retirar.
     */
    public void retirar(String numeroCuenta, double monto) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        if (cuenta == null) {
            throw new IllegalArgumentException("No se encontro la cuenta: " + numeroCuenta);
        }
        cuenta.retirar(monto);
    }

    /**
     * Lista todas las cuentas pertenecientes a un asociado segun su cedula.
     *
     * @param cedula Cedula del asociado.
     * @return Lista de cuentas del asociado.
     */
    public ArrayList<Cuenta> listarCuentasPorAsociado(String cedula) {
        ArrayList<Cuenta> resultado = new ArrayList<>();
        if (cedula == null || cedula.isBlank()) {
            return resultado;
        }
        for (Cuenta cuenta : cuentas) {
            if (cuenta.getAsociado().getCedula().equals(cedula.trim())) {
                resultado.add(cuenta);
            }
        }
        return resultado;
    }

    /**
     * Devuelve una copia de todas las cuentas registradas.
     *
     * @return Lista completa de cuentas.
     */
    public ArrayList<Cuenta> listarTodas() {
        return new ArrayList<>(cuentas);
    }
}
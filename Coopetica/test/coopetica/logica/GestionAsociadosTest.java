/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import org.junit.Test;
import static org.junit.Assert.*;

public class GestionAsociadosTest {

    private Asociado crearAsociado() {
        Sucursal sucursal = new Sucursal("501", "San Jose");
        return new Asociado("123456789", "Pablo Solano", "A301", sucursal);
    }

    @Test
    public void pruebaCedulaDuplicada() {
        GestionAsociados gestion = new GestionAsociados();
        Sucursal sucursal = new Sucursal("501", "San Jose");

        gestion.registrarAsociado("123456789", "Pablo", "A301", sucursal);

        assertThrows(IllegalArgumentException.class, () -> {
            gestion.registrarAsociado("123456789", "Otro", "A302", sucursal);
        });
    }

    @Test
    public void pruebaDepositoNegativo() {
        GestionAportes gestion = new GestionAportes();
        Asociado asociado = crearAsociado();

        assertThrows(IllegalArgumentException.class, () -> {
            gestion.depositar(asociado, -5000);
        });
    }

    @Test
    public void pruebaRetiroAportesSinFondos() {
        GestionAportes gestion = new GestionAportes();
        Asociado asociado = crearAsociado();

        gestion.depositar(asociado, 10000);

        assertThrows(IllegalArgumentException.class, () -> {
            gestion.retirar(asociado, 20000);
        });
    }

    @Test
    public void pruebaRetiroCuentaSinFondos() {
        GestionCuentas gestion = new GestionCuentas();
        Asociado asociado = crearAsociado();

        gestion.abrirCuentaAhorro("1001", asociado, 50000, 0.01);

        assertThrows(IllegalArgumentException.class, () -> {
            gestion.retirar("1001", 60000);
        });
    }

    @Test
    public void pruebaSegundoPrestamoActivo() {
        GestionPrestamos gestion = new GestionPrestamos();
        Asociado asociado = crearAsociado();

        gestion.solicitarPrestamo(
            "PRE001", asociado, 120000, 12,
            new coopetica.modelo.InteresTasaFija(0.12)
        );

        assertThrows(IllegalStateException.class, () -> {
            gestion.solicitarPrestamo(
                "PRE002", asociado, 50000, 6,
                new coopetica.modelo.InteresTasaFija(0.12)
            );
        });
    }
}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.modelo.Aporte;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstrategiaInteres;
import coopetica.modelo.InteresPorPlazo;
import coopetica.modelo.InteresTasaFija;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Gestiona la lectura y escritura de todos los datos del sistema en archivos de texto plano.
 * Implementa el patron Singleton para garantizar un unico punto de acceso a los archivos.
 * Separador de campos utilizado: punto y coma (;).
 *
 * @author Gabriel Molina
 */
public class GestorPersistencia {

    private static GestorPersistencia instancia;

    private final File carpetaDatos;
    private final File archivoSucursales;
    private final File archivoAsociados;
    private final File archivoAportes;
    private final File archivoCuentas;
    private final File archivoPrestamos;
    private final File archivoCuotas;

    /**
     * Constructor privado (Singleton). Verifica y crea la carpeta de datos y los archivos
     * necesarios si aun no existen.
     */
    private GestorPersistencia() {
        File rutaRaizRepo = new File("../datos");
        if (rutaRaizRepo.exists() && rutaRaizRepo.isDirectory()) {
            this.carpetaDatos = rutaRaizRepo;
        } else {
            this.carpetaDatos = new File("datos");
        }

        this.archivoSucursales = new File(carpetaDatos, "sucursales.txt");
        this.archivoAsociados = new File(carpetaDatos, "asociados.txt");
        this.archivoAportes = new File(carpetaDatos, "aportes.txt");
        this.archivoCuentas = new File(carpetaDatos, "cuentas.txt");
        this.archivoPrestamos = new File(carpetaDatos, "prestamos.txt");
        this.archivoCuotas = new File(carpetaDatos, "cuotas.txt");

        inicializarArchivos();
    }

    /**
     * Devuelve la unica instancia del gestor de persistencia.
     *
     * @return Instancia unica de GestorPersistencia.
     */
    public static synchronized GestorPersistencia getInstance() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }

    /**
     * Verifica la existencia de la carpeta de datos y cada archivo .txt, creandolos si faltan.
     */
    private void inicializarArchivos() {
        try {
            if (!carpetaDatos.exists()) {
                carpetaDatos.mkdirs();
            }
            crearSiNoExiste(archivoSucursales);
            crearSiNoExiste(archivoAsociados);
            crearSiNoExiste(archivoAportes);
            crearSiNoExiste(archivoCuentas);
            crearSiNoExiste(archivoPrestamos);
            crearSiNoExiste(archivoCuotas);
        } catch (IOException ex) {
            System.err.println("Error al inicializar archivos de datos: " + ex.getMessage());
        }
    }

    private void crearSiNoExiste(File archivo) throws IOException {
        if (!archivo.exists()) {
            archivo.createNewFile();
        }
    }

    /**
     * Guarda toda la informacion del sistema en los archivos de texto correspondientes.
     *
     * @param gSucursales Gestor de sucursales.
     * @param gAsociados Gestor de asociados.
     * @param gAportes Gestor de aportes.
     * @param gCuentas Gestor de cuentas.
     * @param gPrestamos Gestor de prestamos.
     * @throws IOException Si ocurre un error de escritura en disco.
     */
    public void guardarTodo(GestionSucursales gSucursales, GestionAsociados gAsociados,
            GestionAportes gAportes, GestionCuentas gCuentas, GestionPrestamos gPrestamos) throws IOException {
        guardarSucursales(gSucursales);
        guardarAsociados(gAsociados);
        guardarAportes(gAportes);
        guardarCuentas(gCuentas);
        guardarPrestamosYCuotas(gPrestamos);
    }

    /**
     * Carga toda la informacion almacenada en los archivos de texto hacia los gestores en memoria.
     *
     * @param gSucursales Gestor de sucursales.
     * @param gAsociados Gestor de asociados.
     * @param gAportes Gestor de aportes.
     * @param gCuentas Gestor de cuentas.
     * @param gPrestamos Gestor de prestamos.
     * @throws IOException Si ocurre un error de lectura en disco.
     */
    public void cargarTodo(GestionSucursales gSucursales, GestionAsociados gAsociados,
            GestionAportes gAportes, GestionCuentas gCuentas, GestionPrestamos gPrestamos) throws IOException {
        cargarSucursales(gSucursales);
        cargarAsociados(gAsociados, gSucursales);
        cargarAportes(gAportes, gAsociados);
        cargarCuentas(gCuentas, gAsociados);
        cargarPrestamosYCuotas(gPrestamos, gAsociados);
    }

    private void guardarSucursales(GestionSucursales gSucursales) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoSucursales))) {
            for (Sucursal s : gSucursales.listarSucursales()) {
                bw.write(s.getCodigo() + ";" + s.getNombre());
                bw.newLine();
            }
        }
    }

    private void cargarSucursales(GestionSucursales gSucursales) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(archivoSucursales))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";");
                if (partes.length >= 2 && gSucursales.buscarSucursal(partes[0]) == null) {
                    gSucursales.registrarSucursal(partes[0], partes[1]);
                }
            }
        }
    }

    private void guardarAsociados(GestionAsociados gAsociados) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoAsociados))) {
            for (Asociado a : gAsociados.listarAsociados()) {
                bw.write(a.getCedula() + ";" + a.getNombre() + ";"
                        + a.getNumeroAsociado() + ";" + a.getSucursal().getCodigo());
                bw.newLine();
            }
        }
    }

    private void cargarAsociados(GestionAsociados gAsociados, GestionSucursales gSucursales) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(archivoAsociados))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";");
                if (partes.length >= 4) {
                    Sucursal sucursal = gSucursales.buscarSucursal(partes[3]);
                    if (sucursal != null && gAsociados.buscarPorCedula(partes[0]) == null) {
                        gAsociados.registrarAsociado(partes[0], partes[1], partes[2], sucursal);
                    }
                }
            }
        }
    }

    private void guardarAportes(GestionAportes gAportes) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoAportes))) {
            for (Aporte ap : gAportes.listarAportes()) {
                bw.write(ap.getAsociado().getCedula() + ";" + ap.getSaldo());
                bw.newLine();
            }
        }
    }

    private void cargarAportes(GestionAportes gAportes, GestionAsociados gAsociados) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(archivoAportes))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";");
                if (partes.length >= 2) {
                    try {
                        Asociado asociado = gAsociados.buscarPorCedula(partes[0]);
                        double saldo = Double.parseDouble(partes[1]);
                        if (asociado != null && gAportes.buscarPorCedula(partes[0]) == null) {
                            gAportes.obtenerAporte(asociado);
                            if (saldo > 0) {
                                gAportes.depositar(asociado, saldo);
                            }
                        }
                    } catch (NumberFormatException ex) {
                        System.err.println("Linea de aporte invalida ignorada: " + linea);
                    }
                }
            }
        }
    }

    private void guardarCuentas(GestionCuentas gCuentas) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoCuentas))) {
            for (Cuenta c : gCuentas.listarTodas()) {
                double parametroExtra = 0.0;
                if (c instanceof CuentaAhorro ahorro) {
                    parametroExtra = ahorro.getTasaInteresMensual();
                } else if (c instanceof CuentaCorriente corriente) {
                    parametroExtra = corriente.getComisionMantenimiento();
                }
                bw.write(c.getTipoCuenta() + ";" + c.getNumeroCuenta() + ";"
                        + c.getAsociado().getCedula() + ";" + c.getSaldo() + ";" + parametroExtra);
                bw.newLine();
            }
        }
    }

    private void cargarCuentas(GestionCuentas gCuentas, GestionAsociados gAsociados) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(archivoCuentas))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";");
                if (partes.length >= 5) {
                    try {
                        String tipo = partes[0];
                        String numeroCuenta = partes[1];
                        Asociado asociado = gAsociados.buscarPorCedula(partes[2]);
                        double saldo = Double.parseDouble(partes[3]);
                        double extra = Double.parseDouble(partes[4]);

                        if (asociado != null) {
                            Cuenta cuenta;
                            if ("AHORRO".equalsIgnoreCase(tipo)) {
                                cuenta = new CuentaAhorro(numeroCuenta, asociado, saldo, extra);
                            } else {
                                cuenta = new CuentaCorriente(numeroCuenta, asociado, saldo, extra);
                            }
                            gCuentas.agregarCuentaExistente(cuenta);
                        }
                    } catch (NumberFormatException ex) {
                        System.err.println("Linea de cuenta invalida ignorada: " + linea);
                    }
                }
            }
        }
    }

    private void guardarPrestamosYCuotas(GestionPrestamos gPrestamos) throws IOException {
        try (BufferedWriter bwPrestamos = new BufferedWriter(new FileWriter(archivoPrestamos));
             BufferedWriter bwCuotas = new BufferedWriter(new FileWriter(archivoCuotas))) {

            for (Prestamo p : gPrestamos.listarTodos()) {
                String tipoEstrategia = "PLAZO";
                double tasa = 0.0;
                if (p.getEstrategiaInteres() instanceof InteresTasaFija fija) {
                    tipoEstrategia = "FIJA";
                    tasa = fija.getTasaAnual();
                }

                bwPrestamos.write(p.getCodigoPrestamo() + ";" + p.getAsociado().getCedula() + ";"
                        + p.getMontoPrincipal() + ";" + p.getPlazoMeses() + ";"
                        + p.getFechaSolicitud() + ";" + tipoEstrategia + ";" + tasa + ";" + p.getEstado());
                bwPrestamos.newLine();

                for (Cuota cuota : p.getCuotas()) {
                    bwCuotas.write(p.getCodigoPrestamo() + ";" + cuota.getNumeroCuota() + ";"
                            + cuota.getMonto() + ";" + cuota.getFechaVencimiento() + ";" + cuota.getEstado());
                    bwCuotas.newLine();
                }
            }
        }
    }

    private void cargarPrestamosYCuotas(GestionPrestamos gPrestamos, GestionAsociados gAsociados) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(archivoPrestamos))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";");
                if (partes.length >= 8) {
                    try {
                        String codigo = partes[0];
                        Asociado asociado = gAsociados.buscarPorCedula(partes[1]);
                        double monto = Double.parseDouble(partes[2]);
                        int plazo = Integer.parseInt(partes[3]);
                        LocalDate fecha = LocalDate.parse(partes[4]);
                        String tipoEstrategia = partes[5];
                        double tasa = Double.parseDouble(partes[6]);
                        String estado = partes[7];

                        if (asociado != null) {
                            EstrategiaInteres estrategia = "FIJA".equalsIgnoreCase(tipoEstrategia)
                                    ? new InteresTasaFija(tasa)
                                    : new InteresPorPlazo();
                            Prestamo prestamo = new Prestamo(codigo, asociado, monto, plazo, fecha, estrategia);
                            prestamo.setEstado(estado);
                            prestamo.getCuotas().clear();
                            gPrestamos.agregarPrestamoExistente(prestamo);
                        }
                    } catch (Exception ex) {
                        System.err.println("Linea de prestamo invalida ignorada: " + linea);
                    }
                }
            }
        }

        try (BufferedReader brCuotas = new BufferedReader(new FileReader(archivoCuotas))) {
            String linea;
            while ((linea = brCuotas.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";");
                if (partes.length >= 5) {
                    try {
                        Prestamo prestamo = gPrestamos.buscarPrestamo(partes[0]);
                        if (prestamo != null) {
                            int numCuota = Integer.parseInt(partes[1]);
                            double monto = Double.parseDouble(partes[2]);
                            LocalDate vencimiento = LocalDate.parse(partes[3]);
                            String estado = partes[4];

                            Cuota cuota = new Cuota(numCuota, monto, vencimiento);
                            cuota.setEstado(estado);
                            prestamo.getCuotas().add(cuota);
                        }
                    } catch (Exception ex) {
                        System.err.println("Linea de cuota invalida ignorada: " + linea);
                    }
                }
            }
        }
    }
}
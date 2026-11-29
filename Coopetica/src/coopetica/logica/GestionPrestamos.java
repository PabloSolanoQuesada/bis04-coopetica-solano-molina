/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.modelo.Asociado;
import coopetica.modelo.EstrategiaInteres;
import coopetica.modelo.Prestamo;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Administra los prestamos y el pago de cuotas de CoopeTica R.L.
 * Garantiza la regla de negocio de maximo un prestamo activo por asociado.
 *
 * @author Gabriel Molina
 */
public class GestionPrestamos {

    private final ArrayList<Prestamo> prestamos;

    /**
     * Inicializa la lista de prestamos.
     */
    public GestionPrestamos() {
        this.prestamos = new ArrayList<>();
    }

    /**
     * Verifica si un asociado ya tiene un prestamo en estado ACTIVO.
     *
     * @param cedulaAsociado Cedula del asociado a consultar.
     * @return true si tiene un prestamo activo; false en caso contrario.
     */
    public boolean tienePrestamoActivo(String cedulaAsociado) {
        if (cedulaAsociado == null || cedulaAsociado.isBlank()) {
            return false;
        }
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getAsociado().getCedula().equals(cedulaAsociado.trim())
                    && Prestamo.ESTADO_ACTIVO.equals(prestamo.getEstado())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Registra un nuevo prestamo validando codigo unico y multiplicidad de un prestamo activo.
     *
     * @param codigoPrestamo Codigo unico del prestamo.
     * @param asociado Asociado solicitante.
     * @param montoPrincipal Monto solicitado.
     * @param plazoMeses Plazo en meses.
     * @param estrategia Estrategia de calculo de interes seleccionada.
     * @return El prestamo aprobado con sus cuotas generadas.
     */
    public Prestamo solicitarPrestamo(String codigoPrestamo, Asociado asociado,
            double montoPrincipal, int plazoMeses, EstrategiaInteres estrategia) {
        if (buscarPrestamo(codigoPrestamo) != null) {
            throw new IllegalArgumentException("Ya existe un prestamo con el codigo: " + codigoPrestamo);
        }
        if (asociado == null) {
            throw new IllegalArgumentException("Debe seleccionar un asociado valido.");
        }
        if (tienePrestamoActivo(asociado.getCedula())) {
            throw new IllegalStateException("El asociado " + asociado.getNombre()
                    + " ya posee un prestamo activo.");
        }
        Prestamo nuevo = new Prestamo(
                codigoPrestamo, asociado, montoPrincipal, plazoMeses, LocalDate.now(), estrategia);
        prestamos.add(nuevo);
        return nuevo;
    }

    /**
     * Agrega un prestamo recuperado desde persistencia.
     *
     * @param prestamo Prestamo cargado de archivo.
     */
    public void agregarPrestamoExistente(Prestamo prestamo) {
        if (prestamo != null && buscarPrestamo(prestamo.getCodigoPrestamo()) == null) {
            prestamos.add(prestamo);
        }
    }

    /**
     * Busca un prestamo por su codigo identificador.
     *
     * @param codigoPrestamo Codigo del prestamo.
     * @return Prestamo encontrado o null si no existe.
     */
    public Prestamo buscarPrestamo(String codigoPrestamo) {
        if (codigoPrestamo == null || codigoPrestamo.isBlank()) {
            return null;
        }
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getCodigoPrestamo().equalsIgnoreCase(codigoPrestamo.trim())) {
                return prestamo;
            }
        }
        return null;
    }

    /**
     * Marca como pagada una cuota especifica de un prestamo.
     *
     * @param codigoPrestamo Codigo del prestamo.
     * @param numeroCuota Numero de cuota a pagar.
     */
    public void pagarCuota(String codigoPrestamo, int numeroCuota) {
        Prestamo prestamo = buscarPrestamo(codigoPrestamo);
        if (prestamo == null) {
            throw new IllegalArgumentException("No se encontro el prestamo: " + codigoPrestamo);
        }
        prestamo.pagarCuota(numeroCuota);
    }

    /**
     * Anula un prestamo activo y todas sus cuotas pendientes.
     *
     * @param codigoPrestamo Codigo del prestamo a anular.
     */
    public void anularPrestamo(String codigoPrestamo) {
        Prestamo prestamo = buscarPrestamo(codigoPrestamo);
        if (prestamo == null) {
            throw new IllegalArgumentException("No se encontro el prestamo: " + codigoPrestamo);
        }
        prestamo.anularPrestamo();
    }

    /**
     * Obtiene unicamente los prestamos que se encuentran en estado ACTIVO.
     *
     * @return Lista de prestamos activos.
     */
    public ArrayList<Prestamo> listarPrestamosActivos() {
        ArrayList<Prestamo> activos = new ArrayList<>();
        for (Prestamo prestamo : prestamos) {
            if (Prestamo.ESTADO_ACTIVO.equals(prestamo.getEstado())) {
                activos.add(prestamo);
            }
        }
        return activos;
    }

    /**
     * Devuelve todos los prestamos registrados en el sistema.
     *
     * @return Lista completa de prestamos.
     */
    public ArrayList<Prestamo> listarTodos() {
        return new ArrayList<>(prestamos);
    }
}
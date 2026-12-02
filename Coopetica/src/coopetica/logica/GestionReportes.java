/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;
import coopetica.modelo.Asociado;
import coopetica.modelo.Prestamo;

/**
 * Genera los reportes del sistema CoopeTica R.L.
 * @author psola
 */
public class GestionReportes {
    
    private final GestionAsociados gestionAsociados;
    private final GestionAportes gestionAportes;
    private final GestionPrestamos gestionPrestamos;
    
    /**
     * Inicializa el gestor con los datos del sistema.
     * 
     * @param gestionAsociados Gestor de Asociados.
     * @param gestionAportes Gestor de Aportes.
     * @param gestionPrestamos Gestor de Prestamos.
     */
    
    public GestionReportes(GestionAsociados gestionAsociados, GestionAportes
            gestionAportes, GestionPrestamos gestionPrestamos) {
        if(gestionAsociados == null || gestionAportes == null || gestionPrestamos == null) {
            throw new IllegalArgumentException("Los gestores son obligatorios");
        }
        this.gestionAsociados = gestionAsociados;
        this.gestionAportes = gestionAportes;
        this.gestionPrestamos = gestionPrestamos;
      
    }
    /**
     * Generar el reporte de asociados por sucursal, con sus saldos aportes.
     * 
     * @return Texto del reporte.
     */
    public String reporteAsociadosPorSucursal() {
        StringBuilder reporte = new StringBuilder();
        
        reporte.append("COOPETICA R.L.\n");
        reporte.append("REPORTE DE ASOCIADOS POR SUCURSAL\n");
        reporte.append("--------------------------------------\n\n");
        
        if(gestionAsociados.listarAsociados().isEmpty()) {
            reporte.append("No hay asociados registrados.\n");
            return reporte.toString();
        }
        
        for (Asociado asociado : gestionAsociados.listarAsociados()) {
            double saldo = 0.0;
            
            if(gestionAportes.buscarPorCedula(asociado.getCedula())!= null) {
                saldo = gestionAportes.buscarPorCedula(asociado.getCedula()).getSaldo();
            }
        reporte.append("Sucursal: ")
                .append(asociado.getSucursal().getNombre())
                .append("\n");
        reporte.append("Cedula: ")
                .append(asociado.getCedula())
                .append("\n");
        reporte.append("Asociado: ")
                .append(asociado.getNombre())
                .append("\n");
        reporte.append(String.format("Saldo de aportes: %.2f%n", saldo));
        
        reporte.append("---------------------------------\n");
        }
        
        return reporte.toString();
        
    }
    
        /**
         * Generar el reporte de prestamos activos.
         * 
         * @return Texto del reporte de prestamos activos.
         */
    public String reportePrestamosActivos() {
        StringBuilder reporte = new StringBuilder();
        
        reporte.append("COOPETICA R.L.\n");
        reporte.append("REPORTE DE PRESTAMOS ACTIVOS\n");
        reporte.append("-------------------------------\n\n");
        
        if(gestionPrestamos.listarPrestamosActivos().isEmpty()) {
            reporte.append("No hay prestamos activos.\n");
            return reporte.toString();
        }
        
        for (Prestamo prestamo : gestionPrestamos.listarPrestamosActivos()) {
            
            reporte.append("Codigo: ")
            .append(prestamo.getCodigoPrestamo())
            .append("\n");
            
            reporte.append("Asociado: ")
                    .append(prestamo.getAsociado().getNombre())
                    .append("\n");
            
            reporte.append("Cedula: ")
                    .append(prestamo.getAsociado().getCedula())
                    .append("\n");
            
                reporte.append(String.format(
                    "Monto original: %.2f%n",
                    prestamo.getMontoPrincipal()));
                
            reporte.append("Plazo: ")
                    .append(prestamo.getPlazoMeses())
                    .append(" meses\n");
            
            reporte.append("Estado: ")
                    .append(prestamo.getEstado())
                    .append("\n");
            
            reporte.append(String.format(
                    "Saldo pendiente: %.2f%n",
                    prestamo.calcularSaldoPendiente()));
            
            reporte.append("--------------------------------\n\n");
            
        }
            return reporte.toString();
    }
    
    
}

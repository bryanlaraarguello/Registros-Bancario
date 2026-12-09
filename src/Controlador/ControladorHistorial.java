/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
import Modelo.MovimientoDAO;
import Vista.VistaMovimientos;

import java.sql.SQLException;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
/**
 *
 * @author bryan
 */
public class ControladorHistorial {
    private final VistaMovimientos vista;
    private final MovimientoDAO movimientoDAO;

    public ControladorHistorial(VistaMovimientos vista) {

        this.vista = vista;
        this.movimientoDAO = new MovimientoDAO();

        cargarHistorial();
    }

    public void cargarHistorial() {

        try {
            List<Object[]> movimientos =
                    movimientoDAO.listarHistorial();

            DefaultTableModel modelo = new DefaultTableModel(
                new String[]{
                    "ID", "Fecha", "Tipo", "Origen",
                    "Destino", "Monto", "Estado", "Detalle"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

            for (Object[] movimiento : movimientos) {
                modelo.addRow(movimiento);
            }

            vista.getTblMovimientos().setModel(modelo);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                vista,
                "No se pudo cargar el historial: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

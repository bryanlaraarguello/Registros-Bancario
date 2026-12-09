/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
import Modelo.MovimientoDAO;
import Vista.VistaMovimientos;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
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

        configurarEventos();
        cargarHistorial();
    }

    private void configurarEventos() {

        vista.getLblFiltrar().setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        vista.getLblFiltrar().setToolTipText(
                "Haga clic para filtrar por ID de cuenta. Use 0 para mostrar todo."
        );

        vista.getLblFiltrar().addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                solicitarFiltro();
            }
        });
    }

    private void solicitarFiltro() {

        String entrada = JOptionPane.showInputDialog(
                vista,
                "Ingrese el ID de la cuenta.\n"
                + "Digite 0 para mostrar todos los movimientos:",
                "Filtrar historial",
                JOptionPane.QUESTION_MESSAGE
        );

        if (entrada == null) {
            return;
        }

        try {

            int idCuenta = Integer.parseInt(entrada.trim());

            if (idCuenta < 0) {
                throw new NumberFormatException();
            }

            if (idCuenta == 0) {
                cargarHistorial();
            } else {
                cargarPorCuenta(idCuenta);
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    vista,
                    "Ingrese un ID de cuenta entero y válido.",
                    "Filtro inválido",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    public void cargarHistorial() {
        cargarTabla(false, 0);
    }

    private void cargarPorCuenta(int idCuenta) {
        cargarTabla(true, idCuenta);
    }

    private void cargarTabla(boolean filtrar, int idCuenta) {

        try {

            List<Object[]> movimientos = filtrar
                    ? movimientoDAO.listarPorCuenta(idCuenta)
                    : movimientoDAO.listarHistorial();

            DefaultTableModel modelo = new DefaultTableModel(
                    new String[]{
                        "ID", "Fecha", "Tipo", "Origen",
                        "Destino", "Monto", "Estado", "Detalle"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int fila, int columna) {
                    return false;
                }
            };

            for (Object[] movimiento : movimientos) {
                modelo.addRow(movimiento);
            }

            vista.getTblMovimientos().setModel(modelo);

            vista.getLblFiltrar().setText(
                    filtrar
                    ? "Filtrando cuenta ID " + idCuenta
                    + " (clic para cambiar)"
                    : "Filtrar por ID de cuenta (clic para filtrar)"
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    vista,
                    "No se pudo cargar el historial: "
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

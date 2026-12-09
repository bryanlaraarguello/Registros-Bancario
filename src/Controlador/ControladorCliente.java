/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
import Modelo.Cliente;
import Modelo.ClienteDAO;
import Vista.VistaCliente;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author bryan
 */
public class ControladorCliente {
     private final VistaCliente vista;
    private final ClienteDAO dao;

    public ControladorCliente(VistaCliente vista) {
        this.vista = vista;
        this.dao = new ClienteDAO();

        configurarEventos();
        cargarClientes();
    }

    private void configurarEventos() {

        vista.getBtnRegistrar().addActionListener(e -> registrar());
        vista.getBtnModificar().addActionListener(e -> modificar());
        vista.getBtnEliminar().addActionListener(e -> eliminar());
        vista.getBtnLimpiar().addActionListener(e -> limpiar());
    }

    private void registrar() {

        try {
            Cliente cliente = obtenerDatosFormulario();

            if (!validar(cliente)) {
                return;
            }

            if (dao.insertar(cliente)) {
                JOptionPane.showMessageDialog(
                    vista, "Cliente registrado correctamente."
                );

                cargarClientes();
                limpiar();
            }

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    private void modificar() {

        int fila = vista.getTblClientes().getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                vista, "Seleccione un cliente de la tabla."
            );
            return;
        }

        try {
            int id = Integer.parseInt(
                vista.getTblClientes().getValueAt(fila, 0).toString()
            );

            Cliente cliente = obtenerDatosFormulario();
            cliente.setIdCliente(id);

            if (!validar(cliente)) {
                return;
            }

            if (dao.actualizar(cliente)) {
                JOptionPane.showMessageDialog(
                    vista, "Cliente actualizado correctamente."
                );

                cargarClientes();
                limpiar();
            }

        } catch (SQLException | NumberFormatException e) {
            mostrarError(e);
        }
    }

    private void eliminar() {

        int fila = vista.getTblClientes().getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                vista, "Seleccione un cliente."
            );
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
            vista,
            "¿Desea eliminar este cliente?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = Integer.parseInt(
                vista.getTblClientes().getValueAt(fila, 0).toString()
            );

            if (dao.eliminar(id)) {
                JOptionPane.showMessageDialog(
                    vista, "Cliente eliminado correctamente."
                );
                cargarClientes();
                limpiar();
            }

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    private Cliente obtenerDatosFormulario() {

        return new Cliente(
            0,
            vista.getTxtIdentificacion().getText().trim(),
            vista.getTxtNombre().getText().trim(),
            vista.getTxtTelefono().getText().trim(),
            vista.getTxtCorreo().getText().trim()
        );
    }

    private boolean validar(Cliente cliente) {

        if (cliente.getIdentificacion().isBlank()
                || cliente.getNombre().isBlank()
                || cliente.getTelefono().isBlank()
                || cliente.getCorreo().isBlank()) {

            JOptionPane.showMessageDialog(
                vista, "Todos los campos son obligatorios."
            );
            return false;
        }

        if (!cliente.getCorreo().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                vista, "Ingrese un correo válido."
            );
            return false;
        }

        return true;
    }

    public void cargarClientes() {

        try {
            List<Cliente> clientes = dao.listar();

            DefaultTableModel modelo = new DefaultTableModel(
                new String[]{
                    "ID", "Identificación", "Nombre",
                    "Teléfono", "Correo"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

            for (Cliente c : clientes) {
                modelo.addRow(new Object[]{
                    c.getIdCliente(),
                    c.getIdentificacion(),
                    c.getNombre(),
                    c.getTelefono(),
                    c.getCorreo()
                });
            }

            vista.getTblClientes().setModel(modelo);

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    private void limpiar() {
        vista.getTxtIdentificacion().setText("");
        vista.getTxtNombre().setText("");
        vista.getTxtTelefono().setText("");
        vista.getTxtCorreo().setText("");
        vista.getTblClientes().clearSelection();
    }

    private void mostrarError(Exception e) {
        JOptionPane.showMessageDialog(
            vista,
            "Error: " + e.getMessage(),
            "Error del sistema",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

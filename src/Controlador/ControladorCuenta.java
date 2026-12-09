/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.Cuenta;
import Modelo.CuentaDAO;
import Vista.VistaCuentas;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author bryan
 */
public class ControladorCuenta {
     private final VistaCuentas vista;
    private final ClienteDAO clienteDAO;
    private final CuentaDAO cuentaDAO;

    public ControladorCuenta(VistaCuentas vista) {

        this.vista = vista;
        this.clienteDAO = new ClienteDAO();
        this.cuentaDAO = new CuentaDAO();

        configurarEventos();
        cargarClientes();
        cargarCuentas();
    }

    private void configurarEventos() {

        vista.getBtnCrear().addActionListener(e -> crearCuenta());
        vista.getBtnCerrar().addActionListener(e -> cerrarCuenta());
    }

    private void cargarClientes() {

        try {
            vista.getCmbClientes().removeAllItems();

            for (Cliente cliente : clienteDAO.listar()) {

                vista.getCmbClientes().addItem(
                    cliente.getIdCliente() + " - "
                    + cliente.getNombre()
                );
            }

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    private void crearCuenta() {

        String seleccionado =
                (String) vista.getCmbClientes().getSelectedItem();

        if (seleccionado == null) {
            JOptionPane.showMessageDialog(
                vista, "Seleccione un cliente."
            );
            return;
        }

        try {
            int idCliente = Integer.parseInt(
                seleccionado.split(" - ", 2)[0]
            );

            int idCuenta = cuentaDAO.crearCuenta(idCliente);

            JOptionPane.showMessageDialog(
                vista,
                "Cuenta creada correctamente.\nID: " + idCuenta
            );

            cargarCuentas();

        } catch (SQLException | NumberFormatException e) {
            mostrarError(e);
        }
    }

    private void cerrarCuenta() {

        int fila = vista.getTblCuentas().getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                vista, "Seleccione una cuenta."
            );
            return;
        }

        try {
            int idCuenta = Integer.parseInt(
                vista.getTblCuentas().getValueAt(fila, 0).toString()
            );

            int confirmar = JOptionPane.showConfirmDialog(
                vista,
                "¿Desea cerrar esta cuenta?",
                "Confirmar cierre",
                JOptionPane.YES_NO_OPTION
            );

            if (confirmar != JOptionPane.YES_OPTION) {
                return;
            }

            if (cuentaDAO.cerrarCuenta(idCuenta)) {
                JOptionPane.showMessageDialog(
                    vista, "Cuenta cerrada correctamente."
                );
            } else {
                JOptionPane.showMessageDialog(
                    vista,
                    "No se pudo cerrar. Verifique que esté activa y tenga saldo cero."
                );
            }

            cargarCuentas();

        } catch (SQLException | NumberFormatException e) {
            mostrarError(e);
        }
    }

    public void cargarCuentas() {

        try {
            List<Cuenta> cuentas = cuentaDAO.listar();

            DefaultTableModel modelo = new DefaultTableModel(
                new String[]{
                    "ID", "Cliente", "Número de cuenta",
                    "Saldo", "Fecha de apertura", "Estado"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

            for (Cuenta cuenta : cuentas) {

                Cliente cliente =
                    clienteDAO.buscarPorId(cuenta.getIdCliente());

                String nombreCliente = cliente == null
                    ? "No encontrado"
                    : cliente.getNombre();

                modelo.addRow(new Object[]{
                    cuenta.getIdCuenta(),
                    nombreCliente,
                    cuenta.getNumeroCuenta(),
                    cuenta.getSaldo(),
                    cuenta.getFechaApertura(),
                    cuenta.getEstado()
                });
            }

            vista.getTblCuentas().setModel(modelo);

        } catch (SQLException e) {
            mostrarError(e);
        }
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

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Vista.MenuPrincipal;
import Vista.VistaCliente;
import Vista.VistaCuentas;
import Vista.VistaMovimientos;
import Vista.VistaOperaciones;

public class ControladorMenu {

    private final MenuPrincipal vista;

    public ControladorMenu(MenuPrincipal vista) {
        this.vista = vista;
        configurarEventos();
    }

    private void configurarEventos() {

    vista.getBtnClientes().addActionListener(
            e -> abrirClientes());

    vista.getBtnCuentas().addActionListener(
            e -> abrirCuentas());

    vista.getBtnOperaciones().addActionListener(
            e -> abrirOperaciones());

    vista.getBtnHistorial().addActionListener(
            e -> abrirHistorial());
}

    private void abrirClientes() {

        VistaCliente ventana = new VistaCliente();
        new ControladorCliente(ventana);

        ventana.setDefaultCloseOperation(
                javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        ventana.setLocationRelativeTo(vista);
        ventana.setVisible(true);
    }

    private void abrirCuentas() {

        VistaCuentas ventana = new VistaCuentas();
        new ControladorCuenta(ventana);

        ventana.setDefaultCloseOperation(
                javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        ventana.setLocationRelativeTo(vista);
        ventana.setVisible(true);
    }

    private void abrirOperaciones() {

        VistaOperaciones ventana = new VistaOperaciones();
        new ControladorOperacion(ventana);

        ventana.setDefaultCloseOperation(
                javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        ventana.setLocationRelativeTo(vista);
        ventana.setVisible(true);
    }

    private void abrirHistorial() {

        VistaMovimientos ventana = new VistaMovimientos();
        new ControladorHistorial(ventana);

        ventana.setDefaultCloseOperation(
                javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        ventana.setLocationRelativeTo(vista);
        ventana.setVisible(true);
    }
}
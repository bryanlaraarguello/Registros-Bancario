/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Principal;
import Conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;
import Controlador.ControladorMenu;
import Vista.MenuPrincipal;
import javax.swing.SwingUtilities;
/**
 *
 * @author bryan
 */
public class Principal {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
          SwingUtilities.invokeLater(() -> {

            MenuPrincipal menu = new MenuPrincipal();

            new ControladorMenu(menu);

            menu.setLocationRelativeTo(null);
            menu.setVisible(true);
        });
    }
    }
    


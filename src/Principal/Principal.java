/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Principal;
import Conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;
/**
 *
 * @author bryan
 */
public class Principal {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
          try (Connection conexion =
                ConexionBD.getInstancia().getConnection()) {

            System.out.println("Conexion exitosa.");
            System.out.println(
                    "Base de datos: " + conexion.getCatalog()
            );

        } catch (SQLException e) {

            System.out.println(
                    "Error: " + e.getMessage()
            );
        }
    }
    }
    


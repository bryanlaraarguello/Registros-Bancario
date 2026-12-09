/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author bryan
 */
public class ConexionBD {
    private static final ConexionBD INSTANCIA =
            new ConexionBD();

   private static final String URL =
        "jdbc:mariadb://localhost:3306/sistema_bancario?sslMode=disable";

    private static final String USUARIO = "usuario_banco";
    private static final String PASSWORD = "Banco2026";

    private ConexionBD() {
    }

    public static ConexionBD getInstancia() {
        return INSTANCIA;
    }

    public Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USUARIO,
                PASSWORD
        );
    }
}



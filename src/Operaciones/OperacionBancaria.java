/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Operaciones;
import Modelo.Solicitud;
import java.sql.SQLException;
import org.mariadb.jdbc.Connection;

/**
 *
 * @author bryan
 */
public interface OperacionBancaria {
     ResultadoOperacion ejecutar(
            Connection con,
            Solicitud solicitud,
            boolean simularError
    ) throws SQLException;
}

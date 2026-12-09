/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Principal;
import Modelo.Cliente;
import Modelo.Cuenta;
import Modelo.ClienteDAO;
import Modelo.CuentaDAO;
import Modelo.MovimientoDAO;

import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author bryan
 */
public class PruebaDAO {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
          try {

            ClienteDAO clienteDAO = new ClienteDAO();
            CuentaDAO cuentaDAO = new CuentaDAO();
            MovimientoDAO movimientoDAO = new MovimientoDAO();

            // PROBAR CLIENTES
            System.out.println("=== CLIENTES ===");

            List<Cliente> clientes = clienteDAO.listar();

            for (Cliente cliente : clientes) {
                System.out.println(
                    cliente.getIdCliente() + " - "
                    + cliente.getNombre()
                );
            }

            // PROBAR CUENTAS
            System.out.println("\n=== CUENTAS ===");

            List<Cuenta> cuentas = cuentaDAO.listar();

            for (Cuenta cuenta : cuentas) {
                System.out.println(
                    cuenta.getIdCuenta() + " - "
                    + cuenta.getNumeroCuenta()
                    + " - Saldo: "
                    + cuenta.getSaldo()
                );
            }

            // PROBAR HISTORIAL
            System.out.println("\n=== MOVIMIENTOS ===");

            List<Object[]> movimientos =
                    movimientoDAO.listarHistorial();

            for (Object[] movimiento : movimientos) {
                System.out.println(
                    "ID: " + movimiento[0]
                    + " | Tipo: " + movimiento[2]
                    + " | Monto: " + movimiento[5]
                    + " | Estado: " + movimiento[6]
                );
            }

        } catch (SQLException e) {

            System.err.println(
                "Error al probar los DAO: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
    }
    


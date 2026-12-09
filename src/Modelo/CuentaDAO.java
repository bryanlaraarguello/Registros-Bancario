/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Conexion.ConexionBD;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author bryan
 */
public class CuentaDAO {
    // CREAR CUENTA UTILIZANDO PROCEDIMIENTO ALMACENADO
    public int crearCuenta(int idCliente) throws SQLException {

        try (Connection con =
                    ConexionBD.getInstancia().getConnection()) {

            return crearCuenta(con, idCliente);
        }
    }

    public int crearCuenta(Connection con, int idCliente)
            throws SQLException {

        String sql = "{CALL sp_crear_cuenta(?, ?)}";

        try (CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);

            cs.execute();

            return cs.getInt(2);
        }
    }

    // LISTAR CUENTAS
    public List<Cuenta> listar() throws SQLException {

        List<Cuenta> lista = new ArrayList<>();

        String sql = """
            SELECT id_cuenta, id_cliente, numero_cuenta,
                   saldo, fecha_apertura, estado
            FROM cuentas
            ORDER BY id_cuenta
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearCuenta(rs));
            }
        }

        return lista;
    }

    // BUSCAR CUENTA
    public Cuenta buscarPorId(int idCuenta)
            throws SQLException {

        try (Connection con =
                    ConexionBD.getInstancia().getConnection()) {

            return buscarPorId(con, idCuenta);
        }
    }

    public Cuenta buscarPorId(Connection con, int idCuenta)
            throws SQLException {

        String sql = """
            SELECT id_cuenta, id_cliente, numero_cuenta,
                   saldo, fecha_apertura, estado
            FROM cuentas
            WHERE id_cuenta = ?
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearCuenta(rs);
                }
            }
        }

        return null;
    }

    // BLOQUEAR CUENTA PARA OPERACIONES BANCARIAS
    public Cuenta buscarPorIdBloqueando(
            Connection con, int idCuenta) throws SQLException {

        String sql = """
            SELECT id_cuenta, id_cliente, numero_cuenta,
                   saldo, fecha_apertura, estado
            FROM cuentas
            WHERE id_cuenta = ?
            FOR UPDATE
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearCuenta(rs);
                }
            }
        }

        return null;
    }

    // ACTUALIZAR SALDO
    public boolean actualizarSaldo(
            Connection con, int idCuenta, BigDecimal nuevoSaldo)
            throws SQLException {

        String sql = """
            UPDATE cuentas
            SET saldo = ?
            WHERE id_cuenta = ?
              AND estado = 'ACTIVA'
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idCuenta);

            return ps.executeUpdate() == 1;
        }
    }

      // CERRAR CUENTA
    public boolean cerrarCuenta(int idCuenta)
            throws SQLException {

        String sql = """
            UPDATE cuentas
            SET estado = 'CERRADA'
            WHERE id_cuenta = ?
              AND saldo = 0
              AND estado = 'ACTIVA'
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            return ps.executeUpdate() == 1;
        }
    }

    // CONVERTIR RESULTADO SQL A OBJETO CUENTA
    private Cuenta mapearCuenta(ResultSet rs)
            throws SQLException {

        return new Cuenta(
            rs.getInt("id_cuenta"),
            rs.getInt("id_cliente"),
            rs.getString("numero_cuenta"),
            rs.getBigDecimal("saldo"),
            rs.getTimestamp("fecha_apertura").toLocalDateTime(),
            EstadoCuenta.valueOf(rs.getString("estado"))
        );
    }
}
    
    

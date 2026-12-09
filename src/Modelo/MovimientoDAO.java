/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Conexion.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author bryan
 */
public class MovimientoDAO {
     // REGISTRAR MOVIMIENTO CON PROCEDIMIENTO ALMACENADO
    public void registrarMovimiento(
            Movimiento movimiento) throws SQLException {

        try (Connection con =
                    ConexionBD.getInstancia().getConnection()) {

            registrarMovimiento(con, movimiento);
        }
    }

    // VERSIÓN PARA UTILIZAR DENTRO DE UNA TRANSACCIÓN
    public void registrarMovimiento(
            Connection con, Movimiento movimiento)
            throws SQLException {

        String sql = "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cs = con.prepareCall(sql)) {

            // Cuenta de origen: puede ser NULL.
            if (movimiento.getCuentaOrigen() == null) {
                cs.setNull(1, Types.INTEGER);
            } else {
                cs.setInt(1, movimiento.getCuentaOrigen());
            }

            // Cuenta de destino: puede ser NULL.
            if (movimiento.getCuentaDestino() == null) {
                cs.setNull(2, Types.INTEGER);
            } else {
                cs.setInt(2, movimiento.getCuentaDestino());
            }

            cs.setString(3, movimiento.getTipo().name());
            cs.setBigDecimal(4, movimiento.getMonto());
            cs.setString(5, movimiento.getEstado().name());
            cs.setString(6, movimiento.getDetalle());

            cs.execute();
        }
    }

    // CONSULTAR HISTORIAL COMPLETO
    public List<Object[]> listarHistorial()
            throws SQLException {

        List<Object[]> lista = new ArrayList<>();

        String sql = """
            SELECT
                m.id_movimiento,
                m.fecha,
                m.tipo,
                co.numero_cuenta AS numero_origen,
                cd.numero_cuenta AS numero_destino,
                m.monto,
                m.estado,
                m.detalle
            FROM movimientos m
            LEFT JOIN cuentas co
                ON m.cuenta_origen = co.id_cuenta
            LEFT JOIN cuentas cd
                ON m.cuenta_destino = cd.id_cuenta
            ORDER BY m.fecha DESC, m.id_movimiento DESC
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Object[] fila = {
                    rs.getInt("id_movimiento"),
                    rs.getTimestamp("fecha").toLocalDateTime(),
                    rs.getString("tipo"),
                    rs.getString("numero_origen"),
                    rs.getString("numero_destino"),
                    rs.getBigDecimal("monto"),
                    rs.getString("estado"),
                    rs.getString("detalle")
                };

                lista.add(fila);
            }
        }

        return lista;
    }

    // CONSULTAR MOVIMIENTOS DE UNA CUENTA
    public List<Object[]> listarPorCuenta(int idCuenta)
            throws SQLException {

        List<Object[]> lista = new ArrayList<>();

        String sql = """
            SELECT
                m.id_movimiento,
                m.fecha,
                m.tipo,
                co.numero_cuenta AS numero_origen,
                cd.numero_cuenta AS numero_destino,
                m.monto,
                m.estado,
                m.detalle
            FROM movimientos m
            LEFT JOIN cuentas co
                ON m.cuenta_origen = co.id_cuenta
            LEFT JOIN cuentas cd
                ON m.cuenta_destino = cd.id_cuenta
            WHERE m.cuenta_origen = ?
               OR m.cuenta_destino = ?
            ORDER BY m.fecha DESC, m.id_movimiento DESC
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);
            ps.setInt(2, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Object[] fila = {
                        rs.getInt("id_movimiento"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("tipo"),
                        rs.getString("numero_origen"),
                        rs.getString("numero_destino"),
                        rs.getBigDecimal("monto"),
                        rs.getString("estado"),
                        rs.getString("detalle")
                    };

                    lista.add(fila);
                }
            }
        }

        return lista;
    }
}

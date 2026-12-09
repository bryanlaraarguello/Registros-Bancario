package Operaciones;

import Modelo.Cuenta;
import Modelo.CuentaDAO;
import Modelo.EstadoCuenta;
import Modelo.EstadoMovimiento;
import Modelo.Movimiento;
import Modelo.MovimientoDAO;
import Modelo.Solicitud;
import Modelo.TipoMovimiento;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class Deposito implements OperacionBancaria {

    private final CuentaDAO cuentaDAO;
    private final MovimientoDAO movimientoDAO;

    private static final BigDecimal SALDO_MAXIMO =
            new BigDecimal("9999999999999.99");

    public Deposito() {
        this.cuentaDAO = new CuentaDAO();
        this.movimientoDAO = new MovimientoDAO();
    }

    public ResultadoOperacion ejecutar(
            Connection con,
            Solicitud solicitud,
            boolean simularError
    ) throws SQLException {

        if (solicitud.getTipo() != TipoMovimiento.DEPOSITO) {
            throw new IllegalArgumentException(
                    "La solicitud no corresponde a un depósito."
            );
        }

        int idCuenta = solicitud.getCuentaDestino();
        BigDecimal monto = solicitud.getMonto();

        Cuenta cuenta = cuentaDAO.buscarPorIdBloqueando(
                con, idCuenta
        );

        if (cuenta == null) {
            throw new IllegalArgumentException(
                    "La cuenta de destino no existe."
            );
        }

        if (cuenta.getEstado() != EstadoCuenta.ACTIVA) {

            registrarMovimiento(
                    con, solicitud,
                    EstadoMovimiento.RECHAZADO,
                    "Depósito rechazado: la cuenta está cerrada."
            );

            return ResultadoOperacion.rechazada(
                    "La cuenta de destino está cerrada."
            );
        }

        BigDecimal nuevoSaldo = cuenta.getSaldo().add(monto);

        if (nuevoSaldo.compareTo(SALDO_MAXIMO) > 0) {

            registrarMovimiento(
                    con, solicitud,
                    EstadoMovimiento.RECHAZADO,
                    "Depósito rechazado: se supera el saldo máximo."
            );

            return ResultadoOperacion.rechazada(
                    "El depósito supera la capacidad máxima del saldo."
            );
        }

        boolean actualizado = cuentaDAO.actualizarSaldo(
                con, idCuenta, nuevoSaldo
        );

        if (!actualizado) {
            throw new SQLException(
                    "No fue posible actualizar el saldo de la cuenta."
            );
        }

        registrarMovimiento(
                con, solicitud,
                EstadoMovimiento.APLICADO,
                "Depósito realizado correctamente."
        );

        return ResultadoOperacion.aplicada(
                "Depósito realizado correctamente. Nuevo saldo: ₡"
                + nuevoSaldo.toPlainString()
        );
    }

    private void registrarMovimiento(
            Connection con,
            Solicitud solicitud,
            EstadoMovimiento estado,
            String detalle
    ) throws SQLException {

        Movimiento movimiento = new Movimiento();

        movimiento.setCuentaOrigen(null);
        movimiento.setCuentaDestino(
                solicitud.getCuentaDestino()
        );
        movimiento.setTipo(TipoMovimiento.DEPOSITO);
        movimiento.setMonto(solicitud.getMonto());
        movimiento.setEstado(estado);
        movimiento.setDetalle(detalle);

        movimientoDAO.registrarMovimiento(con, movimiento);
    }

    @Override
    public ResultadoOperacion ejecutar(org.mariadb.jdbc.Connection con, Solicitud solicitud, boolean simularError) throws SQLException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}

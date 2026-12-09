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

public class Retiro implements OperacionBancaria {

    private final CuentaDAO cuentaDAO;
    private final MovimientoDAO movimientoDAO;

    public Retiro() {
        this.cuentaDAO = new CuentaDAO();
        this.movimientoDAO = new MovimientoDAO();
    }

    public ResultadoOperacion ejecutar(
            Connection con,
            Solicitud solicitud,
            boolean simularError
    ) throws SQLException {

        if (solicitud.getTipo() != TipoMovimiento.RETIRO) {
            throw new IllegalArgumentException(
                    "La solicitud no corresponde a un retiro."
            );
        }

        int idCuenta = solicitud.getCuentaOrigen();
        BigDecimal monto = solicitud.getMonto();

        Cuenta cuenta = cuentaDAO.buscarPorIdBloqueando(
                con, idCuenta
        );

        if (cuenta == null) {
            throw new IllegalArgumentException(
                    "La cuenta de origen no existe."
            );
        }

        if (cuenta.getEstado() != EstadoCuenta.ACTIVA) {

            registrarMovimiento(
                    con,
                    solicitud,
                    EstadoMovimiento.RECHAZADO,
                    "Retiro rechazado: la cuenta está cerrada."
            );

            return ResultadoOperacion.rechazada(
                    "La cuenta de origen está cerrada."
            );
        }

        if (cuenta.getSaldo().compareTo(monto) < 0) {

            registrarMovimiento(
                    con,
                    solicitud,
                    EstadoMovimiento.RECHAZADO,
                    "Retiro rechazado: fondos insuficientes."
            );

            return ResultadoOperacion.rechazada(
                    "La cuenta no tiene fondos suficientes."
            );
        }

        BigDecimal nuevoSaldo = cuenta.getSaldo().subtract(monto);

        boolean actualizado = cuentaDAO.actualizarSaldo(
                con, idCuenta, nuevoSaldo
        );

        if (!actualizado) {
            throw new SQLException(
                    "No fue posible actualizar el saldo."
            );
        }

        registrarMovimiento(
                con,
                solicitud,
                EstadoMovimiento.APLICADO,
                "Retiro realizado correctamente."
        );

        return ResultadoOperacion.aplicada(
                "Retiro realizado correctamente. Nuevo saldo: ₡"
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

        movimiento.setCuentaOrigen(
                solicitud.getCuentaOrigen()
        );
        movimiento.setCuentaDestino(null);
        movimiento.setTipo(TipoMovimiento.RETIRO);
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

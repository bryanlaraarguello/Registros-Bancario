/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
/**
 *
 * @author bryan
 */
public class Transferencia implements OperacionBancaria {
   
    private final CuentaDAO cuentaDAO;
    private final MovimientoDAO movimientoDAO;

    private static final BigDecimal SALDO_MAXIMO =
            new BigDecimal("9999999999999.99");

    public Transferencia() {
        this.cuentaDAO = new CuentaDAO();
        this.movimientoDAO = new MovimientoDAO();
    }

    @Override
    public ResultadoOperacion ejecutar(
        Connection con,
        Solicitud solicitud,
        boolean simularError
    ) throws SQLException {

        if (solicitud.getTipo() != TipoMovimiento.TRANSFERENCIA) {
            throw new IllegalArgumentException(
                    "La solicitud no corresponde a una transferencia."
            );
        }

        int idOrigen = solicitud.getCuentaOrigen();
        int idDestino = solicitud.getCuentaDestino();
        BigDecimal monto = solicitud.getMonto();

        if (idOrigen == idDestino) {
            throw new IllegalArgumentException(
                    "Las cuentas deben ser diferentes."
            );
        }

        int primero = Math.min(idOrigen, idDestino);
        int segundo = Math.max(idOrigen, idDestino);

        Cuenta cuentaPrimera =
                cuentaDAO.buscarPorIdBloqueando(con, primero);

        Cuenta cuentaSegunda =
                cuentaDAO.buscarPorIdBloqueando(con, segundo);

        if (cuentaPrimera == null || cuentaSegunda == null) {
            throw new IllegalArgumentException(
                    "Una o ambas cuentas no existen."
            );
        }

      
        Cuenta origen = idOrigen == primero
                ? cuentaPrimera : cuentaSegunda;

        Cuenta destino = idDestino == primero
                ? cuentaPrimera : cuentaSegunda;

        if (origen.getEstado() != EstadoCuenta.ACTIVA
                || destino.getEstado() != EstadoCuenta.ACTIVA) {

            registrarMovimiento(
                    con, solicitud,
                    EstadoMovimiento.RECHAZADO,
                    "Transferencia rechazada: una cuenta está cerrada."
            );

            return ResultadoOperacion.rechazada(
                    "El origen y el destino deben estar activos."
            );
        }

     
        if (origen.getSaldo().compareTo(monto) < 0) {

            registrarMovimiento(
                    con, solicitud,
                    EstadoMovimiento.RECHAZADO,
                    "Transferencia rechazada: fondos insuficientes."
            );

            return ResultadoOperacion.rechazada(
                    "La cuenta de origen no tiene fondos suficientes."
            );
        }

       
        BigDecimal nuevoSaldoOrigen =
                origen.getSaldo().subtract(monto);

        BigDecimal nuevoSaldoDestino =
                destino.getSaldo().add(monto);

    
        if (nuevoSaldoDestino.compareTo(SALDO_MAXIMO) > 0) {

            registrarMovimiento(
                    con, solicitud,
                    EstadoMovimiento.RECHAZADO,
                    "Transferencia rechazada: saldo máximo superado."
            );

            return ResultadoOperacion.rechazada(
                    "La cuenta de destino superaría el saldo máximo."
            );
        }

  
        boolean origenActualizado = cuentaDAO.actualizarSaldo(
                con, idOrigen, nuevoSaldoOrigen
        );

        if (!origenActualizado) {
            throw new SQLException(
                    "No fue posible actualizar la cuenta de origen."
            );
        }

      
        if (simularError) {
            throw new SQLException(
                    "Error simulado en la transferencia."
            );
        }

     
        boolean destinoActualizado = cuentaDAO.actualizarSaldo(
                con, idDestino, nuevoSaldoDestino
        );

        if (!destinoActualizado) {
            throw new SQLException(
                    "No fue posible actualizar la cuenta de destino."
            );
        }

      
        registrarMovimiento(
                con, solicitud,
                EstadoMovimiento.APLICADO,
                "Transferencia realizada correctamente."
        );

        return ResultadoOperacion.aplicada(
                "Transferencia realizada correctamente."
                + " Saldo origen: ₡"
                + nuevoSaldoOrigen.toPlainString()
                + " | Saldo destino: ₡"
                + nuevoSaldoDestino.toPlainString()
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

        movimiento.setCuentaDestino(
                solicitud.getCuentaDestino()
        );

        movimiento.setTipo(TipoMovimiento.TRANSFERENCIA);
        movimiento.setMonto(solicitud.getMonto());
        movimiento.setEstado(estado);
        movimiento.setDetalle(detalle);

        movimientoDAO.registrarMovimiento(con, movimiento);
    }
}



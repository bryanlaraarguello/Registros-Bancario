package Operaciones;

import Conexion.ConexionBD;
import Modelo.Solicitud;
import Modelo.TipoMovimiento;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class OperacionService {

    private static final BigDecimal SALDO_MAXIMO =
            new BigDecimal("9999999999999.99");

    public ResultadoOperacion ejecutar(
            OperacionBancaria operacion,
            Solicitud solicitud,
            boolean simularError
    ) throws SQLException {

        validarDatos(operacion, solicitud, simularError);

        try (Connection con =
                ConexionBD.getInstancia().getConnection()) {

            con.setAutoCommit(false);

            try {

                ResultadoOperacion resultado =
                        operacion.ejecutar(
                                con,
                                solicitud,
                                simularError
                        );

                con.commit();

                return resultado;

            } catch (SQLException | RuntimeException ex) {

                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }

                throw ex;
            }
        }
    }

    private void validarDatos(
            OperacionBancaria operacion,
            Solicitud solicitud,
            boolean simularError
    ) {

        if (operacion == null) {
            throw new IllegalArgumentException(
                    "La operación bancaria es obligatoria."
            );
        }

        if (solicitud == null || solicitud.getTipo() == null) {
            throw new IllegalArgumentException(
                    "La solicitud y su tipo son obligatorios."
            );
        }

        BigDecimal monto = solicitud.getMonto();

        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero."
            );
        }

        if (monto.scale() > 2 || monto.compareTo(SALDO_MAXIMO) > 0) {
            throw new IllegalArgumentException(
                    "El monto supera la capacidad permitida."
            );
        }

        TipoMovimiento tipo = solicitud.getTipo();

        switch (tipo) {

            case DEPOSITO:

                validarId(solicitud.getCuentaDestino());

                if (solicitud.getCuentaOrigen() != null) {
                    throw new IllegalArgumentException(
                            "Un depósito no utiliza cuenta de origen."
                    );
                }

                break;

            case RETIRO:

                validarId(solicitud.getCuentaOrigen());

                if (solicitud.getCuentaDestino() != null) {
                    throw new IllegalArgumentException(
                            "Un retiro no utiliza cuenta de destino."
                    );
                }

                break;

            case TRANSFERENCIA:

                validarId(solicitud.getCuentaOrigen());
                validarId(solicitud.getCuentaDestino());

                if (solicitud.getCuentaOrigen().equals(
                        solicitud.getCuentaDestino())) {

                    throw new IllegalArgumentException(
                            "Las cuentas deben ser diferentes."
                    );
                }

                break;

            default:
                throw new IllegalArgumentException(
                        "Tipo de operación no válido."
                );
        }

        if (simularError && tipo != TipoMovimiento.TRANSFERENCIA) {
            throw new IllegalArgumentException(
                    "La simulación solo se permite en transferencias."
            );
        }
    }

    private void validarId(Integer id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de cuenta no es válido."
            );
        }
    }
}
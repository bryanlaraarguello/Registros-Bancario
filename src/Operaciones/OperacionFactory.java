package Operaciones;

import Modelo.TipoMovimiento;

public class OperacionFactory {

    public static OperacionBancaria crearOperacion(
            TipoMovimiento tipo
    ) {

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "El tipo de operación es obligatorio."
            );
        }

        switch (tipo) {

            case DEPOSITO:
                return new Deposito();

            case RETIRO:
                return new Retiro();

            case TRANSFERENCIA:
                return new Transferencia();

            default:
                throw new IllegalArgumentException(
                        "Tipo de operación no reconocido."
                );
        }
    }
}
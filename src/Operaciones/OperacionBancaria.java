package Operaciones;

import Modelo.Solicitud;
import java.sql.Connection;
import java.sql.SQLException;

public interface OperacionBancaria {

    ResultadoOperacion ejecutar(
            Connection con,
            Solicitud solicitud,
            boolean simularError
    ) throws SQLException;
}
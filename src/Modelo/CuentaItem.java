package Modelo;

public class CuentaItem {

    private final int idCuenta;
    private final String descripcion;

    public CuentaItem(int idCuenta, String descripcion) {
        this.idCuenta = idCuenta;
        this.descripcion = descripcion;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
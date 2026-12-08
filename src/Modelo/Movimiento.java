package Modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Movimiento {

    private int idMovimiento;
    private Integer cuentaOrigen;
    private Integer cuentaDestino;
    private TipoMovimiento tipo;
    private BigDecimal monto;
    private LocalDateTime fecha;
    private EstadoMovimiento estado;
    private String detalle;

    public Movimiento() {
    }

    public Movimiento(int idMovimiento,
                      Integer cuentaOrigen,
                      Integer cuentaDestino,
                      TipoMovimiento tipo,
                      BigDecimal monto,
                      LocalDateTime fecha,
                      EstadoMovimiento estado,
                      String detalle) {

        this.idMovimiento = idMovimiento;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
        this.estado = estado;
        this.detalle = detalle;
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public Integer getCuentaOrigen() {
        return cuentaOrigen;
    }

    public void setCuentaOrigen(Integer cuentaOrigen) {
        this.cuentaOrigen = cuentaOrigen;
    }

    public Integer getCuentaDestino() {
        return cuentaDestino;
    }

    public void setCuentaDestino(Integer cuentaDestino) {
        this.cuentaDestino = cuentaDestino;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public EstadoMovimiento getEstado() {
        return estado;
    }

    public void setEstado(EstadoMovimiento estado) {
        this.estado = estado;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}
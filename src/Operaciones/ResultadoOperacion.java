/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operaciones;

/**
 *
 * @author bryan
 */
public class ResultadoOperacion {
    
    private final boolean aplicada;
    private final String detalle;

    public ResultadoOperacion(boolean aplicada, String detalle) {
        this.aplicada = aplicada;
        this.detalle = detalle;
    }

    public boolean isAplicada() {
        return aplicada;
    }

    public String getDetalle() {
        return detalle;
    }

    public static ResultadoOperacion aplicada(String detalle) {
        return new ResultadoOperacion(true, detalle);
    }

    public static ResultadoOperacion rechazada(String detalle) {
        return new ResultadoOperacion(false, detalle);
    }
}

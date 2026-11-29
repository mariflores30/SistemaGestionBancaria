/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
/**
 *
 * @author maria
 */
public class Movimiento {
     private int idMovimiento;
    private Integer cuentaOrigen;
    private Integer cuentaDestino;
    private String tipo;
    private BigDecimal monto;
    private LocalDateTime fecha;
    private String estado;
    private String detalle;

    public Movimiento(int idMovimiento, Integer cuentaOrigen,
            Integer cuentaDestino, String tipo, BigDecimal monto,
            LocalDateTime fecha, String estado, String detalle) {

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

    public Integer getCuentaOrigen() {
        return cuentaOrigen;
    }

    public Integer getCuentaDestino() {
        return cuentaDestino;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getEstado() {
        return estado;
    }

    public String getDetalle() {
        return detalle;
    }

    @Override
    public String toString() {
        return tipo + " - " + monto + " - " + estado;
    }
}

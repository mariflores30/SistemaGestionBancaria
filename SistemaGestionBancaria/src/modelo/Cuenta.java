/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Cuenta {
private String nombreCliente;
    private int idCuenta;
    private int idCliente;
    private String numeroCuenta;
    private BigDecimal saldo;
    private LocalDateTime fechaApertura;
    private String estado;

    public Cuenta(int idCuenta, int idCliente, String numeroCuenta,
        BigDecimal saldo, LocalDateTime fechaApertura, String estado) {

        this.idCuenta = idCuenta;
        this.idCliente = idCliente;
        this.numeroCuenta = numeroCuenta;
        this.saldo = saldo;
        this.fechaApertura = fechaApertura;
        this.estado = estado;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }
public String getEstado() {
    return estado;
}

public String getNombreCliente() {
    return nombreCliente;
}

public void setSaldo(BigDecimal saldo) {
    this.saldo = saldo;
}

public void setEstado(String estado) {
    this.estado = estado;
}

public void setNombreCliente(String nombreCliente) {
    this.nombreCliente = nombreCliente;
}
    @Override
    public String toString() {
        return numeroCuenta + " - " + estado;
    }
}

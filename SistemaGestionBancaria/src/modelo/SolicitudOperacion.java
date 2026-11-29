/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.math.BigDecimal;

public class SolicitudOperacion {

    private int idSolicitud;
    private String tipo;
    private Integer cuentaOrigen;
    private Integer cuentaDestino;
    private BigDecimal monto;
    private String estado;
    private String resultado;
    private String hilo;

    public SolicitudOperacion(int idSolicitud, String tipo,
            Integer cuentaOrigen, Integer cuentaDestino,
            BigDecimal monto) {

        this.idSolicitud = idSolicitud;
        this.tipo = tipo;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.monto = monto;
        this.estado = "PENDIENTE";
        this.resultado = "";
        this.hilo = "";
    }

    public int getIdSolicitud() {
        return idSolicitud;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getCuentaOrigen() {
        return cuentaOrigen;
    }

    public Integer getCuentaDestino() {
        return cuentaDestino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public synchronized String getEstado() {
        return estado;
    }

    public synchronized void setEstado(String estado) {
        this.estado = estado;
    }

    public synchronized String getResultado() {
        return resultado;
    }

    public synchronized void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public synchronized String getHilo() {
        return hilo;
    }

    public synchronized void setHilo(String hilo) {
        this.hilo = hilo;
    }

    @Override
    public String toString() {
        return idSolicitud + " - " + tipo + " - " + getEstado();
    }
}

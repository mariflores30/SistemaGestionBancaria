/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import conexion.ConexionBD;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.CallableStatement;
import java.sql.Types;
import modelo.SolicitudOperacion;

public class OperacionDAO {

    private static final BigDecimal SALDO_MAXIMO =
            new BigDecimal("9999999999999.99");

    // esto procesa una operacino normalo
    public void procesarOperacion(SolicitudOperacion solicitud)throws SQLException { 
        procesarOperacion(solicitud, false);
    }

    // procesa una operación con opccion de simular un error
    public void procesarOperacion(SolicitudOperacion solicitud, boolean simularError) throws SQLException {
        if (solicitud == null) { 
            throw new IllegalArgumentException( "La solicitud es obligatoria.");
        }

        String tipo;
        try {
            tipo = validarSolicitud(solicitud, simularError);
        }catch(IllegalArgumentException e) {
            solicitud.setEstado("RECHAZADA");
            solicitud.setResultado(e.getMessage());
            throw e;
        }
        Integer idOrigen= solicitud.getCuentaOrigen();
        Integer idDestino= solicitud.getCuentaDestino();
        BigDecimal monto= solicitud.getMonto();

        try(Connection con= ConexionBD.getConnection()) {
            con.setAutoCommit(false);
       try {
           if(tipo.equals("DEPOSITO")){
              CuentaBloqueada destino= bloquearCuenta(con, idDestino);
              
            if(destino == null) { 
                throw new IllegalArgumentException("la cuenta de destino no existe");
            }

            if(!destino.estado.equals("ACTIVA")) {
                registrarRechazo(con, null, idDestino,tipo, monto,
                "la cuenta de destino esta cerrada.",solicitud);
                return;
            }
            BigDecimal nuevoSaldo = destino.saldo.add(monto);
            
            if(nuevoSaldo.compareTo(SALDO_MAXIMO)> 0) {
                registrarRechazo(con, null, idDestino, tipo, monto,
                "el saldo supera la capacidad permitida",solicitud);
                return;
            }
            actualizarSaldo(con, idDestino, nuevoSaldo);
           
           } else if(tipo.equals("RETIRO")){
               CuentaBloqueada origen =bloquearCuenta(con, idOrigen);
               
               if(origen ==null) {
                 throw new IllegalArgumentException("La cuenta de origen no existe.");
               }
               if(!origen.estado.equals("ACTIVA")) {
                   registrarRechazo(con, idOrigen, null,tipo, monto,
                   "la cuenta de origen está cerrada",solicitud);
                   return;
               }
               if(origen.saldo.compareTo(monto)< 0) {
                   registrarRechazo(con, idOrigen, null,tipo, monto,
                   "Fondos insuficientes",solicitud);
                    return;
               }
               BigDecimal nuevoSaldo= origen.saldo.subtract(monto);
               actualizarSaldo(con, idOrigen, nuevoSaldo);
               
           }else{
               CuentaBloqueada origen;
               CuentaBloqueada destino;
               
              //aquii bloquea las cuentas de manera ascendente
               if(idOrigen <idDestino){
                   origen = bloquearCuenta(con, idOrigen);
                   destino = bloquearCuenta(con, idDestino);
               
               }else{
                   destino = bloquearCuenta(con, idDestino);
                   origen = bloquearCuenta(con, idOrigen);
               }
               if(origen == null || destino == null) {
                   throw new IllegalArgumentException("Una de las cuentas no existe");
               }
               if(!origen.estado.equals("ACTIVA")) {
                   registrarRechazo(con, idOrigen, idDestino, tipo, monto,
                   "La cuenta origen esta cerrada",solicitud);
                    return;
               }
               if(!destino.estado.equals("ACTIVA")) {
                   registrarRechazo(con, idOrigen, idDestino,tipo, monto,
                   "La cuenta destino esta cerrada",solicitud);
                   return;
               }
               if(origen.saldo.compareTo(monto) < 0) {
                   registrarRechazo(con, idOrigen, idDestino,tipo, monto,
                   "Fondos insuficientes",solicitud);
                   return;
               }
               BigDecimal nuevoSaldoDestino =destino.saldo.add(monto);
               
               if(nuevoSaldoDestino.compareTo(SALDO_MAXIMO) > 0) {
                   registrarRechazo(con, idOrigen, idDestino,tipo, monto,
                   "El saldo de destino supera la capacidad permitida",solicitud);
                    return;
               }
               BigDecimal nuevoSaldoOrigen =origen.saldo.subtract(monto);
               actualizarSaldo(con, idOrigen, nuevoSaldoOrigen);

            // Simulación de error para comprobar rollback.
            if (simularError) {
                throw new SQLException( "Error simulado en la transferencia");
            }
            actualizarSaldo(con, idDestino, nuevoSaldoDestino);
           }

            // aqui registra el movimiento aplicado
            registrarMovimiento(con, idOrigen, idDestino,tipo, monto, "APLICADO","Operación realizada correctamente.");
            con.commit();
            solicitud.setEstado("APLICADA");
            solicitud.setResultado("Operación realizada correctamente");
       
       } catch(SQLException e) {
           con.rollback();
           throw e;
       
       } catch(IllegalArgumentException e) {
           con.rollback();
           solicitud.setEstado("RECHAZADA");
           solicitud.setResultado(e.getMessage());
           throw e;
       }
        }catch(SQLException e) {
            solicitud.setEstado("ERROR");
            solicitud.setResultado("Error técnico " + e.getMessage());
            throw e;
        }
    }

    // aqui se consulta y bloquea una cuenta
    private CuentaBloqueada bloquearCuenta(Connection con, int idCuenta) throws SQLException {
        String sql = "SELECT saldo, estado FROM cuentas " + "WHERE id_cuenta = ? FOR UPDATE";
        
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CuentaBloqueada(
                    rs.getBigDecimal("saldo"),
                    rs.getString("estado"));
                }
            }
        }
        return null;
    }

    // lo que hace es actualizar el estado de una cuenta
    private void actualizarSaldo(Connection con, int idCuenta,BigDecimal nuevoSaldo) throws SQLException {
        String sql = "UPDATE cuentas SET saldo = ? " + "WHERE id_cuenta = ? AND estado = 'ACTIVA'";
        
        try(PreparedStatement ps =con.prepareStatement(sql)){
            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idCuenta);
            
            if(ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar el saldo");
            }
        }
    }

    // aqui se registra un movimiento mediante el procedimiento almacenado
    private void registrarMovimiento(Connection con,Integer cuentaOrigen, Integer cuentaDestino,
        String tipo, BigDecimal monto, String estado,String detalle) throws SQLException {
        String sql = "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";
        
        try(CallableStatement cs =con.prepareCall(sql)) {
            if(cuentaOrigen == null) {
                cs.setNull(1, Types.INTEGER);
            }else {
                cs.setInt(1, cuentaOrigen);
            }

            if(cuentaDestino == null) {
                cs.setNull(2, Types.INTEGER);
            }else {
                cs.setInt(2, cuentaDestino);
            }
            cs.setString(3, tipo);
            cs.setBigDecimal(4, monto);
            cs.setString(5, estado);
            cs.setString(6, detalle);
            cs.execute();
        }
    }

    // Registrar una operación rechazada
    private void registrarRechazo(Connection con,Integer cuentaOrigen, Integer cuentaDestino,
            String tipo, BigDecimal monto, String detalle,SolicitudOperacion solicitud) throws SQLException {
        registrarMovimiento(con, cuentaOrigen, cuentaDestino,tipo, monto, "RECHAZADO", detalle);

        con.commit();
        solicitud.setEstado("RECHAZADA");
        solicitud.setResultado(detalle);
    }
    
    // Validacion d los datos de la solicitud
    private String validarSolicitud(SolicitudOperacion solicitud,boolean simularError) {
        String tipo =solicitud.getTipo();
        
        if(tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de operación es obligatorio");
        }

        tipo = tipo.trim().toUpperCase();
        BigDecimal monto = solicitud.getMonto();

        if(monto == null || monto.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        if(monto.scale() >2) {
            throw new IllegalArgumentException("El monto maximo es 2 decimales");
        }
        if(monto.compareTo(SALDO_MAXIMO) > 0){
            throw new IllegalArgumentException("El monto supera la capacidad permitida.");
        }
        if(tipo.equals("DEPOSITO")) {
            if(solicitud.getCuentaOrigen() != null || solicitud.getCuentaDestino() == null || solicitud.getCuentaDestino()<= 0) {
                throw new IllegalArgumentException("Datos incorrectos para el deposito");
            }

        }else if(tipo.equals("RETIRO")) {
            if(solicitud.getCuentaOrigen() == null|| solicitud.getCuentaOrigen() <= 0 || solicitud.getCuentaDestino() != null) {
                throw new IllegalArgumentException("Datos incorrectos para el retiro");
            }
            
        }else if(tipo.equals("TRANSFERENCIA")) {
            if(solicitud.getCuentaOrigen() == null
                    || solicitud.getCuentaDestino() == null
                    || solicitud.getCuentaOrigen() <= 0
                    || solicitud.getCuentaDestino() <= 0
                    || solicitud.getCuentaOrigen().equals(
            solicitud.getCuentaDestino())) {
                throw new IllegalArgumentException("Datos incorrectos para la transferencia");
            }
            
        }else{
            throw new IllegalArgumentException("Tipo de operación no válido");
        }
        if(simularError && !tipo.equals("TRANSFERENCIA")) {
            throw new IllegalArgumentException("La simulacion solo funciona con transferencias");
        }
        return tipo;
    }
    
    // Datos recuperados de la cuenta bloqueada.
    private static class CuentaBloqueada {
        private BigDecimal saldo;
        private String estado;

        public CuentaBloqueada(BigDecimal saldo, String estado) {
            this.saldo = saldo;
            this.estado = estado;
        }
    }
}
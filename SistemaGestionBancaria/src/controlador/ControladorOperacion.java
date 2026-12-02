/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.CuentaDAO;
import dao.OperacionDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import modelo.Cuenta;
import modelo.SolicitudOperacion;
import vista.PnlOperaciones;

public class ControladorOperacion {

    private final PnlOperaciones vista;
    private final CuentaDAO cuentaDAO;
    private final OperacionDAO operacionDAO;

    private ArrayList<Cuenta> listaCuentas;
    private ArrayList<Cuenta> cuentasActivas;
    private ArrayList<SolicitudOperacion> listaSolicitudes;

    private final ConcurrentLinkedQueue<SolicitudOperacion> colaSolicitudes;

    private CountDownLatch inicioPruebaConcurrencia;

    private int consecutivoSolicitud;
    private int trabajadoresFinalizados;
    private boolean procesandoSolicitudes;

    public ControladorOperacion(PnlOperaciones vista) {

        this.vista = vista;
        this.cuentaDAO = new CuentaDAO();
        this.operacionDAO = new OperacionDAO();

        this.listaCuentas = new ArrayList<>();
        this.cuentasActivas = new ArrayList<>();
        this.listaSolicitudes = new ArrayList<>();

        this.colaSolicitudes =
                new ConcurrentLinkedQueue<>();

        this.inicioPruebaConcurrencia = null;

        this.consecutivoSolicitud = 1;
        this.trabajadoresFinalizados = 0;
        this.procesandoSolicitudes = false;

        vista.cargarTiposOperacion();

        vista.getBtnEjecutar().addActionListener(
                e -> ejecutarOperacion());

        vista.getBtnAgregarSolicitud().addActionListener(
                e -> agregarSolicitud());

        vista.getBtnLimpiar().addActionListener(
                e -> limpiar());

        vista.getBtnEliminarSolicitud().addActionListener(
                e -> eliminarSolicitud());

        vista.getBtnProcesarSolicitudes().addActionListener(
                e -> procesarSolicitudes());

        vista.getCmbTipoOperacion().addActionListener(
                e -> actualizarCamposOperacion());

        cargarCuentas();
        actualizarCamposOperacion();
        actualizarTabla();
    }

    private void cargarCuentas() {

        try {

            listaCuentas = cuentaDAO.listar(0);

            cuentasActivas = new ArrayList<>();

            for (Cuenta cuenta : listaCuentas) {

                if ("ACTIVA".equals(cuenta.getEstado())) {
                    cuentasActivas.add(cuenta);
                }
            }

            vista.cargarCuentas(cuentasActivas);

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al consultar cuentas: " + e.getMessage());
        }
    }

    private void actualizarCamposOperacion() {

        Object seleccion =
                vista.getCmbTipoOperacion().getSelectedItem();

        if (seleccion != null) {

            vista.actualizarCamposOperacion(
                    seleccion.toString());
        }
    }

    private Integer obtenerIdCuenta(int indice) {

        if (indice <= 0 || indice - 1 >= cuentasActivas.size()) {
            return null;
        }

        return cuentasActivas.get(indice - 1).getIdCuenta();
    }

    private SolicitudOperacion crearSolicitud(int idSolicitud) {

        Object seleccion =
                vista.getCmbTipoOperacion().getSelectedItem();

        if (seleccion == null) {

            throw new IllegalArgumentException(
                    "Seleccione un tipo de operación.");
        }

        String tipo = seleccion.toString();

        String textoMonto =
                vista.getTxtMonto().getText().trim();

        if (textoMonto.equals("")) {

            throw new IllegalArgumentException(
                    "Ingrese el monto de la operación.");
        }

        BigDecimal monto;

        try {

            monto = new BigDecimal(textoMonto);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "El monto debe ser un número válido.");
        }

        if (monto.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero.");
        }

        if (monto.scale() > 2) {

            throw new IllegalArgumentException(
                    "El monto admite máximo dos decimales.");
        }

        Integer origen = null;
        Integer destino = null;

        if (tipo.equals("DEPOSITO")) {

            destino = obtenerIdCuenta(
                    vista.getCmbCuentaDestino().getSelectedIndex());

            if (destino == null) {

                throw new IllegalArgumentException(
                        "Seleccione una cuenta de destino.");
            }

        } else if (tipo.equals("RETIRO")) {

            origen = obtenerIdCuenta(
                    vista.getCmbCuentaOrigen().getSelectedIndex());

            if (origen == null) {

                throw new IllegalArgumentException(
                        "Seleccione una cuenta de origen.");
            }

        } else if (tipo.equals("TRANSFERENCIA")) {

            origen = obtenerIdCuenta(
                    vista.getCmbCuentaOrigen().getSelectedIndex());

            destino = obtenerIdCuenta(
                    vista.getCmbCuentaDestino().getSelectedIndex());

            if (origen == null || destino == null) {

                throw new IllegalArgumentException(
                        "Seleccione las cuentas de origen y destino.");
            }

            if (origen.equals(destino)) {

                throw new IllegalArgumentException(
                        "Las cuentas deben ser diferentes.");
            }

        } else {

            throw new IllegalArgumentException(
                    "Tipo de operación no válido.");
        }

        return new SolicitudOperacion(
                idSolicitud,
                tipo,
                origen,
                destino,
                monto);
    }

    private void ejecutarOperacion() {

        try {

            SolicitudOperacion solicitud =
                    crearSolicitud(0);

            boolean simularError =
                    vista.getChkSimularError().isSelected();

            if (simularError
                    && !solicitud.getTipo().equals("TRANSFERENCIA")) {

                throw new IllegalArgumentException(
                        "La simulación de error solo aplica "
                        + "a transferencias.");
            }

            try {

                operacionDAO.procesarOperacion(
                        solicitud, simularError);

                vista.mostrarMensaje(
                        solicitud.getResultado());

                cargarCuentas();

            } catch (SQLException e) {

                vista.mostrarMensaje(
                        solicitud.getResultado());
            }

            vista.limpiarFormulario();

        } catch (IllegalArgumentException e) {

            vista.mostrarMensaje(e.getMessage());
        }
    }

    private void agregarSolicitud() {

        if (vista.getChkSimularError().isSelected()) {

            vista.mostrarMensaje(
                    "La simulación de error solo aplica "
                    + "a transferencias individuales.");

            return;
        }

        try {

            SolicitudOperacion solicitud =
                    crearSolicitud(consecutivoSolicitud);

            listaSolicitudes.add(solicitud);

            consecutivoSolicitud++;

            actualizarTabla();

            vista.limpiarFormulario();

        } catch (IllegalArgumentException e) {

            vista.mostrarMensaje(e.getMessage());
        }
    }

    private void eliminarSolicitud() {

        int fila = vista.getTblSolicitudes().getSelectedRow();

        if (fila < 0) {

            vista.mostrarMensaje(
                    "Seleccione una solicitud de la tabla.");

            return;
        }

        fila = vista.getTblSolicitudes().convertRowIndexToModel(fila);

        if (fila >= listaSolicitudes.size()) {
            return;
        }

        SolicitudOperacion solicitud =
                listaSolicitudes.get(fila);

        if (!solicitud.getEstado().equals("PENDIENTE")) {

            vista.mostrarMensaje(
                    "Solo se pueden eliminar solicitudes pendientes.");

            return;
        }

        if (vista.confirmarEliminacion(
                "¿Desea eliminar esta solicitud?")) {

            listaSolicitudes.remove(fila);

            actualizarTabla();
        }
    }

    private void limpiar() {

        vista.limpiarFormulario();
    }

    private void actualizarTabla() {

        vista.mostrarSolicitudes(
                listaSolicitudes,
                listaCuentas);
    }

    private boolean esPruebaConcurrencia(
            ArrayList<SolicitudOperacion> pendientes) {

        if (pendientes.size() != 2) {
            return false;
        }

        SolicitudOperacion s1 = pendientes.get(0);
        SolicitudOperacion s2 = pendientes.get(1);

        if (!"RETIRO".equals(s1.getTipo())
                || !"RETIRO".equals(s2.getTipo())) {
            return false;
        }

        Integer cuentaOrigen = s1.getCuentaOrigen();

        if (cuentaOrigen == null
                || !cuentaOrigen.equals(s2.getCuentaOrigen())) {
            return false;
        }

        BigDecimal montoPrueba =
                new BigDecimal("10000");

        if (s1.getMonto().compareTo(montoPrueba) != 0
                || s2.getMonto().compareTo(montoPrueba) != 0) {
            return false;
        }

        for (Cuenta cuenta : listaCuentas) {

            if (cuenta.getIdCuenta() == cuentaOrigen
                    && "ACTIVA".equals(cuenta.getEstado())
                    && cuenta.getSaldo().compareTo(montoPrueba) == 0) {

                return true;
            }
        }

        return false;
    }

    private void procesarSolicitudes() {

        if (procesandoSolicitudes) {
            return;
        }

        ArrayList<SolicitudOperacion> pendientes =
                new ArrayList<>();

        for (SolicitudOperacion solicitud : listaSolicitudes) {

            if ("PENDIENTE".equals(solicitud.getEstado())) {
                pendientes.add(solicitud);
            }
        }

        if (pendientes.isEmpty()) {

            vista.mostrarMensaje(
                    "No existen solicitudes pendientes.");

            return;
        }

        colaSolicitudes.clear();
        colaSolicitudes.addAll(pendientes);

        if (esPruebaConcurrencia(pendientes)) {

            inicioPruebaConcurrencia =
                    new CountDownLatch(2);

        } else {

            inicioPruebaConcurrencia = null;
        }

        procesandoSolicitudes = true;
        trabajadoresFinalizados = 0;

        vista.habilitarControles(false);

        Runnable tarea1 = () -> procesarCola();
        Runnable tarea2 = () -> procesarCola();

        Thread hilo1 = new Thread(
                tarea1, "Trabajador-1");

        Thread hilo2 = new Thread(
                tarea2, "Trabajador-2");

        hilo1.start();
        hilo2.start();
    }

    private void procesarCola() {

        try {

            SolicitudOperacion solicitud;

            while ((solicitud = colaSolicitudes.poll()) != null) {

                solicitud.setEstado("PROCESANDO");

                solicitud.setHilo(
                        Thread.currentThread().getName());

                actualizarTablaDesdeHilo();

                CountDownLatch inicio =
                        inicioPruebaConcurrencia;

                if (inicio != null) {

                    inicio.countDown();

                    try {

                        if (!inicio.await(5, TimeUnit.SECONDS)) {

                            solicitud.setEstado("ERROR");

                            solicitud.setResultado(
                                    "No fue posible coordinar los hilos. "
                                    + "La operación no fue ejecutada.");

                            actualizarTablaDesdeHilo();

                            continue;
                        }

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        solicitud.setEstado("ERROR");

                        solicitud.setResultado(
                                "Procesamiento interrumpido. "
                                + "La operación no fue ejecutada.");

                        actualizarTablaDesdeHilo();

                        continue;
                    }
                }

                try {

                    operacionDAO.procesarOperacion(solicitud);

                } catch (IllegalArgumentException e) {

                    // El DAO establece el estado RECHAZADA.

                } catch (SQLException e) {

                    // El DAO establece el estado ERROR.
                }

                actualizarTablaDesdeHilo();
            }

        } finally {

            finalizarTrabajador();
        }
    }

    private void actualizarTablaDesdeHilo() {

        SwingUtilities.invokeLater(
                () -> actualizarTabla());
    }

    private synchronized void finalizarTrabajador() {

        trabajadoresFinalizados++;

        if (trabajadoresFinalizados == 2) {

            SwingUtilities.invokeLater(
                    () -> finalizarProcesamiento());
        }
    }

    private void finalizarProcesamiento() {

        procesandoSolicitudes = false;

        inicioPruebaConcurrencia = null;

        cargarCuentas();

        actualizarTabla();

        vista.habilitarControles(true);

        vista.mostrarMensaje(
                "El procesamiento de solicitudes ha finalizado.");
    }
}
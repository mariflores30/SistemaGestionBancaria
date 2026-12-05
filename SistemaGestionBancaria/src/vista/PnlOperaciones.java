/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Cuenta;
import modelo.SolicitudOperacion;

/**
 *
 * @author maria
 */
public class PnlOperaciones extends javax.swing.JPanel {

    /**
     * Creates new form PnlOperaciones
     */
    public PnlOperaciones() {
        initComponents();
    }
public javax.swing.JButton getBtnEjecutar() {
    return btnEjecutar;
}

public javax.swing.JButton getBtnAgregarSolicitud() {
    return btnAgregarSolicitud;
}

public javax.swing.JButton getBtnLimpiar() {
    return btnLimpiar;
}

public javax.swing.JButton getBtnEliminarSolicitud() {
    return btnEliminarSolicitud;
}

public javax.swing.JButton getBtnProcesarSolicitudes() {
    return btnProcesarSolicitudes;
}

public javax.swing.JComboBox<String> getCmbTipoOperacion() {
    return cmbTipoOperacion;
}

public javax.swing.JComboBox<String> getCmbCuentaOrigen() {
    return cmbCuentaOrigen;
}

public javax.swing.JComboBox<String> getCmbCuentaDestino() {
    return cmbCuentaDestino;
}

public javax.swing.JTextField getTxtMonto() {
    return txtMonto;
}

public javax.swing.JCheckBox getChkSimularError() {
    return chkSimularError;
}

public javax.swing.JTable getTblSolicitudes() {
    return tblSolicitudes;
}
public void cargarTiposOperacion() {

    cmbTipoOperacion.removeAllItems();

    cmbTipoOperacion.addItem("DEPOSITO");
    cmbTipoOperacion.addItem("RETIRO");
    cmbTipoOperacion.addItem("TRANSFERENCIA");
}
public void cargarCuentas(ArrayList<Cuenta> cuentas) {

    cmbCuentaOrigen.removeAllItems();
    cmbCuentaDestino.removeAllItems();

    cmbCuentaOrigen.addItem("Seleccione una cuenta");
    cmbCuentaDestino.addItem("Seleccione una cuenta");

    for (Cuenta cuenta : cuentas) {

        cmbCuentaOrigen.addItem(cuenta.getNumeroCuenta());
        cmbCuentaDestino.addItem(cuenta.getNumeroCuenta());
    }
}
public void actualizarCamposOperacion(String tipo) {

    boolean mostrarOrigen =
            tipo.equals("RETIRO") || tipo.equals("TRANSFERENCIA");

    boolean mostrarDestino =
            tipo.equals("DEPOSITO") || tipo.equals("TRANSFERENCIA");

    lblOrigen.setVisible(mostrarOrigen);
    cmbCuentaOrigen.setVisible(mostrarOrigen);

    lblDestino.setVisible(mostrarDestino);
    cmbCuentaDestino.setVisible(mostrarDestino);

    chkSimularError.setVisible(
            tipo.equals("TRANSFERENCIA"));

    if (!tipo.equals("TRANSFERENCIA")) {
        chkSimularError.setSelected(false);
    }

    revalidate();
    repaint();
}
public void mostrarSolicitudes(
        ArrayList<SolicitudOperacion> solicitudes,
        ArrayList<Cuenta> cuentas) {

    DefaultTableModel modelo =
            (DefaultTableModel) tblSolicitudes.getModel();

    modelo.setColumnIdentifiers(new Object[]{
        "ID", "Tipo", "Origen", "Destino",
        "Monto", "Estado", "Resultado", "Hilo"
    });

    modelo.setRowCount(0);

    for (SolicitudOperacion solicitud : solicitudes) {

        modelo.addRow(new Object[]{
            solicitud.getIdSolicitud(),
            solicitud.getTipo(),
            obtenerNumeroCuenta(
                    solicitud.getCuentaOrigen(), cuentas),
            obtenerNumeroCuenta(
                    solicitud.getCuentaDestino(), cuentas),
            "₡" + solicitud.getMonto().toPlainString(),
            solicitud.getEstado(),
            solicitud.getResultado(),
            solicitud.getHilo()
        });
    }
}

private String obtenerNumeroCuenta(
        Integer idCuenta, ArrayList<Cuenta> cuentas) {

    if (idCuenta == null) {
        return "-";
    }

    for (Cuenta cuenta : cuentas) {

        if (cuenta.getIdCuenta() == idCuenta) {
            return cuenta.getNumeroCuenta();
        }
    }

    return idCuenta.toString();
}
public void limpiarFormulario() {

    txtMonto.setText("");

    if (cmbCuentaOrigen.getItemCount() > 0) {
        cmbCuentaOrigen.setSelectedIndex(0);
    }

    if (cmbCuentaDestino.getItemCount() > 0) {
        cmbCuentaDestino.setSelectedIndex(0);
    }

    chkSimularError.setSelected(false);
}
public void mostrarMensaje(String mensaje) {

    JOptionPane.showMessageDialog(this, mensaje);
}

public boolean confirmarEliminacion(String mensaje) {

    int opcion = JOptionPane.showConfirmDialog(
            this,
            mensaje,
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
    );

    return opcion == JOptionPane.YES_OPTION;
}
public void habilitarControles(boolean habilitar) {

    cmbTipoOperacion.setEnabled(habilitar);
    cmbCuentaOrigen.setEnabled(habilitar);
    cmbCuentaDestino.setEnabled(habilitar);

    txtMonto.setEnabled(habilitar);
    chkSimularError.setEnabled(habilitar);

    btnEjecutar.setEnabled(habilitar);
    btnAgregarSolicitud.setEnabled(habilitar);
    btnLimpiar.setEnabled(habilitar);
    btnEliminarSolicitud.setEnabled(habilitar);
    btnProcesarSolicitudes.setEnabled(habilitar);
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblTipo = new javax.swing.JLabel();
        cmbTipoOperacion = new javax.swing.JComboBox<>();
        lblOrigen = new javax.swing.JLabel();
        cmbCuentaOrigen = new javax.swing.JComboBox<>();
        lblMonto = new javax.swing.JLabel();
        lblDestino = new javax.swing.JLabel();
        cmbCuentaDestino = new javax.swing.JComboBox<>();
        txtMonto = new javax.swing.JTextField();
        chkSimularError = new javax.swing.JCheckBox();
        btnEjecutar = new javax.swing.JButton();
        btnAgregarSolicitud = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblSolicitudes = new javax.swing.JLabel();
        scrollSolicitudes = new javax.swing.JScrollPane();
        tblSolicitudes = new javax.swing.JTable();
        btnEliminarSolicitud = new javax.swing.JButton();
        btnProcesarSolicitudes = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lblTitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblTitulo.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(23, 54, 84));
        lblTitulo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/recursos/transferencia.png"))); // NOI18N
        lblTitulo.setText("Operaciones bancarias");
        lblTitulo.setOpaque(true);

        lblTipo.setBackground(new java.awt.Color(255, 255, 255));
        lblTipo.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        lblTipo.setForeground(new java.awt.Color(32, 62, 94));
        lblTipo.setText("\tTipo de operación");
        lblTipo.setOpaque(true);

        cmbTipoOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblOrigen.setBackground(new java.awt.Color(255, 255, 255));
        lblOrigen.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        lblOrigen.setForeground(new java.awt.Color(32, 62, 94));
        lblOrigen.setText("Cuenta de origen");
        lblOrigen.setOpaque(true);

        cmbCuentaOrigen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblMonto.setBackground(new java.awt.Color(255, 255, 255));
        lblMonto.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        lblMonto.setForeground(new java.awt.Color(32, 62, 94));
        lblMonto.setText("Monto");
        lblMonto.setOpaque(true);

        lblDestino.setBackground(new java.awt.Color(255, 255, 255));
        lblDestino.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        lblDestino.setForeground(new java.awt.Color(32, 62, 94));
        lblDestino.setText("Cuenta de destino");
        lblDestino.setOpaque(true);

        cmbCuentaDestino.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        chkSimularError.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        chkSimularError.setForeground(new java.awt.Color(32, 62, 94));
        chkSimularError.setText("Simular error en transferencia");
        chkSimularError.addActionListener(this::chkSimularErrorActionPerformed);

        btnEjecutar.setBackground(new java.awt.Color(52, 88, 116));
        btnEjecutar.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        btnEjecutar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/recursos/ejecutar_24.png"))); // NOI18N
        btnEjecutar.setText("Ejecutar operación");
        btnEjecutar.addActionListener(this::btnEjecutarActionPerformed);

        btnAgregarSolicitud.setBackground(new java.awt.Color(52, 88, 116));
        btnAgregarSolicitud.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        btnAgregarSolicitud.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/recursos/agregar_solicitud_24.png"))); // NOI18N
        btnAgregarSolicitud.setText("Agregar solicitud");
        btnAgregarSolicitud.addActionListener(this::btnAgregarSolicitudActionPerformed);

        btnLimpiar.setBackground(new java.awt.Color(52, 88, 116));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/recursos/limpiar_32.png"))); // NOI18N
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        lblSolicitudes.setBackground(new java.awt.Color(255, 255, 255));
        lblSolicitudes.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblSolicitudes.setForeground(new java.awt.Color(23, 54, 84));
        lblSolicitudes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/recursos/deposito.png"))); // NOI18N
        lblSolicitudes.setText("\tProcesamiento automático de solicitudes");
        lblSolicitudes.setOpaque(true);

        tblSolicitudes.setBackground(new java.awt.Color(255, 255, 255));
        tblSolicitudes.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        tblSolicitudes.setForeground(new java.awt.Color(32, 62, 94));
        tblSolicitudes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tipo", "origen", "Destino", "Monto", "Estado"
            }
        ));
        tblSolicitudes.setGridColor(new java.awt.Color(220, 225, 230));
        scrollSolicitudes.setViewportView(tblSolicitudes);

        btnEliminarSolicitud.setBackground(new java.awt.Color(163, 63, 73));
        btnEliminarSolicitud.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        btnEliminarSolicitud.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/recursos/eliminar_24.png"))); // NOI18N
        btnEliminarSolicitud.setText("Eliminar solicitud");

        btnProcesarSolicitudes.setBackground(new java.awt.Color(52, 88, 116));
        btnProcesarSolicitudes.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        btnProcesarSolicitudes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/recursos/registrar_24.png"))); // NOI18N
        btnProcesarSolicitudes.setText("Procesar solicitudes");
        btnProcesarSolicitudes.addActionListener(this::btnProcesarSolicitudesActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(204, 204, 204)
                        .addComponent(lblMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(cmbTipoOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(chkSimularError))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(btnEjecutar)
                        .addGap(18, 18, 18)
                        .addComponent(btnAgregarSolicitud, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(lblSolicitudes))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(scrollSolicitudes, javax.swing.GroupLayout.PREFERRED_SIZE, 802, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbCuentaOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(30, 30, 30)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbCuentaDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(btnProcesarSolicitudes, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnEliminarSolicitud, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(9, 9, 9))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTipo)
                    .addComponent(lblMonto))
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipoOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblOrigen)
                        .addGap(84, 84, 84)
                        .addComponent(chkSimularError))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblDestino)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbCuentaDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbCuentaOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(74, 74, 74)))
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEjecutar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAgregarSolicitud, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblSolicitudes, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollSolicitudes, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnProcesarSolicitudes, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminarSolicitud, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnProcesarSolicitudesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProcesarSolicitudesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnProcesarSolicitudesActionPerformed

    private void btnEjecutarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEjecutarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEjecutarActionPerformed

    private void btnAgregarSolicitudActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarSolicitudActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAgregarSolicitudActionPerformed

    private void chkSimularErrorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSimularErrorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkSimularErrorActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarSolicitud;
    private javax.swing.JButton btnEjecutar;
    private javax.swing.JButton btnEliminarSolicitud;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnProcesarSolicitudes;
    private javax.swing.JCheckBox chkSimularError;
    private javax.swing.JComboBox<String> cmbCuentaDestino;
    private javax.swing.JComboBox<String> cmbCuentaOrigen;
    private javax.swing.JComboBox<String> cmbTipoOperacion;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblMonto;
    private javax.swing.JLabel lblOrigen;
    private javax.swing.JLabel lblSolicitudes;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JScrollPane scrollSolicitudes;
    private javax.swing.JTable tblSolicitudes;
    private javax.swing.JTextField txtMonto;
    // End of variables declaration//GEN-END:variables
}

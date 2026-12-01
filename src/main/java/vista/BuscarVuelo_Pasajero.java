package vista;

import controlador.PasajeroControlador;
import controlador.VueloControlador;
import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Pasajero;
import modelo.Vuelo;

/**
 * Clase que representa la interfaz gráfica para que los pasajeros busquen y
 * seleccionen vuelos disponibles según origen, destino y fecha, gestionando
 * además el registro y verificación previa del pasajero en el sistema.
 */
public class BuscarVuelo_Pasajero extends javax.swing.JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(BuscarVuelo_Pasajero.class.getName());

    private final VueloControlador controladorVuelo = new VueloControlador();
    private final PasajeroControlador controladorPasajero = new PasajeroControlador();
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
    private final DefaultTableModel modeloTabla = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;   // el pasajero solo puede elegir, no editar
        }
    };

    /**
     * Constructor de la ventana BuscarVuelo_Pasajero. Inicializa los
     * componentes, configura la interfaz visual, establece las columnas de la
     * tabla y carga las ciudades disponibles para la búsqueda.
     */
    public BuscarVuelo_Pasajero() {
        initComponents();
        Estilo.pantalla(getContentPane(), jPanel1, jPanel2);
        TableModelEqui.setDefaultEditor(Object.class, null);   // las tablas solo se modifican con EDITAR

        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55);

        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        modeloTabla.setColumnIdentifiers(new Object[]{
            "ID", "Número", "Origen", "Destino", "Fecha salida", "Hora", "Estado"
        });
        TableModelEqui.setModel(modeloTabla);

        cargarCiudades();
        dtcFecha.setDate(new java.util.Date());

        // ===== LISTENERS =====
        btnBuscar.addActionListener(ev -> buscarVuelos());
        btnSeleccionar.addActionListener(ev -> seleccionarVuelo());
        jButton1.addActionListener(ev -> consultarAerolineas());
    }

    /**
     * Carga las ciudades de origen y destino disponibles en los selectores
     * desplegables (ComboBox) consultando los datos desde el controlador de
     * vuelos.
     */
    private void cargarCiudades() {
        cbxOrigen.removeAllItems();
        cbxDestino.removeAllItems();
        cbxOrigen.addItem("Todas");
        cbxDestino.addItem("Todas");

        try {
            List<String> ciudades = controladorVuelo.listarCiudades();
            for (String ciudad : ciudades) {
                cbxOrigen.addItem(ciudad);
                cbxDestino.addItem(ciudad);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar las ciudades: " + ex.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarCiudades", ex);
        }
    }

    /**
     * Realiza la búsqueda de vuelos disponibles aplicando los filtros
     * seleccionados de origen, destino y fecha, y actualiza los resultados en
     * la tabla.
     */
    private void buscarVuelos() {
        modeloTabla.setRowCount(0);

        String origen = cbxOrigen.getSelectedItem() == null ? "" : cbxOrigen.getSelectedItem().toString();
        String destino = cbxDestino.getSelectedItem() == null ? "" : cbxDestino.getSelectedItem().toString();
        if (origen.equals("Todas")) {
            origen = "";
        }
        if (destino.equals("Todas")) {
            destino = "";
        }

        Date fecha = null;
        if (dtcFecha.getDate() != null) {
            fecha = new Date(dtcFecha.getDate().getTime());
        }

        if (origen.isEmpty() && destino.isEmpty() && fecha == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione al menos un criterio (origen, destino o fecha).");
            return;
        }

        try {
            List<Vuelo> vuelos = controladorVuelo.listarVuelosDisponibles(origen, destino, fecha);

            for (Vuelo v : vuelos) {
                modeloTabla.addRow(new Object[]{
                    v.getIdVuelo(),
                    v.getNumeroVuelo(),
                    v.getOrigenRuta(),
                    v.getDestinoRuta(),
                    v.getFechaSalida() != null ? formatoFecha.format(v.getFechaSalida()) : "",
                    v.getHoraSalida() != null ? v.getHoraSalida() : "",
                    v.getEstado()
                });
            }

            if (vuelos.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No se encontraron vuelos para la búsqueda.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al buscar vuelos: " + ex.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en buscarVuelos", ex);
        }
    }

    /**
     * Abre la ventana de consulta de aerolíneas para el pasajero en modo de
     * solo lectura, cerrando la ventana actual.
     */
    private void consultarAerolineas() {
        ConsultarAerolineas_Pasajero consulta = new ConsultarAerolineas_Pasajero();
        consulta.setVisible(true);
        consulta.setLocationRelativeTo(null);
        this.dispose();
    }

    /**
     * Valida la selección de un vuelo en la tabla, verifica su disponibilidad
     * actual, solicita el documento de identidad del pasajero y gestiona su
     * registro o el paso hacia la selección de asientos.
     */
    private void seleccionarVuelo() {
        int fila = TableModelEqui.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione primero un vuelo de la tabla");
            return;
        }

        Number idVuelo = (Number) modeloTabla.getValueAt(fila, 0);

        // El vuelo pudo haber salido mientras esta pantalla estaba abierta.
        try {
            controladorVuelo.verificarVentaAbierta(idVuelo.intValue());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Vuelo no disponible", JOptionPane.WARNING_MESSAGE);
            buscarVuelos();
            return;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al verificar el vuelo: " + ex.getMessage());
            return;
        }

        String documento = JOptionPane.showInputDialog(this,
                "Ingrese su número de documento:");
        if (documento == null) {
            return;
        }
        documento = documento.trim();
        if (documento.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar su número de documento");
            return;
        }

        try {
            Pasajero pasajero = controladorPasajero.buscarPasajeroPorDocumento(documento);

            if (pasajero == null) {
                int respuesta = JOptionPane.showConfirmDialog(this,
                        "No está registrado en el sistema.\n¿Desea registrarse para continuar la compra?",
                        "Registro de pasajero",
                        JOptionPane.YES_NO_OPTION);

                if (respuesta == JOptionPane.YES_OPTION) {
                    RegistrarPasajero registro = new RegistrarPasajero(idVuelo.intValue(), documento);
                    registro.setVisible(true);
                    registro.setLocationRelativeTo(null);
                    this.dispose();
                }
            } else {
                // Un pasajero solo puede ocupar un asiento por vuelo.
                try {
                    new controlador.ReservaControlador().verificarPasajeroSinAsiento(
                            pasajero.getIdPasajero(), idVuelo.intValue());
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Ya tiene asiento en este vuelo", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                JOptionPane.showMessageDialog(this,
                        "Bienvenido " + pasajero.getNombreCompleto()
                        + "\nYa está registrado. Continuando con la selección de asiento.");

                SeleccionarAsiento asientos = new SeleccionarAsiento(
                        idVuelo.intValue(),
                        pasajero.getIdPasajero(),
                        pasajero.getNombreCompleto()
                );
                asientos.setVisible(true);
                asientos.setLocationRelativeTo(null);
                this.dispose();
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al verificar el registro: " + ex.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en seleccionarVuelo", ex);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbxOrigen = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cbxDestino = new javax.swing.JComboBox<>();
        btnSeleccionar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableModelEqui = new javax.swing.JTable();
        btnVolver = new javax.swing.JButton();
        dtcFecha = new com.toedter.calendar.JDateChooser();
        btnBuscar = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("VUELOS");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(363, 363, 363)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(635, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addComponent(jLabel1)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(224, 225, 221));

        jLabel2.setText("Origen:");

        cbxOrigen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setText("Destino:");

        jLabel4.setText("Fecha de salida:");

        cbxDestino.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbxDestino.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxDestinoActionPerformed(evt);
            }
        });

        btnSeleccionar.setText("SELECCIONAR VUELO");

        TableModelEqui.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(TableModelEqui);

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        btnBuscar.setText("BUSCAR");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("VUELOS DISPONIBLES");

        jButton1.setText("Consultar Aerolineas");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnVolver))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(67, 67, 67)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jButton1)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 60, Short.MAX_VALUE)
                                    .addComponent(btnBuscar))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(cbxOrigen, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(cbxDestino, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(dtcFecha, javax.swing.GroupLayout.DEFAULT_SIZE, 147, Short.MAX_VALUE))))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(365, 365, 365)
                        .addComponent(btnSeleccionar))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(349, 349, 349)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(412, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnVolver)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(cbxOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(cbxDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(26, 26, 26)
                        .addComponent(jLabel4))
                    .addComponent(dtcFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBuscar)
                    .addComponent(jButton1))
                .addGap(36, 36, 36)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSeleccionar)
                .addGap(41, 41, 41))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbxDestinoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxDestinoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxDestinoActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        MenuPrincipal menu = new MenuPrincipal();
        menu.setVisible(true);
        menu.setLocationRelativeTo(null);
        this.dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(BuscarVuelo_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(BuscarVuelo_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(BuscarVuelo_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(BuscarVuelo_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new BuscarVuelo_Pasajero().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TableModelEqui;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnSeleccionar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbxDestino;
    private javax.swing.JComboBox<String> cbxOrigen;
    private com.toedter.calendar.JDateChooser dtcFecha;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}

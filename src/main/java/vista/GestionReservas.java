package vista;

// Importación de DefaultTableModel para administrar las filas y columnas de las tablas visuales
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla de gestión y consulta de reservas de vuelos.
 *
 * @author Mrneg
 */
// Declaración de la clase pública GestionReservas que extiende de JFrame (ventana principal)
public class GestionReservas extends javax.swing.JFrame {

    // Creación del modelo de la tabla para administrar sus registros y columnas de forma dinámica
    DefaultTableModel modeloTabla = new DefaultTableModel();

    // Instancia del controlador de reservas utilizando la ruta completa del paquete para interactuar con la capa de datos
    private final controlador.ReservaControlador controlador = new controlador.ReservaControlador();

    // Constructor de la clase GestionReservas
    public GestionReservas() {
        // Inicializa todos los componentes gráficos autogenerados por el entorno visual
        initComponents();
        // Aplica el diseño corporativo organizando los campos de la interfaz en dos columnas independientes mediante Estilo
        Estilo.pantalla(getContentPane(), JPanelTitulo, null,
                new java.awt.Component[]{jLabel9, jLabel1, txtDocumento, btnConsultar, jLabel2, txtNomPasajero},
                new java.awt.Component[]{jLabel10, jLabel3, txtNumero, jLabel4, txtRuta, jLabel5, txtFecha, jLabel6, txtHora, jLabel7, txtAvion});
        // Desactiva la edición directa de celdas en la tabla; los registros solo se consultan o seleccionan
        TableModel.setDefaultEditor(Object.class, null);   // las tablas solo se modifican con EDITAR

        // Define las dimensiones fijas de la ventana (1100 píxeles de ancho por 700 de alto)
        setSize(1100, 700);
        // Centra la ventana en la pantalla del monitor
        setLocationRelativeTo(null);
        // Evita que la ventana pueda ser redimensionada por el usuario
        setResizable(false);

        // Define los nombres de las columnas que contendrá la tabla de reservas
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Pasajero", "Vuelo", "Asiento", "Fecha", "Estado"});
        // Asigna el modelo de tabla configurado al componente visual JTable
        TableModel.setModel(modeloTabla);

        // Vincula el botón consultar con su respectiva expresión lambda
        btnConsultar.addActionListener(e -> consultar());
        // Vincula el botón buscar para filtrar las reservas en la tabla según el texto ingresado
        btnBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText().trim()));

        cargarTabla(""); // al abrir la ventana, carga todas las reservas
    }

    /**
     * Carga y lista los registros de reservas en la tabla aplicando un filtro
     * opcional.
     *
     * @param filtro Texto de búsqueda o filtro a aplicar.
     */
    private void cargarTabla(String filtro) {

        try {

            // Obtiene la lista de reservas desde el controlador utilizando el filtro especificado
            java.util.List<modelo.Reserva> reservas = controlador.listar(filtro);

            // Limpia las filas actuales de la tabla sin perder las definiciones de las columnas
            modeloTabla.setRowCount(0); // limpia las filas sin perder las columnas

            // Recorre cada objeto de reserva obtenido y agrega una nueva fila al modelo de la tabla
            for (modelo.Reserva r : reservas) {
                modeloTabla.addRow(new Object[]{
                    r.getIdReserva(),
                    r.getNombrePasajero(),
                    r.getNumeroVuelo(),
                    r.getNumeroAsiento() != null ? r.getNumeroAsiento() : "N/A",
                    r.getFechaReserva(),
                    r.getEstadoReserva()
                });
            }

        } catch (java.sql.SQLException e) {
            // Muestra un mensaje emergente si ocurre un error de base de datos al cargar las reservas
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Error cargando las reservas:\n" + e.getMessage());
        }
    }

    /**
     * Consulta los datos de la reserva de un pasajero buscando por su número de
     * documento.
     */
    private void consultar() {

        // Obtiene el texto ingresado en el campo de documento y elimina espacios sobrantes
        String documento = txtDocumento.getText().trim();

        // Valida que el campo de documento no esté vacío
        if (documento.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Ingrese el número de documento del pasajero.");
            return;
        }

        try {

            // Solicita al controlador la lista de reservas asociadas al documento del pasajero
            java.util.List<modelo.Reserva> reservas
                    = controlador.listarPorDocumentoPasajero(documento);

            // Valida si la lista de reservas está vacía
            if (reservas.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "No se encontraron reservas para el documento " + documento + ".");
                // Limpia los campos del formulario si no hay resultados
                limpiarCampos();
                return;
            }

            // Si el pasajero tiene varias reservas, se muestra la más reciente (la lista ya viene ordenada por idreserva DESC).
            modelo.Reserva r = reservas.get(0);

            // Rellena los campos de texto del formulario con la información obtenida de la reserva
            txtNomPasajero.setText(r.getNombrePasajero());
            txtNumero.setText(r.getNumeroVuelo());
            txtRuta.setText(r.getOrigenRuta() + " - " + r.getDestinoRuta());
            txtFecha.setText(String.valueOf(r.getFechaSalida()));
            txtHora.setText(r.getHoraSalida());
            txtAvion.setText(r.getModeloAvion());

            // Si el pasajero posee más de una reserva, muestra un aviso informativo al usuario
            if (reservas.size() > 1) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Este pasajero tiene " + reservas.size()
                        + " reservas. Se muestra la más reciente.");
            }

        } catch (java.sql.SQLException e) {
            // Muestra un mensaje de error si ocurre un fallo en la consulta SQL
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Error consultando la reserva:\n" + e.getMessage());
        }
    }

    /**
     * Restablece y vacía todos los campos de texto del formulario de
     * información.
     */
    private void limpiarCampos() {
        txtNomPasajero.setText("");
        txtNumero.setText("");
        txtRuta.setText("");
        txtFecha.setText("");
        txtHora.setText("");
        txtAvion.setText("");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txtDocumento = new javax.swing.JTextField();
        btnConsultar = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtNomPasajero = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        txtFecha = new javax.swing.JTextField();
        txtRuta = new javax.swing.JTextField();
        txtHora = new javax.swing.JTextField();
        txtAvion = new javax.swing.JTextField();
        JPanelTitulo = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        btnVolver = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableModel = new javax.swing.JTable();
        btnBuscar = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Documento:");

        btnConsultar.setText("Consultar");

        jLabel2.setText("Nombre pasajero:");

        jLabel3.setText("Numero:");

        jLabel4.setText("Ruta:");

        jLabel5.setText("Fecha:");

        jLabel6.setText("Hora:");

        jLabel7.setText("Avion:");

        JPanelTitulo.setBackground(new java.awt.Color(27, 38, 59));
        JPanelTitulo.setForeground(new java.awt.Color(27, 38, 59));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setText("GESTION DE RESERVAS");

        javax.swing.GroupLayout JPanelTituloLayout = new javax.swing.GroupLayout(JPanelTitulo);
        JPanelTitulo.setLayout(JPanelTituloLayout);
        JPanelTituloLayout.setHorizontalGroup(
            JPanelTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTituloLayout.createSequentialGroup()
                .addGap(306, 306, 306)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(278, Short.MAX_VALUE))
        );
        JPanelTituloLayout.setVerticalGroup(
            JPanelTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTituloLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("INFORMACION DEL PASAJERO");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("INFORMACION DEL VUELO");

        TableModel.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(TableModel);

        btnBuscar.setText("BUSCAR");

        jLabel11.setText("Buscar:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(JPanelTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnVolver))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(118, 118, 118)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtNomPasajero)
                                    .addComponent(txtDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jLabel9))
                        .addGap(132, 132, 132)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtRuta, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtAvion, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtHora, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnBuscar))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(JPanelTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnVolver)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10))
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnConsultar)
                    .addComponent(jLabel4)
                    .addComponent(txtRuta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNomPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtAvion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(7, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        Administrador panel = new Administrador();
        panel.setVisible(true);
        panel.setLocationRelativeTo(null);

        this.dispose();

    }//GEN-LAST:event_btnVolverActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(GestionReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionReservas().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel JPanelTitulo;
    private javax.swing.JTable TableModel;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnConsultar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtAvion;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtHora;
    private javax.swing.JTextField txtNomPasajero;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtRuta;
    // End of variables declaration//GEN-END:variables
}

package vista;

// Importación de las librerías de controladores, eventos, SQL y componentes gráficos Swing
import controlador.AeropuertoControlador;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Aeropuerto;

/**
 * Ventana de administración orientada a la gestión integral de aeropuertos
 * (CRUD). Permite al administrador registrar nuevos aeropuertos especificando
 * su código IATA y nombre, modificarlos, eliminarlos del sistema y visualizar
 * la lista completa de registros mediante una tabla interactiva.
 */
public class CrearAeropuerto extends javax.swing.JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(CrearAeropuerto.class.getName());

    // Modelo de la tabla para gestionar dinámicamente las filas, columnas y datos de los aeropuertos
    DefaultTableModel modeloTabla = new DefaultTableModel();

    // Instancia del controlador para manejar la lógica de negocio y las peticiones a la base de datos de aeropuertos
    private final AeropuertoControlador controlador = new AeropuertoControlador();

    // Variable para almacenar el identificador único del aeropuerto seleccionado en la tabla (-1 si no hay selección)
    private int idSeleccionado = -1;

    /**
     * Constructor de la ventana {@code CrearAeropuerto}. Configura los aspectos
     * visuales, dimensiones, posición, validaciones de los campos de texto,
     * bloqueo de edición directa en celdas de la tabla, y enlaza los eventos
     * (listeners) de los botones y clics.
     */
    public CrearAeropuerto() {
        initComponents();
        Estilo.pantalla(getContentPane(), jPanel1, jPanel2);
        Validar.soloLetras(txtPasajero, txtPasajero1);
        TableRuta.setDefaultEditor(Object.class, null);   // Las tablas solo se modifican mediante las opciones de selección/edición explícitas

        // Agrega el logotipo institucional en el título de la ventana
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55);

        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // Define las columnas del modelo de la tabla de aeropuertos
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Codigo iata", "Nombre_aeropuerto"});
        TableRuta.setModel(modeloTabla);

        // Carga inicial de los datos de aeropuertos desde la base de datos
        cargarAeropuertos();

        // ==========================================
        // GESTIÓN DE EVENTOS (LISTENERS)
        // ==========================================
        btnGuardar.addActionListener(ev -> guardarAeropuerto());
        btnEditar.addActionListener(ev -> editarAeropuerto());
        btnEliminar.addActionListener(ev -> eliminarAeropuerto());
        btnLimpiar.addActionListener(ev -> limpiarCampos());

        // Evento de clic sobre la tabla para seleccionar un aeropuerto y cargar su información en los campos de texto
        TableRuta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = TableRuta.getSelectedRow();
                if (fila == -1) {
                    return;
                }

                // Captura el ID único del aeropuerto seleccionado en la fila
                idSeleccionado = Integer.parseInt(
                        modeloTabla.getValueAt(fila, 0).toString()
                );

                // Carga el código IATA y el nombre del aeropuerto en sus respectivos campos de texto
                txtPasajero1.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtPasajero.setText(modeloTabla.getValueAt(fila, 2).toString());
            }
        });
    }

    /**
     * Consulta y lista todos los aeropuertos registrados en el sistema,
     * limpiando el modelo de la tabla y poblándola nuevamente con los registros
     * actualizados.
     */
    private void cargarAeropuertos() {
        modeloTabla.setRowCount(0);

        try {
            List<Aeropuerto> aeropuertos = controlador.listar();

            for (Aeropuerto a : aeropuertos) {
                modeloTabla.addRow(new Object[]{
                    a.getIdAeropuerto(),
                    a.getIata(),
                    a.getNombre()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar aeropuertos: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarAeropuertos", e);
        }
    }

    /**
     * Captura la información de los campos de texto, valida los datos y
     * solicita al controlador el registro de un nuevo aeropuerto en el sistema.
     * Limpia los campos y actualiza la tabla si es exitoso.
     */
    private void guardarAeropuerto() {
        try {
            controlador.crear(txtPasajero1.getText().trim(), txtPasajero.getText().trim());

            JOptionPane.showMessageDialog(this, "Aeropuerto guardado correctamente");

            limpiarCampos();
            cargarAeropuertos();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar aeropuerto: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarAeropuerto", e);
        }
    }

    /**
     * Valida que se haya seleccionado previamente un aeropuerto de la tabla y
     * actualiza sus datos en el sistema utilizando la información modificada en
     * los campos de texto.
     */
    private void editarAeropuerto() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un aeropuerto de la tabla");
            return;
        }

        try {
            controlador.actualizar(idSeleccionado,
                    txtPasajero1.getText().trim(), txtPasajero.getText().trim());

            JOptionPane.showMessageDialog(this, "Aeropuerto actualizado correctamente");

            limpiarCampos();
            cargarAeropuertos();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al editar aeropuerto: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarAeropuerto", e);
        }
    }

    /**
     * Solicita confirmación al usuario y procede a eliminar del sistema el
     * aeropuerto seleccionado, previa validación de que no posea rutas o
     * dependencias asociadas.
     */
    private void eliminarAeropuerto() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un aeropuerto de la tabla");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar este aeropuerto?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controlador.eliminar(idSeleccionado);

            JOptionPane.showMessageDialog(this, "Aeropuerto eliminado correctamente");

            limpiarCampos();
            cargarAeropuertos();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar aeropuerto. Verifique que no tenga rutas asociadas.\n"
                    + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarAeropuerto", e);
        }
    }

    /**
     * Restablece los campos de texto a vacíos, limpia la selección activa de la
     * tabla y reinicia la variable de ID seleccionado a su estado inicial (-1).
     */
    private void limpiarCampos() {
        idSeleccionado = -1;
        txtPasajero1.setText("");
        txtPasajero.setText("");
        TableRuta.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtPasajero = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableRuta = new javax.swing.JTable();
        btnVolver = new javax.swing.JButton();
        txtPasajero1 = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("CREAR AEROPUERTO");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addContainerGap(44, Short.MAX_VALUE)
                                .addComponent(jLabel1)
                                .addGap(40, 40, 40))
        );

        jPanel2.setBackground(new java.awt.Color(224, 225, 221));

        jLabel2.setText("Codigo IATA:");

        jLabel3.setText("Nombre del aeropuerto:");

        btnGuardar.setText("GUARDAR");

        btnEditar.setText("EDITAR");

        btnEliminar.setText("ELIMINAR");

        btnLimpiar.setText("LIMPIAR");

        TableRuta.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{
                    {null, null, null, null},
                    {null, null, null, null},
                    {null, null, null, null},
                    {null, null, null, null}
                },
                new String[]{
                    "Title 1", "Title 2", "Title 3", "Title 4"
                }
        ));
        jScrollPane1.setViewportView(TableRuta);

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        txtPasajero1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPasajero1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                                .addContainerGap(41, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                                .addComponent(btnVolver)
                                                .addContainerGap())
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                                .addComponent(btnGuardar)
                                                                .addGap(42, 42, 42)
                                                                .addComponent(btnEditar)
                                                                .addGap(43, 43, 43)
                                                                .addComponent(btnEliminar)
                                                                .addGap(35, 35, 35)
                                                                .addComponent(btnLimpiar))
                                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                        .addComponent(jLabel3))
                                                                .addGap(22, 22, 22)
                                                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                                        .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                        .addComponent(txtPasajero1, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                                .addGap(109, 109, 109))))
        );
        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(btnVolver)
                                .addGap(41, 41, 41)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel2)
                                        .addComponent(txtPasajero1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(34, 34, 34)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel3)
                                        .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(66, 66, 66)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(btnGuardar)
                                        .addComponent(btnEditar)
                                        .addComponent(btnEliminar)
                                        .addComponent(btnLimpiar))
                                .addGap(37, 37, 37)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(105, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(1, 1, 1)
                                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap())
        );

        pack();
    }// </editor-fold>

    /**
     * Maneja el evento del botón Volver, cerrando la ventana actual de
     * administración de aeropuertos y regresando al panel principal del
     * administrador.
     *
     * @param evt Evento de acción del botón.
     */
    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {
        Administrador panel = new Administrador();
        panel.setVisible(true);
        panel.setLocationRelativeTo(null);

        this.dispose();
    }

    /**
     * Método auxiliar para el evento del campo de texto de código IATA.
     *
     * @param evt Evento de acción del campo de texto.
     */
    private void txtPasajero1ActionPerformed(java.awt.event.ActionEvent evt) {

    }

    /**
     * Método principal (main) para iniciar y ejecutar la aplicación de forma
     * independiente instanciando y mostrando la ventana de creación y gestión
     * de aeropuertos.
     *
     * @param args Argumentos de la línea de comandos.
     */
    public static void main(String args[]) {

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
            java.util.logging.Logger.getLogger(CrearAeropuerto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CrearAeropuerto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CrearAeropuerto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CrearAeropuerto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CrearAeropuerto().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify                     
    private javax.swing.JTable TableRuta;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtPasajero;
    private javax.swing.JTextField txtPasajero1;
    // End of variables declaration                   
}

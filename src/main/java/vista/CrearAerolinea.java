/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

// Importación de las librerías necesarias de controladores, eventos, SQL y componentes gráficos Swing
import controlador.AerolineaControlador;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Aerolinea;

/**
 * Ventana de administración orientada al manejo integral de aerolíneas (CRUD).
 * Permite al administrador registrar nuevas aerolíneas, modificar sus datos
 * existentes, eliminarlas del sistema y visualizar de forma dinámica sus
 * logotipos oficiales junto con una tabla resumen que lista todos los registros
 * disponibles.
 *
 * @author Mrneg
 */
public class CrearAerolinea extends javax.swing.JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(CrearAerolinea.class.getName());

    // Modelo de la tabla para gestionar dinámicamente las filas, columnas y datos de las aerolíneas
    DefaultTableModel modeloTabla = new DefaultTableModel();

    // Instancia del controlador para gestionar la lógica de negocio y las peticiones a la base de datos
    private final AerolineaControlador controlador = new AerolineaControlador();

    // Variable para almacenar el identificador único de la aerolínea seleccionada en la tabla (-1 si ninguna está seleccionada)
    private int idSeleccionado = -1;

    /**
     * Constructor de la ventana {@code CrearAerolinea}. Configura los aspectos
     * visuales, dimensiones, posición, validaciones de campos de texto, bloqueo
     * de edición directa en celdas de la tabla, y enlaza los eventos
     * (listeners) de los botones y clics.
     */
    public CrearAerolinea() {
        initComponents();
        Estilo.pantalla(getContentPane(), jPanel1, jPanel2);
        Validar.soloLetras(txtPasajero, txtPasajero1);
        TableAero.setDefaultEditor(Object.class, null);   // Las tablas solo se modifican mediante las opciones de selección/edición explícitas

        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // Agrega el logotipo institucional en el título de la ventana
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55);

        // Define las columnas de la tabla de aerolíneas
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Nombre_aerolinea", "Pais_origen"});
        TableAero.setModel(modeloTabla);

        // Carga inicial de los datos de aerolíneas desde la base de datos
        cargarAerolineas();

        // ==========================================
        // GESTIÓN DE EVENTOS (LISTENERS)
        // ==========================================
        btnGuardar.addActionListener(ev -> guardarAerolinea());
        btnEditar.addActionListener(ev -> editarAerolinea());
        btnEliminar.addActionListener(ev -> eliminarAerolinea());
        btnLimpiar.addActionListener(ev -> limpiarCampos());

        // Evento de clic sobre la tabla para seleccionar una aerolínea y cargar su información en los campos y logotipo
        TableAero.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = TableAero.getSelectedRow();
                if (fila == -1) {
                    return;
                }

                // Captura el ID único de la aerolínea seleccionada en la fila
                idSeleccionado = Integer.parseInt(
                        modeloTabla.getValueAt(fila, 0).toString()
                );

                // Carga el nombre y el país de origen en sus respectivos campos de texto
                txtPasajero1.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtPasajero.setText(modeloTabla.getValueAt(fila, 2).toString());

                // Actualiza y muestra el logotipo corporativo correspondiente a la aerolínea seleccionada
                mostrarLogo(modeloTabla.getValueAt(fila, 1).toString());
            }
        });
    }

    /**
     * Carga y muestra el logotipo oficial correspondiente a la aerolínea
     * especificada, ajustándolo a las dimensiones requeridas dentro del
     * componente visual.
     *
     * @param nombreAerolinea Nombre de la aerolínea para buscar su archivo
     * gráfico asociado.
     */
    private void mostrarLogo(String nombreAerolinea) {
        lblLogo.setIcon(RecursosImagen.imagenAerolinea(nombreAerolinea, 160, 110));
        lblLogo.setText("");
    }

    /**
     * Consulta y lista todas las aerolíneas registradas en el sistema,
     * limpiando el modelo de la tabla y poblándola nuevamente con los registros
     * actualizados.
     */
    private void cargarAerolineas() {
        modeloTabla.setRowCount(0);

        try {
            List<Aerolinea> aerolineas = controlador.listar();

            for (Aerolinea a : aerolineas) {
                modeloTabla.addRow(new Object[]{
                    a.getIdAerolinea(),
                    a.getNombreAerolinea(),
                    a.getPaisOrigen()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar aerolíneas: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarAerolineas", e);
        }
    }

    /**
     * Captura la información de los campos de texto, valida los datos y
     * solicita al controlador el registro de una nueva aerolínea en el sistema.
     * Limpia los campos y actualiza la tabla si es exitoso.
     */
    private void guardarAerolinea() {
        try {
            controlador.crear(txtPasajero1.getText().trim(), txtPasajero.getText().trim());

            JOptionPane.showMessageDialog(this, "Aerolínea guardada correctamente");

            limpiarCampos();
            cargarAerolineas();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar aerolínea: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarAerolinea", e);
        }
    }

    /**
     * Valida que se haya seleccionado previamente una aerolínea de la tabla y
     * actualiza sus datos en el sistema utilizando la información modificada en
     * los campos de texto.
     */
    private void editarAerolinea() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una aerolínea de la tabla");
            return;
        }

        try {
            controlador.actualizar(idSeleccionado,
                    txtPasajero1.getText().trim(), txtPasajero.getText().trim());

            JOptionPane.showMessageDialog(this, "Aerolínea actualizada correctamente");

            limpiarCampos();
            cargarAerolineas();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al editar aerolínea: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarAerolinea", e);
        }
    }

    /**
     * Solicita confirmación al usuario y procede a eliminar del sistema la
     * aerolínea seleccionada, previa validación de que no posea aviones o
     * dependencias asociadas.
     */
    private void eliminarAerolinea() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una aerolínea de la tabla");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar esta aerolínea?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controlador.eliminar(idSeleccionado);

            JOptionPane.showMessageDialog(this, "Aerolínea eliminada correctamente");

            limpiarCampos();
            cargarAerolineas();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar aerolínea. Verifique que no tenga aviones asociados.\n"
                    + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarAerolinea", e);
        }
    }

    /**
     * Restablece los campos de texto a vacíos, limpia la selección activa de la
     * tabla, reinicia la variable de ID seleccionado a su estado inicial (-1) y
     * restablece el logotipo por defecto.
     */
    private void limpiarCampos() {
        idSeleccionado = -1;
        txtPasajero1.setText("");
        txtPasajero.setText("");
        lblLogo.setIcon(null);
        lblLogo.setText("Seleccione una aerolínea");
        TableAero.clearSelection();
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
        TableAero = new javax.swing.JTable();
        btnVolver = new javax.swing.JButton();
        txtPasajero1 = new javax.swing.JTextField();
        lblLogo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("CREAR AEROLINEA");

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

        jLabel2.setText("Nombre aerolinea:");

        jLabel3.setText("Pais de origen:");

        btnGuardar.setText("GUARDAR");

        btnEditar.setText("EDITAR");

        btnEliminar.setText("ELIMINAR");

        btnLimpiar.setText("LIMPIAR");

        TableAero.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(TableAero);

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(27, 38, 59)));
        lblLogo.setText("Seleccione una aerolínea");
        lblLogo.setPreferredSize(new java.awt.Dimension(180, 120));
        lblLogo.setFont(new java.awt.Font("Segoe UI", 0, 12));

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
                                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                                .addGap(18, 18, 18)
                                                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                                        .addComponent(txtPasajero1, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                        .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                                .addComponent(lblLogo))
                                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                                .addComponent(btnGuardar)
                                                                .addGap(42, 42, 42)
                                                                .addComponent(btnEditar)
                                                                .addGap(43, 43, 43)
                                                                .addComponent(btnEliminar)
                                                                .addGap(35, 35, 35)
                                                                .addComponent(btnLimpiar)))))
                                .addContainerGap(36, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(btnVolver)
                                .addGap(84, 84, 84)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel2)
                                        .addComponent(txtPasajero1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(34, 34, 34)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel3)
                                        .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 71, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(btnGuardar)
                                        .addComponent(btnEditar)
                                        .addComponent(btnEliminar)
                                        .addComponent(btnLimpiar))
                                .addGap(37, 37, 37)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblLogo))
                                .addGap(58, 58, 58))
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
                                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Maneja el evento del botón Volver, cerrando la ventana actual de
     * administración de aerolíneas y regresando al panel principal del
     * administrador.
     *
     * @param evt Evento de acción del botón.
     */
    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        Administrador panel = new Administrador();
        panel.setVisible(true);
        panel.setLocationRelativeTo(null);

        this.dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    /**
     * Método principal (main) para iniciar y ejecutar la aplicación de forma
     * independiente instanciando y mostrando la ventana de creación y gestión
     * de aerolíneas.
     *
     * @param args Argumentos de la línea de comandos.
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
            java.util.logging.Logger.getLogger(CrearAerolinea.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CrearAerolinea.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CrearAerolinea.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CrearAerolinea.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CrearAerolinea().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify                     
    private javax.swing.JTable TableAero;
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
    private javax.swing.JLabel lblLogo;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtPasajero;
    private javax.swing.JTextField txtPasajero1;
    // End of variables declaration                   
}

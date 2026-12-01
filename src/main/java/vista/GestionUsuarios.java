// Declaración del paquete al que pertenece esta clase dentro de la arquitectura del proyecto
package vista;

// Importación del controlador para la gestión de la lógica de negocio de los usuarios
import controlador.UsuarioControlador;
// Importación de MouseAdapter para manejar eventos del ratón de forma simplificada
import java.awt.event.MouseAdapter;
// Importación de MouseEvent para obtener información de los clics del ratón
import java.awt.event.MouseEvent;
// Importación de la clase SQLException para el manejo de excepciones de base de datos
import java.sql.SQLException;
// Importación de la interfaz List para el manejo de colecciones de datos
import java.util.List;
// Importación de JOptionPane para mostrar cuadros de diálogo y mensajes emergentes
import javax.swing.JOptionPane;
// Importación de DefaultTableModel para gestionar los datos y columnas de las tablas (JTable)
import javax.swing.table.DefaultTableModel;
// Importación de la clase modelo Usuario
import modelo.Usuario;

/**
 * Pantalla de gestión de usuarios (crear, editar, eliminar y listar).
 *
 * @author Mrneg
 */
// Declaración de la clase pública GestionUsuarios que extiende de JFrame (ventana principal)
public class GestionUsuarios extends javax.swing.JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(GestionUsuarios.class.getName());

    // Creación del modelo de la tabla para administrar sus filas y columnas de manera dinámica
    DefaultTableModel modeloTabla = new DefaultTableModel();

    // Instancia del controlador de usuarios para comunicarse con la capa de datos
    private final UsuarioControlador controlador = new UsuarioControlador();

    // Variable para almacenar el ID del usuario seleccionado en la tabla (-1 indica ninguno seleccionado)
    private int idSeleccionado = -1;

    // Constructor de la clase GestionUsuarios
    public GestionUsuarios() {
        // Inicializa todos los componentes gráficos autogenerados por el diseñador de interfaces
        initComponents();
        // Aplica el estilo visual corporativo utilizando los paneles principal y secundario
        Estilo.pantalla(getContentPane(), jPanel1, jPanel2);
        // Restringe el campo del rol para que admita únicamente letras
        Validar.soloLetras(txtRol);
        // Desactiva la edición directa en las celdas de la tabla; solo se modifica mediante botones
        TableModelUs.setDefaultEditor(Object.class, null);   // las tablas solo se modifican con EDITAR

        // Agrega el logotipo institucional en el título de la ventana
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55);

        // Define las dimensiones fijas de la ventana (1100 píxeles de ancho por 700 de alto)
        setSize(1100, 700);
        // Centra la ventana en medio de la pantalla del monitor
        setLocationRelativeTo(null);
        // Evita que la ventana pueda ser redimensionada por el usuario
        setResizable(false);

        // Define los nombres de las columnas que tendrá la tabla de usuarios
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Usuario", "Rol", "Estado"});
        // Asigna el modelo configurado a la tabla visual
        TableModelUs.setModel(modeloTabla);

        // Carga los registros de usuarios existentes en la tabla
        cargarUsuarios("");

        // =====================================================
        // ASIGNACIÓN DE EVENTOS (LISTENERS) A LOS BOTONES
        // =====================================================
        // Vincula el evento de clic del botón guardar con su respectivo método
        btnGuardar.addActionListener(ev -> guardarUsuario());
        // Vincula el evento de clic del botón editar con su respectivo método
        btnEditar.addActionListener(ev -> editarUsuario());
        // Vincula el evento de clic del botón eliminar con su respectivo método
        btnEliminar.addActionListener(ev -> eliminarUsuario());
        // Vincula el evento de clic del botón limpiar con su respectivo método
        btnLimpiar.addActionListener(ev -> limpiarCampos());
        // Vincula el evento de clic del botón buscar para filtrar usuarios según el texto ingresado
        btnBuscar.addActionListener(ev -> cargarUsuarios(txtBuscar.getText().trim()));

        // Seleccionar una fila de la tabla carga los datos en los campos
        TableModelUs.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Obtiene el índice de la fila sobre la cual el usuario hizo clic
                int fila = TableModelUs.getSelectedRow();
                // Si no hay ninguna fila seleccionada, interrumpe la ejecución
                if (fila == -1) {
                    return;
                }

                // Captura y convierte el ID del usuario ubicado en la primera columna de la fila seleccionada
                idSeleccionado = Integer.parseInt(
                        modeloTabla.getValueAt(fila, 0).toString()
                );

                // Rellena los campos del formulario con los valores extraídos de la fila seleccionada en la tabla
                txtNomUsuario.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtRol.setText(modeloTabla.getValueAt(fila, 2).toString());
                cbxEstado.setSelectedItem(modeloTabla.getValueAt(fila, 3).toString());
                txtContraseña.setText("");
            }
        });
    }

    /**
     * Carga y lista los usuarios en la tabla aplicando un filtro opcional.
     *
     * @param filtro Texto de búsqueda o filtro a aplicar.
     */
    private void cargarUsuarios(String filtro) {
        // Limpia todas las filas actuales en el modelo de la tabla
        modeloTabla.setRowCount(0);

        try {
            // Obtiene la lista de usuarios desde el controlador usando el filtro especificado
            List<Usuario> usuarios = controlador.listarUsuarios(filtro);

            // Recorre cada objeto de usuario y añade una nueva fila con sus datos a la tabla
            for (Usuario u : usuarios) {
                modeloTabla.addRow(new Object[]{
                    u.getIdUsuario(),
                    u.getNombreUsuario(),
                    u.getRol(),
                    u.getEstado()
                });
            }

        } catch (SQLException e) {
            // Muestra un mensaje emergente si ocurre un error de base de datos al cargar los usuarios
            JOptionPane.showMessageDialog(this,
                    "Error al cargar usuarios: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarUsuarios", e);
        }
    }

    /**
     * Valida que los campos del formulario cumplan con las reglas requeridas.
     *
     * @param exigirContraseña Indica si la contraseña es obligatoria (true al
     * guardar, false al editar).
     * @return true si los campos son válidos, false en caso contrario.
     */
    private boolean camposValidos(boolean exigirContraseña) {
        // Valida que el nombre de usuario y el rol no estén vacíos
        if (txtNomUsuario.getText().trim().isEmpty()
                || txtRol.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos (no basta con espacios en blanco)");
            return false;
        }

        // Valida que el nombre de usuario no contenga espacios en blanco
        if (Validar.tieneEspacios(txtNomUsuario.getText())) {
            JOptionPane.showMessageDialog(this, "El nombre de usuario no puede tener espacios");
            return false;
        }

        // Valida si se exige contraseña y si el campo correspondiente está vacío
        if (exigirContraseña && txtContraseña.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una contraseña");
            return false;
        }

        return true;
    }

    /**
     * Valida los datos del formulario y guarda un nuevo usuario en la base de
     * datos.
     */
    private void guardarUsuario() {
        // Verifica que los campos sean válidos y exige contraseña al crear un registro nuevo
        if (!camposValidos(true)) {
            return;
        }

        try {
            // Construye el objeto usuario con ID -1 (nuevo registro) y lo guarda mediante el controlador
            controlador.guardarUsuario(construirUsuarioDesdeFormulario(-1));

            // Muestra un mensaje de éxito al guardar
            JOptionPane.showMessageDialog(this, "Usuario guardado correctamente");

            // Limpia el formulario y recarga la tabla de datos
            limpiarCampos();
            cargarUsuarios("");

        } catch (SQLException e) {
            // Muestra un mensaje si ocurre un error SQL durante la inserción
            JOptionPane.showMessageDialog(this,
                    "Error al guardar usuario: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarUsuario", e);
        }
    }

    /**
     * Construye y retorna un objeto de tipo {@link Usuario} tomando los datos
     * actuales del formulario.
     *
     * @param id Identificador único del usuario.
     * @return Objeto Usuario poblado con la información ingresada.
     */
    private Usuario construirUsuarioDesdeFormulario(int id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombreUsuario(txtNomUsuario.getText().trim());
        u.setContrasena(txtContraseña.getText().trim());
        u.setRol(txtRol.getText().trim());
        u.setEstado(cbxEstado.getSelectedItem().toString());
        return u;
    }

    /**
     * Actualiza los datos de un usuario existente seleccionado en la tabla.
     */
    private void editarUsuario() {
        // Valida si el usuario ha seleccionado previamente un registro de la tabla
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla");
            return;
        }

        // Valida los campos sin exigir obligatoriamente el ingreso de una nueva contraseña
        if (!camposValidos(false)) {
            return;
        }

        // Determina si se debe actualizar la contraseña basándose en si el campo de texto no está vacío
        boolean cambiarContraseña = !txtContraseña.getText().trim().isEmpty();

        try {
            // Actualiza el usuario en la base de datos enviando el objeto y el indicador de cambio de contraseña
            controlador.actualizarUsuario(construirUsuarioDesdeFormulario(idSeleccionado), cambiarContraseña);

            JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente");

            // Limpia los campos y refresca la tabla
            limpiarCampos();
            cargarUsuarios("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al editar usuario: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarUsuario", e);
        } catch (IllegalStateException e) {
            // Regla de negocio: siempre debe quedar al menos un administrador activo
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Operación no permitida", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Elimina el registro del usuario seleccionado tras una confirmación del
     * usuario.
     */
    private void eliminarUsuario() {
        // Valida si hay un registro seleccionado en la tabla
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla");
            return;
        }

        // Muestra un cuadro de diálogo para confirmar la eliminación del registro
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar este usuario?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        // Si el usuario presiona "No" o cierra la ventana, cancela la acción
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Solicita al controlador la eliminación del registro mediante su ID
            controlador.eliminarUsuario(idSeleccionado);

            JOptionPane.showMessageDialog(this, "Usuario eliminado correctamente");

            // Limpia el formulario y recarga la tabla
            limpiarCampos();
            cargarUsuarios("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar usuario: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarUsuario", e);
        } catch (IllegalStateException e) {
            // Regla de negocio: siempre debe quedar al menos un administrador activo
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Operación no permitida", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Restablece los campos del formulario y la selección de la tabla a su
     * estado inicial.
     */
    private void limpiarCampos() {
        idSeleccionado = -1;
        txtNomUsuario.setText("");
        txtRol.setText("");
        txtContraseña.setText("");
        cbxEstado.setSelectedIndex(0);
        txtBuscar.setText("");
        TableModelUs.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtNomUsuario = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtRol = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtContraseña = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cbxEstado = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        btnBuscar = new javax.swing.JButton();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableModelUs = new javax.swing.JTable();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("GESTION DE USUARIOS");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addComponent(jLabel1)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(224, 225, 221));

        jLabel2.setText("Nombre de usuario:");

        jLabel3.setText("Rol:");

        jLabel4.setText("Contraseña:");

        jLabel5.setText("Estado:");

        cbxEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activo", "Inactivo" }));

        btnGuardar.setText("GUARDAR");

        btnEditar.setText("EDITAR");

        btnEliminar.setText("ELIMINAR");

        btnLimpiar.setText("LIMPIAR");

        jLabel8.setText("Buscar usuarios:");

        btnBuscar.setText("BUSCAR");

        TableModelUs.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(TableModelUs);

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnBuscar))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(btnGuardar)
                                .addGap(42, 42, 42)
                                .addComponent(btnEditar)
                                .addGap(43, 43, 43)
                                .addComponent(btnEliminar)
                                .addGap(35, 35, 35)
                                .addComponent(btnLimpiar))
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cbxEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtContraseña))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtRol))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtNomUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnVolver)))
                .addContainerGap(75, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnVolver)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 57, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNomUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtContraseña, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(15, 15, 15)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnEditar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(26, 26, 26)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43))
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
            java.util.logging.Logger.getLogger(GestionUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionUsuarios().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TableModelUs;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbxEstado;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtContraseña;
    private javax.swing.JTextField txtNomUsuario;
    private javax.swing.JTextField txtRol;
    // End of variables declaration//GEN-END:variables
}

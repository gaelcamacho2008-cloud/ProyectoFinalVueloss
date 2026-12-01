// Declaración del paquete al que pertenece esta clase dentro de la arquitectura del proyecto
package vista;

// Importación del controlador para gestionar la lógica de negocio de los pasajeros
import controlador.PasajeroControlador;
// Importación de MouseAdapter para manejar eventos del ratón de forma simplificada
import java.awt.event.MouseAdapter;
// Importación de MouseEvent para obtener información de los clics del ratón
import java.awt.event.MouseEvent;
// Importación de la clase Date de SQL para el manejo de fechas en bases de datos
import java.sql.Date;
// Importación de SQLException para el manejo de excepciones relacionadas con la base de datos
import java.sql.SQLException;
// Importación de SimpleDateFormat para formatear y parsear cadenas de texto a fechas y viceversa
import java.text.SimpleDateFormat;
// Importación de la interfaz List para el manejo de colecciones de datos ordenados
import java.util.List;
// Importación de JOptionPane para mostrar cuadros de diálogo emergentes al usuario
import javax.swing.JOptionPane;
// Importación de DefaultTableModel para administrar las filas y columnas de las tablas visuales
import javax.swing.table.DefaultTableModel;
// Importación de la clase modelo Pasajero
import modelo.Pasajero;

/**
 * Pantalla de gestión de pasajeros (crear, editar, eliminar, buscar y listar).
 *
 * @author Mrneg
 */
// Declaración de la clase pública GestionPasajeros que extiende de JFrame (ventana principal)
public class GestionPasajeros extends javax.swing.JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(GestionPasajeros.class.getName());

    // Creación del modelo de la tabla para administrar sus registros y columnas de forma dinámica
    DefaultTableModel modeloTabla = new DefaultTableModel();

    // Instancia del controlador de pasajeros para interactuar con la capa de datos
    private final PasajeroControlador controlador = new PasajeroControlador();

    // Instancia del formateador de fechas bajo el estándar "yyyy-MM-dd"
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");

    // Variable para almacenar el ID del pasajero seleccionado en la tabla (-1 indica ninguno seleccionado)
    private int idSeleccionado = -1;

    // Constructor de la clase GestionPasajeros
    public GestionPasajeros() {
        // Inicializa todos los componentes gráficos autogenerados por el entorno visual
        initComponents();
        // Aplica el diseño corporativo a la ventana utilizando el panel de título y el panel de contenido
        Estilo.pantalla(getContentPane(), JPanelTitulo, jPanel1);
        // Restringe el campo del nombre completo para que admita únicamente letras
        Validar.soloLetras(txtNomPasajero);
        // Desactiva la edición directa de celdas en la tabla; los cambios se realizan mediante botones
        TableModel.setDefaultEditor(Object.class, null);   // las tablas solo se modifican con EDITAR

        // Agrega el logotipo institucional en el título de la ventana
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55);

        // Define las dimensiones fijas de la ventana (1100 píxeles de ancho por 700 de alto)
        setSize(1100, 700);
        // Centra la ventana en la pantalla del monitor
        setLocationRelativeTo(null);
        // Evita que la ventana pueda ser redimensionada por el usuario
        setResizable(false);

        // Define los nombres de las columnas que contendrá la tabla de pasajeros
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Nombre", "Documento", "Fecha", "Telefono", "Correo"});
        // Asigna el modelo de tabla configurado al componente visual JTable
        TableModel.setModel(modeloTabla);

        // Carga todos los pasajeros iniciales en la tabla sin aplicar filtros
        cargarPasajeros("");

        // =====================================================
        // ASIGNACIÓN DE EVENTOS (LISTENERS) A LOS BOTONES
        // =====================================================
        // Vincula el botón guardar con su respectivo método de lógica
        btnGuardar.addActionListener(ev -> guardarPasajero());
        // Vincula el botón editar con su respectivo método de lógica
        btnEditar.addActionListener(ev -> editarPasajero());
        // Vincula el botón eliminar con su respectivo método de lógica
        btnEliminar.addActionListener(ev -> eliminarPasajero());
        // Vincula el botón limpiar con su respectivo método para restablecer el formulario
        btnLimpiar.addActionListener(ev -> limpiarCampos());
        // Vincula el botón buscar para filtrar los pasajeros según el texto ingresado
        btnBuscar.addActionListener(ev -> cargarPasajeros(txtBuscar.getText().trim()));

        // Agrega un listener de ratón a la tabla para detectar selecciones de filas hechas por el usuario
        TableModel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Obtiene el índice de la fila seleccionada en la tabla
                int fila = TableModel.getSelectedRow();
                // Si no hay ninguna fila seleccionada, interrumpe la ejecución
                if (fila == -1) {
                    return;
                }

                // Captura y convierte el ID del pasajero ubicado en la primera columna
                idSeleccionado = Integer.parseInt(
                        modeloTabla.getValueAt(fila, 0).toString()
                );

                // Rellena el campo de nombre con el valor de la segunda columna
                txtNomPasajero.setText(modeloTabla.getValueAt(fila, 1).toString());

                // Obtiene la cadena completa del documento (ej. "CC - 123456")
                String documentoCompleto = modeloTabla.getValueAt(fila, 2).toString();
                // Divide la cadena usando " - " como separador en un máximo de 2 partes
                String[] partes = documentoCompleto.split(" - ", 2);
                if (partes.length == 2) {
                    // Selecciona el tipo de documento en el combobox y asigna el número al campo de texto
                    cbxTipo.setSelectedItem(partes[0]);
                    txtDocumento.setText(partes[1]);
                } else {
                    // Si no contiene el formato esperado, asigna directamente el texto al documento
                    txtDocumento.setText(documentoCompleto);
                }

                // Obtiene el objeto de fecha de la cuarta columna
                Object fecha = modeloTabla.getValueAt(fila, 3);
                try {
                    if (fecha != null && !fecha.toString().isEmpty()) {
                        // Parsea la cadena de fecha y la establece en el selector de fecha (JDateChooser)
                        dtcFecha.setDate(formatoFecha.parse(fecha.toString()));
                    } else {
                        // Si está vacía, limpia la fecha en el selector
                        dtcFecha.setDate(null);
                    }
                } catch (Exception ex) {
                    dtcFecha.setDate(null);
                }

                // Rellena los campos de teléfono y correo con los datos de sus respectivas columnas
                txtTelefono.setText(modeloTabla.getValueAt(fila, 4).toString());
                txtCorreo.setText(modeloTabla.getValueAt(fila, 5).toString());
            }
        });
    }

    /**
     * Carga y lista los registros de pasajeros en la tabla aplicando un filtro
     * opcional.
     *
     * @param filtro Texto de búsqueda o filtro a aplicar.
     */
    private void cargarPasajeros(String filtro) {
        // Limpia todas las filas actuales del modelo de la tabla
        modeloTabla.setRowCount(0);

        try {
            // Solicita al controlador la lista de pasajeros utilizando el filtro especificado
            List<Pasajero> pasajeros = controlador.listarPasajeros(filtro);

            // Recorre cada pasajero obtenido y agrega una nueva fila a la tabla
            for (Pasajero p : pasajeros) {

                // Obtiene la fecha de nacimiento del pasajero
                java.sql.Date fechaNac = p.getFechaNacimiento();

                // Añade los datos formateados como una fila nueva al modelo de la tabla
                modeloTabla.addRow(new Object[]{
                    p.getIdPasajero(),
                    p.getNombreCompleto(),
                    p.getTipoDocumento() + " - " + p.getNumeroDocumento(),
                    fechaNac != null ? formatoFecha.format(fechaNac) : "",
                    p.getTelefono(),
                    p.getCorreo()
                });
            }

        } catch (SQLException e) {
            // Muestra un mensaje emergente si ocurre un error de base de datos al cargar los pasajeros
            JOptionPane.showMessageDialog(this,
                    "Error al cargar pasajeros: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarPasajeros", e);
        }
    }

    /**
     * Valida que los campos obligatorios del formulario estén completos y
     * cumplan con las reglas de formato.
     *
     * @return true si los campos son válidos, false en caso contrario.
     */
    private boolean camposValidos() {
        // Valida que el nombre completo y el número de documento no estén vacíos
        if (txtNomPasajero.getText().trim().isEmpty()
                || txtDocumento.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Complete todos los campos obligatorios (no basta con espacios en blanco)");
            return false;
        }

        // Valida que los campos de documento, teléfono y correo no contengan espacios en blanco
        if (Validar.tieneEspacios(txtDocumento.getText())
                || Validar.tieneEspacios(txtTelefono.getText())
                || Validar.tieneEspacios(txtCorreo.getText())) {

            JOptionPane.showMessageDialog(this, "El documento, el teléfono y el correo no pueden tener espacios");
            return false;
        }

        return true;
    }

    /**
     * Valida los datos del formulario y guarda un nuevo pasajero en la base de
     * datos.
     */
    private void guardarPasajero() {
        // Verifica que los campos sean válidos antes de proceder
        if (!camposValidos()) {
            return;
        }

        try {
            // Construye el objeto pasajero con ID -1 (nuevo registro) y lo guarda mediante el controlador
            controlador.guardarPasajero(construirPasajeroDesdeFormulario(-1));

            JOptionPane.showMessageDialog(this, "Pasajero guardado correctamente");

            // Limpia los campos del formulario y recarga la tabla
            limpiarCampos();
            cargarPasajeros("");

        } catch (SQLException e) {
            // Muestra un mensaje de error si ocurre un fallo al guardar en la base de datos
            JOptionPane.showMessageDialog(this,
                    "Error al guardar pasajero: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarPasajero", e);
        }
    }

    /**
     * Construye y retorna un objeto de tipo {@link Pasajero} tomando los datos
     * ingresados en el formulario.
     *
     * @param id Identificador único del pasajero.
     * @return Objeto Pasajero poblado con la información de los campos.
     */
    private Pasajero construirPasajeroDesdeFormulario(int id) {
        Pasajero p = new Pasajero();
        p.setIdPasajero(id);
        p.setNombreCompleto(txtNomPasajero.getText().trim());
        p.setTipoDocumento(cbxTipo.getSelectedItem().toString());
        p.setNumeroDocumento(txtDocumento.getText().trim());
        // Obtiene la fecha del selector dtcFecha; si no es nula, la convierte a java.sql.Date, de lo contrario asigna null
        p.setFechaNacimiento(dtcFecha.getDate() != null ? new Date(dtcFecha.getDate().getTime()) : null);
        p.setTelefono(txtTelefono.getText().trim());
        p.setCorreo(txtCorreo.getText().trim());
        return p;
    }

    /**
     * Actualiza los datos de un pasajero existente seleccionado en la tabla.
     */
    private void editarPasajero() {
        // Valida si se ha seleccionado un pasajero de la tabla previamente
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un pasajero de la tabla");
            return;
        }

        // Valida que los campos requeridos estén correctos
        if (!camposValidos()) {
            return;
        }

        try {
            // Actualiza los datos del pasajero en la base de datos utilizando el ID seleccionado
            controlador.actualizarPasajero(construirPasajeroDesdeFormulario(idSeleccionado));

            JOptionPane.showMessageDialog(this, "Pasajero actualizado correctamente");

            // Limpia el formulario y refresca la tabla
            limpiarCampos();
            cargarPasajeros("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al editar pasajero: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarPasajero", e);
        }
    }

    /**
     * Elimina el registro del pasajero seleccionado tras la confirmación del
     * usuario.
     */
    private void eliminarPasajero() {
        // Valida si hay un pasajero seleccionado en la tabla
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un pasajero de la tabla");
            return;
        }

        // Muestra un cuadro de diálogo para confirmar la eliminación del registro
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar este pasajero?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        // Si el usuario presiona "No" o cierra la ventana, se cancela la acción
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Solicita al controlador la eliminación del pasajero mediante su ID
            controlador.eliminarPasajero(idSeleccionado);

            JOptionPane.showMessageDialog(this, "Pasajero eliminado correctamente");

            // Limpia el formulario y recarga la tabla de datos
            limpiarCampos();
            cargarPasajeros("");

        } catch (SQLException e) {
            // Muestra un aviso en caso de restricciones de clave foránea (ej. si tiene equipaje o reservas asociadas)
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar pasajero. Verifique que no tenga equipaje u otros registros asociados.\n"
                    + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarPasajero", e);
        }
    }

    /**
     * Restablece todos los campos del formulario, filtros y selecciones de la
     * tabla a su estado inicial.
     */
    private void limpiarCampos() {
        idSeleccionado = -1;
        txtNomPasajero.setText("");
        cbxTipo.setSelectedIndex(0);
        txtDocumento.setText("");
        dtcFecha.setDate(null);
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtBuscar.setText("");
        TableModel.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        JPanelTitulo = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtNomPasajero = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cbxTipo = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtDocumento = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        dtcFecha = new com.toedter.calendar.JDateChooser();
        jLabel6 = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtCorreo = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableModel = new javax.swing.JTable();
        btnBuscar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JPanelTitulo.setBackground(new java.awt.Color(27, 38, 59));
        JPanelTitulo.setForeground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("GESTION DE PASAJEROS");

        javax.swing.GroupLayout JPanelTituloLayout = new javax.swing.GroupLayout(JPanelTitulo);
        JPanelTitulo.setLayout(JPanelTituloLayout);
        JPanelTituloLayout.setHorizontalGroup(
            JPanelTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTituloLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        JPanelTituloLayout.setVerticalGroup(
            JPanelTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTituloLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(224, 225, 221));

        jLabel2.setText("Nombre completo:");

        jLabel3.setText("Tipo de cedula:");

        cbxTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TI", "CC" }));

        jLabel4.setText("Numero documento:");

        jLabel5.setText("Fecha nacimiento:");

        jLabel6.setText("Correo:");

        jLabel7.setText("Telefono:");

        btnGuardar.setText("GUARDAR");

        btnEditar.setText("EDITAR");

        btnEliminar.setText("ELIMINAR");

        btnLimpiar.setText("LIMPIAR");

        jLabel8.setText("Buscar:");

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

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnBuscar))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnGuardar)
                                .addGap(42, 42, 42)
                                .addComponent(btnEditar)
                                .addGap(43, 43, 43)
                                .addComponent(btnEliminar)
                                .addGap(35, 35, 35)
                                .addComponent(btnLimpiar))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtTelefono))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(dtcFecha, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtDocumento))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cbxTipo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtNomPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnVolver)))
                .addContainerGap(179, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnVolver)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 51, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNomPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(cbxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(dtcFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnEditar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(51, 51, 51))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(JPanelTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(JPanelTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
            java.util.logging.Logger.getLogger(GestionPasajeros.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionPasajeros.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionPasajeros.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionPasajeros.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionPasajeros().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel JPanelTitulo;
    private javax.swing.JTable TableModel;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbxTipo;
    private com.toedter.calendar.JDateChooser dtcFecha;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtNomPasajero;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}

// Declaración del paquete al que pertenece esta clase dentro de la arquitectura del proyecto
package vista;

// Importación del controlador para la gestión de la lógica de negocio del equipaje
import controlador.EquipajeControlador;
// Importación del controlador para la gestión de pasajeros
import controlador.PasajeroControlador;
// Importación de MouseAdapter para manejar eventos del ratón de forma simplificada
import java.awt.event.MouseAdapter;
// Importación de MouseEvent para obtener información de los clics del ratón
import java.awt.event.MouseEvent;
// Importación de la clase SQLException para el manejo de excepciones de base de datos
import java.sql.SQLException;
// Importación de la interfaz List para el manejo de colecciones de datos
import java.util.List;
// Importación de DefaultComboBoxModel para administrar los elementos de los desplegables (JComboBox)
import javax.swing.DefaultComboBoxModel;
// Importación de JOptionPane para mostrar cuadros de diálogo y mensajes emergentes
import javax.swing.JOptionPane;
// Importación de DefaultTableModel para gestionar los datos y columnas de las tablas (JTable)
import javax.swing.table.DefaultTableModel;
// Importación de la clase modelo Equipaje
import modelo.Equipaje;
// Importación de la clase modelo Pasajero
import modelo.Pasajero;

/**
 * Pantalla de gestión de equipaje (crear, editar, eliminar y listar).
 *
 * @author Mrneg
 */
// Declaración de la clase pública GestionEquipaje que extiende de JFrame (ventana principal)
public class GestionEquipaje extends javax.swing.JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(GestionEquipaje.class.getName());
// Creación del modelo de la tabla para administrar sus filas y columnas de manera dinámica

    DefaultTableModel modeloTabla = new DefaultTableModel();

    // Instancia del controlador de equipaje para comunicarse con la capa de datos
    private final EquipajeControlador controlador = new EquipajeControlador();
    // Instancia del controlador de pasajeros para obtener la lista de usuarios
    private final PasajeroControlador pasajeroControlador = new PasajeroControlador();

    // Variable para almacenar el ID del equipaje seleccionado en la tabla (-1 indica ninguno seleccionado)
    private int idSeleccionado = -1;

    // Constructor de la clase GestionEquipaje
    public GestionEquipaje() {
        // Inicializa todos los componentes gráficos autogenerados por el diseñador de interfaces
        initComponents();
        // Aplica el estilo visual corporativo utilizando los paneles principal y secundario
        Estilo.pantalla(getContentPane(), jPanel1, jPanel2);
        // Restringe el campo del pasajero para que admita únicamente letras
        Validar.soloLetras(txtPasajero);
        // Desactiva la edición directa en las celdas de la tabla; solo se modifica mediante botones
        TableModelEqui.setDefaultEditor(Object.class, null);   // las tablas solo se modifican con EDITAR

        // Agrega el logotipo institucional en el título de la ventana
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55);

        // Define las dimensiones fijas de la ventana (1100 píxeles de ancho por 700 de alto)
        setSize(1100, 700);
        // Centra la ventana en medio de la pantalla del monitor
        setLocationRelativeTo(null);
        // Evita que la ventana pueda ser redimensionada por el usuario
        setResizable(false);

        // Define los nombres de las columnas que tendrá la tabla de equipaje
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Pasajero", "Peso total (kg)", "Plan", "Costo (COP)"});
        // Asigna el modelo configurado a la tabla visual
        TableModelEqui.setModel(modeloTabla);

        // Llena el selector desplegable de tipo/plan de equipaje con las opciones permitidas
        cbxTipo.setModel(new DefaultComboBoxModel<>(new String[]{"Basic", "Classic", "Flex"}));
        // Llena el selector desplegable con los estados posibles del equipaje
        cbxEstado.setModel(new DefaultComboBoxModel<>(new String[]{"Registrado", "Entregado", "Perdido"}));

        // Carga los pasajeros disponibles en el combobox correspondiente
        cargarPasajerosCombo();
        // Carga los registros de equipaje existentes en la tabla
        cargarEquipaje("");

        // =====================================================
        // ASIGNACIÓN DE EVENTOS (LISTENERS) A LOS BOTONES
        // =====================================================
        // Vincula el evento de clic del botón guardar con su respectivo método
        btnGuardar.addActionListener(ev -> guardarEquipaje());
        // Vincula el evento de clic del botón editar con su respectivo método
        btnEditar.addActionListener(ev -> editarEquipaje());
        // Vincula el evento de clic del botón eliminar con su respectivo método
        btnEliminar.addActionListener(ev -> eliminarEquipaje());
        // Vincula el evento de clic del botón limpiar con su respectivo método
        btnLimpiar.addActionListener(ev -> limpiarCampos());

        // Evento que se dispara al seleccionar una reserva/pasajero en el combobox
        cbxReserva.addActionListener(ev -> {
            // Valida que el elemento seleccionado no sea nulo
            if (cbxReserva.getSelectedItem() == null) {
                return;
            }
            // Obtiene el texto del elemento seleccionado
            String seleccionado = cbxReserva.getSelectedItem().toString();
            // Divide la cadena usando " - " como separador en un máximo de 2 partes
            String[] partes = seleccionado.split(" - ", 2);
            // Si la división fue exitosa, asigna el nombre del pasajero al campo de texto correspondiente
            if (partes.length == 2) {
                txtPasajero.setText(partes[1]);
            }
        });

        // Agrega un listener de ratón a la tabla para detectar selecciones de filas
        TableModelEqui.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Obtiene el índice de la fila sobre la cual el usuario hizo clic
                int fila = TableModelEqui.getSelectedRow();
                // Si no hay ninguna fila seleccionada, interrumpe la ejecución
                if (fila == -1) {
                    return;
                }

                // Captura y convierte el ID del equipaje ubicado en la primera columna de la fila seleccionada
                idSeleccionado = Integer.parseInt(
                        modeloTabla.getValueAt(fila, 0).toString()
                );

                // Rellena los campos del formulario con los valores extraídos de la fila seleccionada en la tabla
                txtPasajero.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtPeso.setText(modeloTabla.getValueAt(fila, 2).toString());
                cbxTipo.setSelectedItem(modeloTabla.getValueAt(fila, 3).toString());
                txtAdicional.setText(modeloTabla.getValueAt(fila, 4).toString());
            }
        });
    }

    /**
     * Carga y lista los pasajeros disponibles en el combobox de reservas.
     */
    private void cargarPasajerosCombo() {
        // Limpia todos los elementos actuales del combo de reservas
        cbxReserva.removeAllItems();

        try {
            // Solicita al controlador la lista de pasajeros aptos para el combo
            List<Pasajero> pasajeros = pasajeroControlador.listarPasajerosParaCombo();

            // Recorre la lista de pasajeros y los agrega al combo con formato "ID - Nombre"
            for (Pasajero p : pasajeros) {
                cbxReserva.addItem(p.getIdPasajero() + " - " + p.getNombreCompleto());
            }

        } catch (SQLException e) {
            // Muestra un mensaje emergente si ocurre un error de base de datos al cargar los pasajeros
            JOptionPane.showMessageDialog(this,
                    "Error al cargar pasajeros: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarPasajerosCombo", e);
        }
    }

    /**
     * Carga los registros de equipaje en la tabla aplicando un filtro opcional.
     *
     * @param filtro Texto de búsqueda o filtro a aplicar.
     */
    private void cargarEquipaje(String filtro) {
        // Limpia todas las filas existentes en el modelo de la tabla
        modeloTabla.setRowCount(0);

        try {
            // Obtiene la lista de equipajes desde el controlador usando el filtro especificado
            List<Equipaje> lista = controlador.listarEquipaje(filtro);

            // Recorre cada objeto de equipaje y añade una nueva fila con sus datos a la tabla
            for (Equipaje e : lista) {
                modeloTabla.addRow(new Object[]{
                    e.getIdEquipaje(),
                    e.getNombrePasajero(),
                    e.getPeso(),
                    e.getTipoEquipaje(),
                    e.getCostoAdicional()
                });
            }

        } catch (SQLException e) {
            // Muestra un mensaje emergente si ocurre un error al consultar el equipaje
            JOptionPane.showMessageDialog(this,
                    "Error al cargar equipaje: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarEquipaje", e);
        }
    }

    /**
     * Obtiene el ID del pasajero seleccionado actualmente en el combobox de
     * reservas.
     *
     * @return ID del pasajero como un objeto Integer, o null si ocurre un error
     * o no hay selección.
     */
    private Integer idPasajeroSeleccionado() {
        // Valida si el elemento seleccionado en el combo es nulo
        if (cbxReserva.getSelectedItem() == null) {
            return null;
        }

        try {
            // Extrae la primera parte antes del guion y la convierte a número entero
            return Integer.parseInt(cbxReserva.getSelectedItem().toString().split(" - ")[0]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Valida y guarda un nuevo registro de equipaje en la base de datos.
     */
    private void guardarEquipaje() {
        // Valida que los campos obligatorios de pasajero y peso no estén vacíos
        if (txtPasajero.getText().trim().isEmpty() || txtPeso.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos obligatorios");
            return;
        }

        double peso;
        double costo;

        try {
            // Convierte el texto del peso a valor numérico decimal
            peso = Double.parseDouble(txtPeso.getText().trim());
            // Convierte el costo adicional a número, asignando 0 por defecto si el campo está vacío
            costo = txtAdicional.getText().trim().isEmpty()
                    ? 0 : Double.parseDouble(txtAdicional.getText().trim());
        } catch (NumberFormatException e) {
            // Muestra un aviso si los valores ingresados no tienen un formato numérico válido
            JOptionPane.showMessageDialog(this, "Peso y costo adicional deben ser numéricos");
            return;
        }

        try {
            // Construye el objeto de equipaje con ID -1 (nuevo registro) y lo guarda mediante el controlador
            controlador.guardarEquipaje(construirEquipajeDesdeFormulario(-1, peso, costo));

            // Muestra un mensaje de éxito al guardar
            JOptionPane.showMessageDialog(this, "Equipaje guardado correctamente");

            // Limpia el formulario y recarga la tabla de datos
            limpiarCampos();
            cargarEquipaje("");

        } catch (IllegalArgumentException e) {
            // Muestra errores de validación de reglas de negocio lanzados por el controlador
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            // Muestra un mensaje si ocurre un error SQL durante la inserción
            JOptionPane.showMessageDialog(this,
                    "Error al guardar equipaje: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarEquipaje", e);
        }
    }

    /**
     * Construye y retorna un objeto de tipo {@link Equipaje} tomando los datos
     * actuales del formulario.
     *
     * @param id Identificador único del equipaje.
     * @param peso Valor numérico del peso.
     * @param costo Valor numérico del costo adicional.
     * @return Objeto Equipaje poblado con los datos introducidos.
     */
    private Equipaje construirEquipajeDesdeFormulario(int id, double peso, double costo) {
        Equipaje e = new Equipaje();
        e.setIdEquipaje(id);
        e.setNombrePasajero(txtPasajero.getText().trim());
        e.setPeso(peso);
        e.setTipoEquipaje(cbxTipo.getSelectedItem().toString());
        e.setCostoAdicional(costo);
        e.setEstadoEquipaje(cbxEstado.getSelectedItem().toString());
        e.setIdPasajero(idPasajeroSeleccionado());
        return e;
    }

    /**
     * Actualiza los datos de un registro de equipaje existente seleccionado en
     * la tabla.
     */
    private void editarEquipaje() {
        // Valida si el usuario ha seleccionado previamente un registro de la tabla
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de equipaje en la tabla");
            return;
        }

        double peso;
        double costo;

        try {
            // Convierte y valida el peso y el costo adicional ingresados en el formulario
            peso = Double.parseDouble(txtPeso.getText().trim());
            costo = txtAdicional.getText().trim().isEmpty()
                    ? 0 : Double.parseDouble(txtAdicional.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Peso y costo adicional deben ser numéricos");
            return;
        }

        try {
            // Actualiza el equipaje en la base de datos usando el ID seleccionado
            controlador.actualizarEquipaje(construirEquipajeDesdeFormulario(idSeleccionado, peso, costo));

            JOptionPane.showMessageDialog(this, "Equipaje actualizado correctamente");

            // Limpia los campos y refresca la tabla
            limpiarCampos();
            cargarEquipaje("");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al editar equipaje: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarEquipaje", e);
        }
    }

    /**
     * Elimina el registro de equipaje seleccionado tras una confirmación del
     * usuario.
     */
    private void eliminarEquipaje() {
        // Valida si hay un registro seleccionado
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de equipaje en la tabla");
            return;
        }

        // Muestra un cuadro de diálogo para confirmar la eliminación del registro
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar este registro de equipaje?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        // Si el usuario presiona "No" o cierra la ventana, cancela la acción
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Solicita al controlador la eliminación del registro mediante su ID
            controlador.eliminarEquipaje(idSeleccionado);

            JOptionPane.showMessageDialog(this, "Equipaje eliminado correctamente");

            // Limpia el formulario y recarga la tabla
            limpiarCampos();
            cargarEquipaje("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar equipaje: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarEquipaje", e);
        }
    }

    /**
     * Restablece los campos del formulario y la selección de la tabla a su
     * estado inicial.
     */
    private void limpiarCampos() {
        idSeleccionado = -1;
        if (cbxReserva.getItemCount() > 0) {
            cbxReserva.setSelectedIndex(0);
        }
        txtPasajero.setText("");
        txtPeso.setText("");
        cbxTipo.setSelectedIndex(0);
        txtAdicional.setText("");
        cbxEstado.setSelectedIndex(0);
        TableModelEqui.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbxReserva = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtPasajero = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtPeso = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cbxTipo = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        txtAdicional = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        cbxEstado = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableModelEqui = new javax.swing.JTable();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("GESTION DE EQUIPAJE");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(297, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addComponent(jLabel1)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(224, 225, 221));

        jLabel2.setText("Reserva:");

        cbxReserva.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setText("Pasajero:");

        jLabel4.setText("Peso (kg):");

        jLabel5.setText("Plan:");

        cbxTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel6.setText("Costo adicional (pesos COP):");

        jLabel7.setText("Estado:");

        cbxEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnGuardar.setText("GUARDAR");

        btnEditar.setText("EDITAR");

        btnEliminar.setText("ELIMINAR");

        btnLimpiar.setText("LIMPIAR");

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
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cbxEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtAdicional))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(45, 45, 45)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cbxReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtPeso, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cbxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)))))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnVolver)
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cbxReserva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtPeso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cbxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnEditar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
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
            java.util.logging.Logger.getLogger(GestionEquipaje.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionEquipaje.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionEquipaje.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionEquipaje.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionEquipaje().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TableModelEqui;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbxEstado;
    private javax.swing.JComboBox<String> cbxReserva;
    private javax.swing.JComboBox<String> cbxTipo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtAdicional;
    private javax.swing.JTextField txtPasajero;
    private javax.swing.JTextField txtPeso;
    // End of variables declaration//GEN-END:variables
}

package vista;

import controlador.AsientoVueloControlador;
import controlador.VueloControlador;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Vuelo;

public class GestionVuelos extends javax.swing.JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(GestionVuelos.class.getName());

    DefaultTableModel modeloTabla = new DefaultTableModel();

    private final VueloControlador controlador = new VueloControlador();

    private final AsientoVueloControlador controladorAsiento = new AsientoVueloControlador();

    private final SimpleDateFormat formatoFecha = crearFormatoFecha();

    private int idSeleccionado = -1;

    private boolean cargandoCombos = false;

   public GestionVuelos() {
        initComponents(); // Inicializa y posiciona todos los componentes gráficos creados en el diseñador
        Estilo.pantalla(getContentPane(), JPanelTitulo, jPanel1); // Aplica estilos visuales personalizados a los paneles
        TableModel.setDefaultEditor(Object.class, null); // Bloquea la edición directa en celdas de la tabla (solo se edita mediante el botón)

        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55); // Carga el logotipo institucional en el encabezado

        setSize(1100, 700); // Establece las dimensiones fijas de la ventana (ancho x alto)
        setLocationRelativeTo(null); // Centra la ventana en la pantalla del usuario
        setResizable(false); // Impide que el usuario redimensione la ventana

        // Define las cabeceras de las columnas para la tabla de vuelos
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Numero", "Origen", "Destino", "Avion", "Estado"});
        TableModel.setModel(modeloTabla); // Asigna el modelo configurado a la JTable visual

        cargarCombos(); // Llena los ComboBox con las rutas y aviones disponibles desde la BD
        cargarVuelos(""); // Carga el listado general de vuelos en la tabla al iniciar

        // Temporizador (Timer) que se ejecuta cada 1 minuto (60000 milisegundos)
        javax.swing.Timer timerLimpieza = new javax.swing.Timer(60000, ev -> {
            // Si el usuario no tiene ningún vuelo seleccionado actualmente...
            if (idSeleccionado == -1) {
                cargarVuelos(txtBuscar.getText().trim()); // Refresca automáticamente la tabla con el texto del buscador
            }
        });
        timerLimpieza.start(); // Inicia el temporizador en segundo plano

        // ===== LISTENERS =====
        btnGuardar.addActionListener(ev -> guardarVuelo());
        btnEditar.addActionListener(ev -> editarVuelo());
        btnEliminar.addActionListener(ev -> eliminarVuelo());
        btnLimpiar.addActionListener(ev -> limpiarCampos());
        btnBuscar.addActionListener(ev -> cargarVuelos(txtBuscar.getText().trim()));
        btnOcupados.addActionListener(ev -> verAsientosOcupados());

     // Evento que se dispara al cambiar la selección en el combo de rutas
        cbxTipo.addActionListener(ev -> {
            if (!cargandoCombos) { // Solo actúa si los combos ya terminaron de cargarse
                aplicarRutaEnCampos(); // Rellena automáticamente origen y destino según la ruta seleccionada
            }
        });

       // Evento de clic de ratón sobre la tabla de vuelos
        TableModel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = TableModel.getSelectedRow(); // Obtiene el índice de la fila seleccionada
                if (fila == -1) {
                    return; // Si no se seleccionó ninguna fila válida, termina el evento
                }

                // Extrae el ID del vuelo desde la primera columna de la fila seleccionada
                idSeleccionado = Integer.parseInt(
                        modeloTabla.getValueAt(fila, 0).toString()
                );

                // Carga los datos básicos de la tabla en los campos de texto correspondientes
                txtNomPasajero.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtDocumento.setText(modeloTabla.getValueAt(fila, 2).toString());
                jTextField1.setText(modeloTabla.getValueAt(fila, 3).toString());
                cbxTipo2.setSelectedItem(modeloTabla.getValueAt(fila, 5).toString());

                Vuelo v = null;
                try {
                    v = controlador.obtener(idSeleccionado); // Consulta el objeto Vuelo completo en la base de datos por su ID
                } catch (SQLException ex) {
                    LOG.log(java.util.logging.Level.SEVERE, "Error en mouseClicked", ex);
                }
                if (v != null) { // Si se encontró el vuelo, rellena el resto del formulario detalladamente
                    jComboBox1.setSelectedItem(v.getTipoVuelo());
                    seleccionarComboPorId(cbxTipo, v.getIdRuta());
                    seleccionarComboPorId(cbxTipo1, v.getIdAvion());
                    if (v.getFechaSalida() != null) {
                        txtTelefono.setText(formatoFecha.format(v.getFechaSalida()));
                    }
                    if (v.getFechaLlegada() != null) {
                        txtCorreo.setText(formatoFecha.format(v.getFechaLlegada()));
                    }
                    jTextField2.setText(v.getHoraSalida());
                    jTextField3.setText(v.getHoraLlegada());
                }
            }
        });
    }

    /// Método privado para cargar y poblar los ComboBox de la interfaz
    private void cargarCombos() {
        cargandoCombos = true; // Activa la bandera para bloquear eventos innecesarios en cascada

        cbxTipo.removeAllItems(); // Limpia elementos previos del combo de rutas
        cbxTipo1.removeAllItems(); // Limpia elementos previos del combo de aviones
        
        // Define opciones estáticas para el estado del vuelo y tipo de vuelo
        cbxTipo2.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"Programado", "En vuelo", "Finalizado", "Cancelado"}));
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"Nacional", "Internacional"}));

        try {
            // Obtiene las rutas desde la base de datos en formato Mapa (ID -> Descripción)
            Map<Integer, String> rutas = controlador.listarRutasParaCombo();
            for (Map.Entry<Integer, String> entry : rutas.entrySet()) {
                cbxTipo.addItem(entry.getKey() + " - " + entry.getValue()); // Agrega cada ruta al combo
            }

            // Obtiene los aviones desde la base de datos en formato Mapa (ID -> Descripción)
            Map<Integer, String> aviones = controlador.listarAvionesParaCombo();
            for (Map.Entry<Integer, String> entry : aviones.entrySet()) {
                cbxTipo1.addItem(entry.getKey() + " - " + entry.getValue()); // Agrega cada avión al combo
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar rutas/aviones: " + e.getMessage()); // Muestra mensaje de error si falla la consulta
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarCombos", e);
        } finally {
            cargandoCombos = false; // Desactiva la bandera de carga sin importar si hubo error o éxito
        }

        aplicarRutaEnCampos(); // Aplica la ruta inicial seleccionada en los campos de texto de origen/destino
    }

    // Método para extraer y autocompletar el origen y destino basados en la ruta elegida en el ComboBox
    private void aplicarRutaEnCampos() {
        txtDocumento.setText("");
        jTextField1.setText("");

        if (cbxTipo.getSelectedItem() == null) {
            return; // Si no hay selección, sale del método
        }

        try {
            String[] partes = cbxTipo.getSelectedItem().toString().split(" - ", 2);
            if (partes.length == 2) {
                String[] ruta = partes[1].split(" -> ", 2);
                if (ruta.length == 2) {
                    txtDocumento.setText(ruta[0].trim()); // Coloca el origen extraído en el campo correspondiente
                    jTextField1.setText(ruta[1].trim()); // Coloca el destino extraído en el campo correspondiente
                }
            }
        } catch (Exception ex) {
            // Captura silenciosa de excepciones por formato imprevisto en el texto del combo
        }
    }

    private void cargarVuelos(String filtro) {

        modeloTabla.setRowCount(0);

        try {
            List<Vuelo> vuelos = controlador.listar(filtro);

            for (Vuelo v : vuelos) {
                modeloTabla.addRow(new Object[]{
                    v.getIdVuelo(),
                    v.getNumeroVuelo(),
                    v.getOrigenRuta(),
                    v.getDestinoRuta(),
                    v.getModeloAvion(),
                    v.getEstado()
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error al cargar vuelos: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarVuelos", e);
        }
    }

    private Vuelo construirVueloDesdeFormulario(int id) {

        Vuelo v = new Vuelo();
        v.setIdVuelo(id);
        v.setNumeroVuelo(txtNomPasajero.getText().trim());
        v.setTipoVuelo(jComboBox1.getSelectedItem() != null
                ? jComboBox1.getSelectedItem().toString() : "");
        v.setIdRuta(idDeCombo(cbxTipo));
        v.setIdAvion(idDeCombo(cbxTipo1));
        v.setFechaSalida(parsearFecha(txtTelefono.getText().trim()));
        v.setHoraSalida(jTextField2.getText().trim());
        v.setFechaLlegada(parsearFecha(txtCorreo.getText().trim()));
        v.setHoraLlegada(jTextField3.getText().trim());
        v.setEstado(cbxTipo2.getSelectedItem() != null
                ? cbxTipo2.getSelectedItem().toString() : "");
        return v;
    }
// Extrae el ID numérico al principio del texto seleccionado en un ComboBox (ej. "1 - Bogotá" -> 1)
    private int idDeCombo(javax.swing.JComboBox<?> combo) {
        try {
            return Integer.parseInt(combo.getSelectedItem().toString().split(" - ")[0]);
        } catch (Exception e) {
            return -1; // Retorna -1 si ocurre un error al parsear el ID
        }
    }
// Método auxiliar alternativo para obtener el ID del avión a partir de su texto descriptivo
    private int idAvionDeTexto(String modeloAvion) {
        return idDeComboPorTexto(modeloAvion);
    }

    // Método auxiliar para extraer el ID numérico de una cadena de texto estructurada con guion
    private int idDeComboPorTexto(String texto) {
        try {
            return Integer.parseInt(texto.split(" - ")[0]);
        } catch (Exception e) {
            return -1;
        }
    }
// Selecciona automáticamente un elemento de un ComboBox buscando coincidencia con su ID numérico

    private void seleccionarComboPorId(javax.swing.JComboBox<?> combo, int id) {
        if (id == -1) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).toString().startsWith(id + " - ")) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // Configura un formato de fecha estricto que rechaza valores inválidos (ej. 2026-13-45) sin corregirlos automáticamente
    private static SimpleDateFormat crearFormatoFecha() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
        f.setLenient(false);// Desactiva el modo tolerante de análisis de fechas
        return f;
    }
// Convierte una cadena de texto ingresada por el usuario en un objeto java.sql.Date validando su formato

    private Date parsearFecha(String texto) {

        if (texto.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese las fechas con formato AAAA-MM-DD.");// Lanza error si el campo está vacío
        }

        try {
            return new Date(formatoFecha.parse(texto).getTime());// Intenta parsear la fecha
        } catch (java.text.ParseException ex) {
            throw new IllegalArgumentException(
                    "Fecha inválida ('" + texto + "'). Use AAAA-MM-DD.");// Lanza error si el formato no es válido
        }
    }
// Método para registrar y guardar un nuevo vuelo en la base de datos

    private void guardarVuelo() {

        try {
            Vuelo v = construirVueloDesdeFormulario(-1); // Construye el objeto Vuelo con ID -1 (nuevo registro)

            // Inserta el vuelo y obtiene el ID generado para el nuevo registro
            int idVueloNuevo = controlador.crear(v.getNumeroVuelo(), v.getTipoVuelo(), v.getIdRuta(),
                    v.getFechaSalida(), v.getHoraSalida(),
                    v.getFechaLlegada(), v.getHoraLlegada(),
                    v.getEstado(), v.getIdAvion());

            // Genera automáticamente los asientos disponibles de este vuelo
            // a partir de los asientos físicos del avión asignado.
            try {
                controladorAsiento.crearAsientosVuelo(idVueloNuevo, v.getIdAvion());
            } catch (SQLException exAsientos) {
                LOG.log(java.util.logging.Level.SEVERE, "Error en guardarVuelo", exAsientos);
            }

            JOptionPane.showMessageDialog(this, "Vuelo guardado correctamente");

            limpiarCampos();
            cargarVuelos(""); // Recarga la tabla con todos los registros actuales

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error al guardar vuelo: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarVuelo", e);
        }
    }
// Método para actualizar los datos de un vuelo existente seleccionado

    private void editarVuelo() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un vuelo de la tabla"); // Valida que haya un vuelo seleccionado
            return;
        }

        try {
            Vuelo v = construirVueloDesdeFormulario(idSeleccionado); // Construye el vuelo con el ID actual seleccionado

            // Ejecuta la actualización de los datos en la base de datos
            controlador.actualizar(idSeleccionado,
                    v.getNumeroVuelo(), v.getTipoVuelo(), v.getIdRuta(),
                    v.getFechaSalida(), v.getHoraSalida(),
                    v.getFechaLlegada(), v.getHoraLlegada(),
                    v.getEstado(), v.getIdAvion());

            JOptionPane.showMessageDialog(this, "Vuelo actualizado correctamente"); // Notifica éxito

            limpiarCampos();
            cargarVuelos("");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al editar vuelo: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarVuelo", e);
        }
    }

    // Método para eliminar un vuelo seleccionado de la base de datos previa confirmación
    private void eliminarVuelo() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un vuelo de la tabla"); // Valida selección previa
            return;
        }

        // Muestra un cuadro de diálogo de confirmación (Sí/No)
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar este vuelo?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar != JOptionPane.YES_OPTION) {
            return; // Si el usuario presiona "No", cancela la operación
        }

        try {
            controlador.eliminar(idSeleccionado); // Ejecuta la eliminación en la base de datos

            JOptionPane.showMessageDialog(this, "Vuelo eliminado correctamente");

            limpiarCampos();
            cargarVuelos("");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar vuelo. Verifique que no tenga tiquetes asociados.\n"
                    + e.getMessage()); // Alerta de error por restricciones de clave foránea (tiquetes vinculados)
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarVuelo", e);
        }
    }

    // Método para restablecer los campos del formulario y limpiar la selección actual
    private void limpiarCampos() {
        idSeleccionado = -1; // Restablece el ID seleccionado a su estado inicial
        txtNomPasajero.setText("");
        txtDocumento.setText("");
        jTextField1.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        txtBuscar.setText("");
        TableModel.clearSelection(); // Quita la selección visual en la JTable
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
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
        btnOcupados = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        cbxTipo1 = new javax.swing.JComboBox<>();
        cbxTipo2 = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JPanelTitulo.setBackground(new java.awt.Color(27, 38, 59));
        JPanelTitulo.setForeground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("GESTION DE VUELOS");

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

        jLabel2.setText("Numero de vuelo:");

        jLabel3.setText("Ruta:");

        cbxTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{" "}));

        jLabel4.setText("Origen:");

        jLabel5.setText("Avion:");

        jLabel6.setText("Fecha llegada:");

        jLabel7.setText("Fecha salida:");

        btnGuardar.setText("GUARDAR");

        btnEditar.setText("EDITAR");

        btnEliminar.setText("ELIMINAR");

        btnLimpiar.setText("LIMPIAR");

        jLabel8.setText("Buscar:");

        TableModel.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(TableModel);

        btnBuscar.setText("BUSCAR");
        btnOcupados.setText("VER ASIENTOS OCUPADOS");

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        jLabel9.setText("Estado:");

        cbxTipo1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{" "}));

        cbxTipo2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{" "}));

        jLabel10.setText("Tipo:");

        jLabel11.setText("Destino:");

        jLabel12.setText("Hora salida:");

        jLabel13.setText("Hora llegada:");

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });

        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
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
                                                                .addComponent(btnGuardar)
                                                                .addGap(42, 42, 42)
                                                                .addComponent(btnEditar)
                                                                .addGap(43, 43, 43)
                                                                .addComponent(btnEliminar)
                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                .addComponent(btnLimpiar)
                                                                .addGap(55, 55, 55))
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                                                                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                                .addComponent(cbxTipo2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                                                                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                                .addComponent(txtTelefono))
                                                                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                                                                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                                .addComponent(cbxTipo1, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                                                                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                                .addComponent(txtDocumento))
                                                                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                                                                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                                .addComponent(cbxTipo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                                                                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                                .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                                                                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                                .addComponent(txtNomPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                                                                .addGap(29, 29, 29)
                                                                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                                                        .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 82, Short.MAX_VALUE)
                                                                                        .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                                        .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                                        .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                                                .addGap(26, 26, 26)
                                                                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                                                        .addComponent(jTextField1)
                                                                                        .addComponent(jComboBox1, 0, 152, Short.MAX_VALUE)
                                                                                        .addComponent(jTextField2, javax.swing.GroupLayout.Alignment.TRAILING)
                                                                                        .addComponent(jTextField3)))
                                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                                .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                                                .addComponent(btnBuscar)
                                                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                                                .addComponent(btnOcupados)))
                                                                .addGap(0, 0, Short.MAX_VALUE))))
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
                                .addGap(29, 29, 29)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel2)
                                        .addComponent(txtNomPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel10)
                                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel3)
                                        .addComponent(cbxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel4)
                                        .addComponent(txtDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel11)
                                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel5)
                                        .addComponent(cbxTipo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(15, 15, 15)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel7)
                                        .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel12)
                                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel6)
                                        .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel13)
                                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel9)
                                        .addComponent(cbxTipo2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 11, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(btnGuardar)
                                        .addComponent(btnEditar)
                                        .addComponent(btnEliminar)
                                        .addComponent(btnLimpiar))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel8)
                                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnBuscar)
                                        .addComponent(btnOcupados))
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

    // Abre la misma cabina que ve el pasajero, en modo solo lectura y
    // con actualizacion automatica, para el vuelo seleccionado en la tabla.
    private void verAsientosOcupados() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un vuelo de la tabla para ver sus asientos.");
            return;
        }
        SeleccionarAsiento cabina = new SeleccionarAsiento(idSeleccionado, true);
        cabina.setTitle("Asientos del vuelo " + txtNomPasajero.getText().trim() + " (se actualiza solo)");
        cabina.setVisible(true);
    }

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed

        Administrador panel = new Administrador();
        panel.setVisible(true);
        panel.setLocationRelativeTo(null);

        this.dispose();

    }//GEN-LAST:event_btnVolverActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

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
            java.util.logging.Logger.getLogger(GestionVuelos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionVuelos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionVuelos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionVuelos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionVuelos().setVisible(true);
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
    private javax.swing.JButton btnOcupados;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbxTipo;
    private javax.swing.JComboBox<String> cbxTipo1;
    private javax.swing.JComboBox<String> cbxTipo2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtNomPasajero;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}

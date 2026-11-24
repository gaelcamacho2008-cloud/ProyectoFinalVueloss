package vista;

// Importación de las librerías necesarias de controladores, eventos, SQL, estructuras de datos y componentes gráficos Swing
import controlador.AvionControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.SeccionCabina;

/**
 * Pantalla de administración orientada a la creación y configuración integral
 * de un avión permitiendo gestionar hasta 3 clases de cabina diferenciadas:
 * <ul>
 * <li><b>Primera clase:</b> Pocos asientos, de mayor tamaño y comodidad
 * (opcional).</li>
 * <li><b>Segunda clase:</b> Capacidad moderada, asientos de tamaño mediano
 * (opcional).</li>
 * <li><b>Clase Económica:</b> Mayor volumen de asientos, tamaño compacto
 * (siempre incluida).</li>
 * </ul>
 *
 * Cada clase gestiona su propia cantidad de filas y distribución por letras
 * (donde las letras representan los asientos y el carácter "-" los pasillos).
 * La numeración de las filas es continua a través de todas las secciones (ej.
 * Primera 1-3, Segunda 4-8, Económica 9-30) para garantizar códigos de asiento
 * totalmente únicos.
 */
public class CrearAvion extends JFrame {

    // =====================================================
    // CONTROLADOR
    // =====================================================
    // Instancia del controlador para gestionar la lógica de negocio y operaciones transaccionales del avión
    private final AvionControlador controlador = new AvionControlador();

    // =====================================================
    // NOMBRES DE CLASE (se almacenan tal cual en la base de datos)
    // =====================================================
    private static final String CLASE_PRIMERA = "Primera";
    private static final String CLASE_SEGUNDA = "Segunda";
    private static final String CLASE_ECONOMICA = "Economica";

    // =====================================================
    // COMPONENTES - DATOS GENERALES DEL AVIÓN
    // =====================================================
    private JTextField txtModelo;
    private JTextField txtCapacidad;
    private JTextField txtEstado;

    private JComboBox<String> cmbAerolineas;
    private JComboBox<String> cmbAviones;

    private JButton btnGuardar;
    private JButton btnConfigurar;
    private JButton btnVolver;

    private JPanel pnlCabina;

    // =====================================================
    // COMPONENTES - PRIMERA CLASE
    // =====================================================
    private JCheckBox chkPrimera;
    private JTextField txtFilasPrimera;
    private JTextField txtDistribPrimera;

    // =====================================================
    // COMPONENTES - SEGUNDA CLASE
    // =====================================================
    private JCheckBox chkSegunda;
    private JTextField txtFilasSegunda;
    private JTextField txtDistribSegunda;

    // =====================================================
    // COMPONENTES - CLASE ECONÓMICA (siempre obligatoria)
    // =====================================================
    private JTextField txtFilasEconomica;
    private JTextField txtDistribEconomica;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================
    /**
     * Constructor de la ventana {@code CrearAvion}. Configura la interfaz
     * gráfica, aplica validaciones en los campos de texto, carga los listados
     * de aerolíneas y aviones existentes, establece valores de ejemplo
     * iniciales para visualizar la cabina y genera la vista previa inicial.
     */
    public CrearAvion() {

        iniciarVentana();
        Validar.soloLetras(txtEstado);
        Validar.soloLetrasYGuion(txtDistribPrimera, txtDistribSegunda, txtDistribEconomica);

        cargarAerolineas();
        cargarAviones();

        // Valores de ejemplo iniciales al abrir la ventana para mostrar la cabina completa de inmediato
        chkPrimera.setSelected(true);
        txtFilasPrimera.setText("3");
        txtDistribPrimera.setText("A-B");

        chkSegunda.setSelected(true);
        txtFilasSegunda.setText("5");
        txtDistribSegunda.setText("AB-CD");

        txtFilasEconomica.setText("20");
        txtDistribEconomica.setText("ABC-DEF");

        actualizarEstadoCampos();
        cambiarConfiguracion();
    }

    // =====================================================
    // CONFIGURAR VENTANA
    // =====================================================
    /**
     * Inicializa las propiedades visuales y estructurales de la ventana
     * (título, dimensiones, posición centrada, diseño general y comportamiento
     * de cierre), además de organizar el panel izquierdo de formularios con
     * scroll y el panel central para la cabina.
     */
    private void iniciarVentana() {

        setTitle("Crear avión");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        Estilo.estilizar(getContentPane());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // =================================================
        // PANEL IZQUIERDO (formulario con scroll debido a la cantidad de campos)
        // =================================================
        JPanel pnlDatos = new JPanel();
        pnlDatos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        pnlDatos.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // ---- Título principal ----
        JLabel titulo = new JLabel("CREAR AVIÓN");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridwidth = 2;
        pnlDatos.add(titulo, gbc);
        RecursosImagen.logoEnTitulo(titulo, "Logomarca.jpeg", 50, 50);

        // ---- Botón Volver ----
        btnVolver = new JButton("← Volver");
        gbc.gridy++;
        pnlDatos.add(btnVolver, gbc);
        btnVolver.addActionListener(e -> volver());

        // ---- Selección de Aerolínea ----
        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Aerolínea:"), gbc);
        cmbAerolineas = new JComboBox<>();
        gbc.gridx = 1;
        pnlDatos.add(cmbAerolineas, gbc);

        // ---- Campo Modelo ----
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Modelo:"), gbc);
        txtModelo = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtModelo, gbc);

        // ---- Campo Capacidad (solo lectura, cálculo automático) ----
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Capacidad total:"), gbc);
        txtCapacidad = new JTextField();
        txtCapacidad.setEditable(false);
        gbc.gridx = 1;
        pnlDatos.add(txtCapacidad, gbc);

        // ---- Campo Estado ----
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Estado:"), gbc);
        txtEstado = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtEstado, gbc);

        // =================================================
        // SECCIÓN: PRIMERA CLASE
        // =================================================
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel lblPrimera = new JLabel("PRIMERA CLASE (asientos grandes, pocos)");
        lblPrimera.setFont(new Font("Arial", Font.BOLD, 12));
        lblPrimera.setForeground(new Color(27, 38, 59));
        pnlDatos.add(lblPrimera, gbc);

        chkPrimera = new JCheckBox("Incluir primera clase");
        gbc.gridy++;
        pnlDatos.add(chkPrimera, gbc);
        chkPrimera.addActionListener(e -> actualizarEstadoCampos());

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Filas:"), gbc);
        txtFilasPrimera = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtFilasPrimera, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Distribución:"), gbc);
        txtDistribPrimera = new JTextField();
        txtDistribPrimera.setToolTipText("Ejemplo: A-B (2 asientos por fila, uno a cada lado del pasillo)");
        gbc.gridx = 1;
        pnlDatos.add(txtDistribPrimera, gbc);

        // =================================================
        // SECCIÓN: SEGUNDA CLASE
        // =================================================
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel lblSegunda = new JLabel("SEGUNDA CLASE (asientos medianos)");
        lblSegunda.setFont(new Font("Arial", Font.BOLD, 12));
        lblSegunda.setForeground(new Color(65, 90, 119));
        pnlDatos.add(lblSegunda, gbc);

        chkSegunda = new JCheckBox("Incluir segunda clase");
        gbc.gridy++;
        pnlDatos.add(chkSegunda, gbc);
        chkSegunda.addActionListener(e -> actualizarEstadoCampos());

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Filas:"), gbc);
        txtFilasSegunda = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtFilasSegunda, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Distribución:"), gbc);
        txtDistribSegunda = new JTextField();
        txtDistribSegunda.setToolTipText("Ejemplo: AB-CD (4 asientos por fila)");
        gbc.gridx = 1;
        pnlDatos.add(txtDistribSegunda, gbc);

        // =================================================
        // SECCIÓN: CLASE ECONÓMICA (siempre incluida)
        // =================================================
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel lblEconomica = new JLabel("ECONÓMICA (asientos pequeños, muchos)");
        lblEconomica.setFont(new Font("Arial", Font.BOLD, 12));
        lblEconomica.setForeground(new Color(13, 27, 42));
        pnlDatos.add(lblEconomica, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Filas:"), gbc);
        txtFilasEconomica = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtFilasEconomica, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Distribución:"), gbc);
        txtDistribEconomica = new JTextField();
        txtDistribEconomica.setToolTipText("Ejemplo: ABC-DEF (6 asientos por fila)");
        gbc.gridx = 1;
        pnlDatos.add(txtDistribEconomica, gbc);

        // =================================================
        // BOTONES DE ACCIÓN
        // =================================================
        btnConfigurar = new JButton("GENERAR VISTA PREVIA");
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        pnlDatos.add(btnConfigurar, gbc);
        btnConfigurar.addActionListener(e -> cambiarConfiguracion());

        btnGuardar = new JButton("GUARDAR AVIÓN");
        gbc.gridy++;
        pnlDatos.add(btnGuardar, gbc);
        btnGuardar.addActionListener(e -> guardarAvion());

        // =================================================
        // LISTADO DE AVIONES REGISTRADOS
        // =================================================
        gbc.gridy++;
        pnlDatos.add(new JLabel("Aviones registrados:"), gbc);

        cmbAviones = new JComboBox<>();
        gbc.gridy++;
        pnlDatos.add(cmbAviones, gbc);
        cmbAviones.addActionListener(e -> seleccionarAvion());

        JScrollPane scrollDatos = new JScrollPane(pnlDatos);
        scrollDatos.setPreferredSize(new Dimension(340, 700));
        scrollDatos.setBorder(BorderFactory.createEmptyBorder());
        add(scrollDatos, BorderLayout.WEST);

        // =================================================
        // PANEL CENTRAL PARA LA CABINA VISUAL
        // =================================================
        pnlCabina = new JPanel();
        pnlCabina.setLayout(new GridBagLayout());

        JScrollPane scrollCabina = new JScrollPane(pnlCabina);
        add(scrollCabina, BorderLayout.CENTER);
    }

    // =====================================================
    // HABILITAR / DESHABILITAR CAMPOS SEGÚN CHECKBOXES
    // =====================================================
    /**
     * Habilita o deshabilita dinámicamente los campos de texto de filas y
     * distribución de Primera y Segunda clase según el estado de sus
     * respectivos checkboxes.
     */
    private void actualizarEstadoCampos() {
        txtFilasPrimera.setEnabled(chkPrimera.isSelected());
        txtDistribPrimera.setEnabled(chkPrimera.isSelected());

        txtFilasSegunda.setEnabled(chkSegunda.isSelected());
        txtDistribSegunda.setEnabled(chkSegunda.isSelected());
    }

    // =====================================================
    // CARGAR AEROLÍNEAS
    // =====================================================
    /**
     * Consulta el listado de aerolíneas disponibles a través del controlador y
     * llena el componente desplegable (JComboBox) correspondiente.
     */
    private void cargarAerolineas() {
        cmbAerolineas.removeAllItems();

        try {
            controlador.listarAerolineas().forEach(a -> cmbAerolineas.addItem(a.toString()));

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando aerolíneas:\n" + e.getMessage());
        }
    }

    // =====================================================
    // CARGAR AVIONES
    // =====================================================
    /**
     * Consulta los aviones registrados en el sistema y puebla el menú
     * desplegable para permitir su selección y consulta posterior.
     */
    private void cargarAviones() {
        cmbAviones.removeAllItems();

        try {
            Map<Integer, String> aviones = controlador.listarAvionesParaCombo();

            for (Map.Entry<Integer, String> entry : aviones.entrySet()) {
                cmbAviones.addItem(entry.getKey() + " - " + entry.getValue());
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando aviones:\n" + e.getMessage());
        }
    }

    // =====================================================
    // LEER LAS SECCIONES DESDE LOS CAMPOS DEL FORMULARIO
    // =====================================================
    /**
     * Construye y valida la lista de secciones de cabina activas a partir de
     * los datos ingresados por el usuario en el formulario. Lanza una excepción
     * si algún valor es inválido.
     *
     * @return Lista de objetos {@code SeccionCabina} configurados.
     */
    private List<SeccionCabina> leerSeccionesDesdeFormulario() {
        List<SeccionCabina> secciones = new ArrayList<>();

        if (chkPrimera.isSelected()) {
            secciones.add(leerSeccion("Primera clase", CLASE_PRIMERA, txtFilasPrimera, txtDistribPrimera));
        }

        if (chkSegunda.isSelected()) {
            secciones.add(leerSeccion("Segunda clase", CLASE_SEGUNDA, txtFilasSegunda, txtDistribSegunda));
        }

        // La clase económica siempre se incluye por defecto
        secciones.add(leerSeccion("Económica", CLASE_ECONOMICA, txtFilasEconomica, txtDistribEconomica));

        return secciones;
    }

    /**
     * Valida y lee los datos específicos (filas y distribución) de una sección
     * de cabina en particular.
     *
     * @param etiqueta Descripción amigable de la clase.
     * @param nombreClase Nombre técnico de la clase.
     * @param campoFilas Campo de texto correspondiente al número de filas.
     * @param campoDistribucion Campo de texto correspondiente a la distribución
     * de asientos.
     * @return Un objeto {@code SeccionCabina} validado.
     */
    private SeccionCabina leerSeccion(String etiqueta, String nombreClase, JTextField campoFilas, JTextField campoDistribucion) {
        String filasTexto = campoFilas.getText().trim();

        if (filasTexto.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el número de filas de " + etiqueta + ".");
        }

        int filas;
        try {
            filas = Integer.parseInt(filasTexto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Las filas de " + etiqueta + " deben ser un número.");
        }

        if (filas <= 0) {
            throw new IllegalArgumentException("Las filas de " + etiqueta + " deben ser mayores que 0.");
        }

        String distribucion = campoDistribucion.getText().trim().toUpperCase();
        campoDistribucion.setText(distribucion);

        if (distribucion.isEmpty()) {
            throw new IllegalArgumentException("Ingrese la distribución de " + etiqueta + ".");
        }

        if (!distribucion.matches("[A-Z-]+")) {
            throw new IllegalArgumentException("La distribución de " + etiqueta + " solo puede tener letras y -.");
        }

        if (distribucion.startsWith("-") || distribucion.endsWith("-")) {
            throw new IllegalArgumentException("La distribución de " + etiqueta + " no puede comenzar ni terminar con -.");
        }

        SeccionCabina seccion = new SeccionCabina(nombreClase, filas, distribucion);

        if (seccion.asientosPorFila() <= 0) {
            throw new IllegalArgumentException(etiqueta + " debe tener al menos un asiento por fila.");
        }

        return seccion;
    }

    // =====================================================
    // CAMBIAR CONFIGURACIÓN VISUAL (botón "GENERAR VISTA PREVIA")
    // =====================================================
    /**
     * Procesa la configuración ingresada, calcula la capacidad total de
     * pasajeros del avión y actualiza de forma dinámica la vista previa gráfica
     * de la cabina.
     */
    private void cambiarConfiguracion() {
        try {
            List<SeccionCabina> secciones = leerSeccionesDesdeFormulario();

            int capacidadTotal = 0;
            for (SeccionCabina s : secciones) {
                capacidadTotal += s.totalAsientos();
            }

            txtCapacidad.setText(String.valueOf(capacidadTotal));
            configurarCabina(secciones);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // =====================================================
    // ESTILOS VISUALES POR CLASE DE ASIENTO
    // =====================================================
    /**
     * Define las dimensiones físicas del componente visual del asiento según la
     * clase.
     */
    private Dimension tamanoAsiento(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return new Dimension(72, 56);
            case CLASE_SEGUNDA:
                return new Dimension(58, 44);
            default:
                return new Dimension(42, 32);
        }
    }

    /**
     * Define el color de fondo del asiento según su categoría de clase.
     */
    private Color colorAsiento(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return new Color(224, 225, 221);
            case CLASE_SEGUNDA:
                return new Color(224, 225, 221);
            default:
                return new Color(119, 141, 169);
        }
    }

    /**
     * Define el tamaño de fuente para la etiqueta del asiento según la clase.
     */
    private int tamanoLetraAsiento(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return 15;
            case CLASE_SEGUNDA:
                return 12;
            default:
                return 10;
        }
    }

    /**
     * Define el color del título de la sección de cabina según su clase.
     */
    private Color colorTituloSeccion(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return new Color(27, 38, 59);
            case CLASE_SEGUNDA:
                return new Color(65, 90, 119);
            default:
                return new Color(13, 27, 42);
        }
    }

    // =====================================================
    // CREAR CABINA VISUAL (distribución gráfica de secciones)
    // =====================================================
    /**
     * Genera y organiza gráficamente la estructura completa de la cabina dentro
     * del panel visual, agrupando las secciones correspondientes y manteniendo
     * una numeración de filas continua.
     *
     * @param secciones Lista de secciones de cabina a renderizar.
     */
    private void configurarCabina(List<SeccionCabina> secciones) {
        pnlCabina.removeAll();
        pnlCabina.setLayout(new javax.swing.BoxLayout(pnlCabina, javax.swing.BoxLayout.Y_AXIS));

        List<SeccionCabina> primeraYSegunda = new ArrayList<>();
        List<SeccionCabina> economica = new ArrayList<>();

        for (SeccionCabina s : secciones) {
            if (CLASE_PRIMERA.equals(s.getNombreClase()) || CLASE_SEGUNDA.equals(s.getNombreClase())) {
                primeraYSegunda.add(s);
            } else {
                economica.add(s);
            }
        }

        // Contador de filas compartido para mantener una numeración continua en todo el avión
        int[] filaGlobal = {1};

        if (!primeraYSegunda.isEmpty()) {
            JPanel pnlGrupo = crearPanelGrupo(
                    "Primera y Segunda Clase",
                    primeraYSegunda,
                    filaGlobal
            );
            pnlGrupo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlCabina.add(pnlGrupo);
            pnlCabina.add(javax.swing.Box.createVerticalStrut(15));
        }

        if (!economica.isEmpty()) {
            JPanel pnlGrupo = crearPanelGrupo("Clase Económica", economica, filaGlobal);
            pnlGrupo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlCabina.add(pnlGrupo);
        }

        pnlCabina.revalidate();
        pnlCabina.repaint();
    }

    /**
     * Crea un panel contenedor con borde y título para un grupo de secciones de
     * cabina, renderizando la cuadrícula de asientos con sus letras de columna
     * y filas numeradas.
     *
     * @param tituloGrupo Título descriptivo del grupo.
     * @param grupo Lista de secciones que componen el grupo.
     * @param filaGlobal Arreglo que lleva el control continuo del número de
     * fila.
     * @return Un {@code JPanel} con la representación gráfica de las secciones.
     */
    private JPanel crearPanelGrupo(String tituloGrupo, List<SeccionCabina> grupo, int[] filaGlobal) {
        JPanel contenedor = new JPanel();
        contenedor.setLayout(new GridBagLayout());
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(65, 90, 119)),
                        tituloGrupo,
                        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                        javax.swing.border.TitledBorder.DEFAULT_POSITION,
                        new Font("Arial", Font.BOLD, 14)
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        int filaPanel = 0;

        for (SeccionCabina seccion : grupo) {
            String distribucion = seccion.getDistribucion();
            Dimension tamano = tamanoAsiento(seccion.getNombreClase());
            Color color = colorAsiento(seccion.getNombreClase());
            int tamanoLetra = tamanoLetraAsiento(seccion.getNombreClase());

            // ---- Subtítulo de clase (si el grupo contiene más de una sección) ----
            if (grupo.size() > 1) {
                gbc.gridx = 0;
                gbc.gridy = filaPanel++;
                gbc.gridwidth = distribucion.length() + 1;

                JLabel lblClase = new JLabel(
                        seccion.getNombreClase().toUpperCase()
                        + " (" + seccion.totalAsientos() + " asientos)"
                );
                lblClase.setFont(new Font("Arial", Font.BOLD, 13));
                lblClase.setForeground(colorTituloSeccion(seccion.getNombreClase()));
                contenedor.add(lblClase, gbc);

                gbc.gridwidth = 1;
            }

            // ---- Renderizado de las letras de las columnas ----
            gbc.gridy = filaPanel++;

            for (int c = 0; c < distribucion.length(); c++) {
                gbc.gridx = c + 1;
                char letra = distribucion.charAt(c);

                if (letra == '-') {
                    JLabel pasillo = new JLabel("");
                    pasillo.setPreferredSize(new Dimension(28, 26));
                    contenedor.add(pasillo, gbc);
                } else {
                    JLabel lbl = new JLabel(String.valueOf(letra), SwingConstants.CENTER);
                    lbl.setPreferredSize(new Dimension(tamano.width, 26));
                    lbl.setFont(new Font("Arial", Font.BOLD, 13));
                    contenedor.add(lbl, gbc);
                }
            }

            // ---- Renderizado de las filas de asientos de la sección ----
            for (int f = 0; f < seccion.getFilas(); f++) {
                gbc.gridy = filaPanel++;
                gbc.gridx = 0;

                JLabel numero = new JLabel(String.valueOf(filaGlobal[0]), SwingConstants.CENTER);
                numero.setPreferredSize(new Dimension(30, tamano.height));
                numero.setFont(new Font("Arial", Font.BOLD, 12));
                contenedor.add(numero, gbc);

                for (int c = 0; c < distribucion.length(); c++) {
                    gbc.gridx = c + 1;
                    char letra = distribucion.charAt(c);

                    if (letra == '-') {
                        JLabel pasillo = new JLabel("");
                        pasillo.setPreferredSize(new Dimension(28, tamano.height));
                        contenedor.add(pasillo, gbc);
                    } else {
                        JLabel asiento = new JLabel(filaGlobal[0] + String.valueOf(letra), SwingConstants.CENTER);
                        asiento.setPreferredSize(tamano);
                        asiento.setOpaque(true);
                        asiento.setBackground(color);
                        asiento.setFont(new Font("Arial", Font.BOLD, tamanoLetra));
                        asiento.setBorder(BorderFactory.createLineBorder(new Color(13, 27, 42)));
                        contenedor.add(asiento, gbc);
                    }
                }

                filaGlobal[0]++;
            }

            // ---- Espaciado entre clases del mismo grupo ----
            gbc.gridx = 0;
            gbc.gridy = filaPanel++;
            gbc.gridwidth = distribucion.length() + 1;
            JLabel espacio = new JLabel(" ");
            espacio.setPreferredSize(new Dimension(10, 12));
            contenedor.add(espacio, gbc);
            gbc.gridwidth = 1;
        }

        return contenedor;
    }

    // =====================================================
    // GUARDAR AVIÓN
    // =====================================================
    /**
     * Valida la información general del avión y de sus secciones de cabina, y
     * ejecuta la persistencia de los datos (avión, configuración de clases y
     * asientos) mediante una única transacción en la base de datos.
     */
    private void guardarAvion() {
        try {
            String modelo = txtModelo.getText().trim();
            String estado = txtEstado.getText().trim();

            if (cmbAerolineas.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una aerolínea.");
                return;
            }

            String aerolineaSeleccionada = cmbAerolineas.getSelectedItem().toString();
            int idAerolinea = Integer.parseInt(aerolineaSeleccionada.split(" - ")[0]);

            if (modelo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el modelo del avión.");
                return;
            }

            if (estado.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el estado del avión.");
                return;
            }

            // Lee y valida las secciones activas según los checkboxes seleccionados
            List<SeccionCabina> secciones = leerSeccionesDesdeFormulario();

            // Realiza el almacenamiento transaccional del avión junto con sus asientos y clases
            int idAvion = controlador.crearAvionConClases(modelo, estado, idAerolinea, secciones);

            int capacidadTotal = 0;
            StringBuilder resumen = new StringBuilder();
            for (SeccionCabina s : secciones) {
                capacidadTotal += s.totalAsientos();
                resumen.append("\n - ").append(s.getNombreClase())
                        .append(": ").append(s.getFilas()).append(" filas x ")
                        .append(s.asientosPorFila()).append(" asientos = ")
                        .append(s.totalAsientos()).append(" asientos");
            }

            txtCapacidad.setText(String.valueOf(capacidadTotal));
            cargarAviones();

            for (int i = 0; i < cmbAviones.getItemCount(); i++) {
                String item = cmbAviones.getItemAt(i);
                if (item.startsWith(idAvion + " - ")) {
                    cmbAviones.setSelectedIndex(i);
                    break;
                }
            }

            configurarCabina(secciones);

            JOptionPane.showMessageDialog(this,
                    "AVIÓN GUARDADO CORRECTAMENTE\n\n"
                    + "ID: " + idAvion
                    + "\nModelo: " + modelo
                    + "\nCapacidad total: " + capacidadTotal
                    + resumen);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El número de filas debe ser válido.");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "ERROR AL GUARDAR:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // =====================================================
    // SELECCIONAR AVIÓN EXISTENTE
    // =====================================================
    /**
     * Captura el avión seleccionado desde el menú desplegable de registros
     * existentes y procede a cargar sus detalles y configuración en la
     * interfaz.
     */
    private void seleccionarAvion() {
        if (cmbAviones.getSelectedItem() == null) {
            return;
        }

        try {
            String seleccionado = cmbAviones.getSelectedItem().toString();
            int idAvion = Integer.parseInt(seleccionado.split(" - ")[0]);
            cargarAvion(idAvion);

        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    // =====================================================
    // CARGAR AVIÓN EXISTENTE (datos generales + secciones)
    // =====================================================
    /**
     * Consulta los datos detallados y las secciones de cabina asociadas a un
     * avión existente a partir de su identificador único para mostrarlos en la
     * interfaz.
     *
     * @param idAvion Identificador único del avión a consultar.
     */
    private void cargarAvion(int idAvion) {
        try {
            modelo.Avion avion = controlador.obtenerAvion(idAvion);

            if (avion == null) {
                return;
            }

            txtModelo.setText(avion.getModelo());
            txtCapacidad.setText(String.valueOf(avion.getCapacidadTotal()));
            txtEstado.setText(avion.getEstado());

            cargarSeccionesCabina(idAvion);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando avión:\n" + e.getMessage());
        }
    }

    // =====================================================
    // CARGAR SECCIONES DE CABINA DESDE LA BASE DE DATOS
    // =====================================================
    /**
     * Consulta y distribuye en los componentes del formulario las secciones de
     * cabina registradas previamente para un avión específico.
     *
     * @param idAvion Identificador único del avión.
     */
    private void cargarSeccionesCabina(int idAvion) {
        try {
            List<SeccionCabina> secciones = controlador.obtenerSeccionesCabina(idAvion);

            // Restablece los bloques de configuración antes de rellenar con los nuevos datos
            chkPrimera.setSelected(false);
            txtFilasPrimera.setText("");
            txtDistribPrimera.setText("");

            chkSegunda.setSelected(false);
            txtFilasSegunda.setText("");
            txtDistribSegunda.setText("");

            txtFilasEconomica.setText("");
            txtDistribEconomica.setText("");

            for (SeccionCabina s : secciones) {
                switch (s.getNombreClase()) {
                    case CLASE_PRIMERA:
                        chkPrimera.setSelected(true);
                        txtFilasPrimera.setText(String.valueOf(s.getFilas()));
                        txtDistribPrimera.setText(s.getDistribucion());
                        break;
                    case CLASE_SEGUNDA:
                        chkSegunda.setSelected(true);
                        txtFilasSegunda.setText(String.valueOf(s.getFilas()));
                        txtDistribSegunda.setText(s.getDistribucion());
                        break;
                    default:
                        txtFilasEconomica.setText(String.valueOf(s.getFilas()));
                        txtDistribEconomica.setText(s.getDistribucion());
                        break;
                }
            }

            actualizarEstadoCampos();

            if (!secciones.isEmpty()) {
                configurarCabina(secciones);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando configuración:\n" + e.getMessage());
        }
    }

    // =====================================================
    // VOLVER AL PANEL DE ADMINISTRADOR
    // =====================================================
    /**
     * Cierra la ventana actual de gestión de aviones y retorna al panel
     * principal del administrador.
     */
    private void volver() {
        Administrador panel = new Administrador();
        panel.setVisible(true);
        this.dispose();
    }

    // =====================================================
    // MAIN
    // =====================================================
    public static void main(String[] args) {

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        java.awt.EventQueue.invokeLater(() -> {
            CrearAvion ventana = new CrearAvion();
            ventana.setVisible(true);
        });
    }
}

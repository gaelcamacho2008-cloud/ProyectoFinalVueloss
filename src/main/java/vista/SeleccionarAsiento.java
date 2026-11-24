package vista; // Define el paquete al que pertenece esta clase (capa de vista / interfaz gráfica)

import controlador.AsientoVueloControlador; // Importa el controlador encargado de gestionar los asientos del vuelo en la base de datos
import java.awt.BorderLayout; // Importa el gestor de diseño BorderLayout para organizar componentes por regiones
import java.awt.Color; // Importa la clase Color para gestionar y asignar colores
import java.awt.Dimension; // Importa Dimension para definir tamaños preferidos de los componentes
import java.awt.Font; // Importa la clase Font para configurar tipos, estilos y tamaños de fuentes tipográficas
import java.awt.GridBagConstraints; // Importa las restricciones de diseño para GridBagLayout
import java.awt.GridBagLayout; // Importa GridBagLayout para organizar elementos en cuadrículas flexibles
import java.awt.Insets; // Importa Insets para manejar los márgenes de espacio exterior en componentes
import java.sql.SQLException; // Importa la excepción para manejar errores en operaciones SQL de la base de datos
import java.util.ArrayList; // Importa ArrayList para crear listas dinámicas
import java.util.List; // Importa la interfaz List de Java
import java.util.Map; // Importa la interfaz Map para colecciones de tipo clave-valor
import java.util.TreeMap; // Importa TreeMap para mantener elementos ordenados automáticamente por clave
import javax.swing.BorderFactory; // Importa BorderFactory para crear bordes y líneas divisorias
import javax.swing.Box; // Importa Box para generar espacios y separadores flexibles
import javax.swing.BoxLayout; // Importa BoxLayout para alinear componentes vertical u horizontalmente
import javax.swing.JButton; // Importa JButton para botones interactivos
import javax.swing.JFrame; // Importa JFrame para crear la ventana principal de la interfaz
import javax.swing.JLabel; // Importa JLabel para mostrar textos, títulos o etiquetas
import javax.swing.JOptionPane; // Importa JOptionPane para mostrar mensajes emergentes de alerta o confirmación
import javax.swing.JPanel; // Importa JPanel para agrupar componentes visuales
import javax.swing.JScrollPane; // Importa JScrollPane para agregar barras de desplazamiento deslizables
import javax.swing.SwingConstants; // Importa constantes de alineación de texto
import modelo.AsientoVuelo; // Importa la clase modelo AsientoVuelo que representa los datos de los asientos

public class SeleccionarAsiento extends JFrame { // Declara la clase principal de selección de asientos que hereda de JFrame

    private JPanel pnlAsientos; // Panel contenedor donde se dibujarán los asientos de la cabina
    private JButton btnConfirmar; // Botón para confirmar el asiento seleccionado
    private JButton btnVolver; // Botón para regresar o cerrar la ventana
    private JLabel lblSeleccionado; // Etiqueta informativa que muestra el asiento elegido actualmente

    // Instancia del controlador de asientos de vuelo para comunicarse con la base de datos
    private final AsientoVueloControlador controlador
            = new AsientoVueloControlador();

    private int idVuelo; // Identificador del vuelo actual

    // Modo administrador: misma cabina del pasajero, pero solo para ver (no se puede elegir) y se refresca sola cada pocos segundos.
    private boolean soloLectura = false;
    private javax.swing.Timer timerRefresco; // Temporizador para actualizar la vista automáticamente en modo solo lectura

    private int idAsientoSeleccionado = -1; // Almacena el ID interno del asiento seleccionado (-1 si no hay ninguno)

    private JLabel asientoSeleccionado; // Referencia gráfica al JLabel del asiento elegido
    private AsientoVuelo datoSeleccionado; // Objeto con los datos detallados del asiento seleccionado

    // Datos del pasajero para continuar el flujo de compra (equipaje) despues de confirmar el asiento.
    private int idPasajero = -1;
    private String nombrePasajero = "";

    // Constructor básico que recibe únicamente el ID del vuelo
    public SeleccionarAsiento(int idVuelo) {

        this.idVuelo = idVuelo;

        iniciarVentana(); // Configura y dibuja los componentes de la interfaz
        cargarAsientos(); // Carga y renderiza los asientos desde la base de datos
    }

    // Constructor sobrecargado para permitir abrir la ventana en modo administrador (solo lectura con refresco automático)
    public SeleccionarAsiento(int idVuelo, boolean soloLectura) {

        this.idVuelo = idVuelo;
        this.soloLectura = soloLectura;

        iniciarVentana();
        cargarAsientos();

        // Si está en modo solo lectura, activa un temporizador para refrescar el estado de los asientos cada 3 segundos
        if (soloLectura) {
            timerRefresco = new javax.swing.Timer(3000, e -> cargarAsientos());
            timerRefresco.start();
            // Asegura detener el temporizador cuando se cierre la ventana para evitar fugas de memoria
            addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    timerRefresco.stop();
                }
            });
        }
    }

    // Constructor sobrecargado para el flujo de compra completo (recibe vuelo, pasajero y nombre)
    public SeleccionarAsiento(int idVuelo, int idPasajero, String nombrePasajero) {

        this(idVuelo); // Llama al constructor base del vuelo

        this.idPasajero = idPasajero;
        this.nombrePasajero = nombrePasajero;
    }

    // Método privado para inicializar la estructura visual y los contenedores de la ventana
    private void iniciarVentana() {

        setTitle("Selección de asiento");
        setSize(900, 650);
        setLocationRelativeTo(null); // Centra la ventana en la pantalla

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana sin finalizar toda la aplicación

        setLayout(new BorderLayout());

        // PANEL DE ASIENTOS (con scroll, la cabina puede ser mas alta que la ventana si el avion tiene muchas filas)
        pnlAsientos = new JPanel();
        pnlAsientos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(pnlAsientos); // Envuelve el panel de asientos en un scroll desplazable
        scroll.getVerticalScrollBar().setUnitIncrement(16); // Ajusta la velocidad de desplazamiento de la rueda del mouse
        add(scroll, BorderLayout.CENTER);

        // LEYENDA: Agrega la barra superior con el título y las referencias de colores de las clases y estados
        add(Estilo.conTitulo("SELECCIONAR ASIENTO", construirLeyenda()), BorderLayout.NORTH);

        // PANEL INFERIOR: Contiene la etiqueta de selección y los botones de acción
        JPanel pnlInferior = new JPanel();

        lblSeleccionado
                = new JLabel("Asiento seleccionado: Ninguno");

        btnConfirmar
                = new JButton("CONFIRMAR ASIENTO");

        btnVolver
                = new JButton("VOLVER");

        pnlInferior.add(lblSeleccionado);
        pnlInferior.add(btnConfirmar);
        pnlInferior.add(btnVolver);

        Estilo.barraInferior(pnlInferior); // Aplica estilos visuales a la barra inferior
        add(pnlInferior, BorderLayout.SOUTH);

        // Configura los eventos (listeners) de los botones principales
        btnConfirmar.addActionListener(e
                -> confirmarAsiento());

        btnVolver.addActionListener(e
                -> dispose()); // Cierra la ventana actual al hacer clic en volver

        Estilo.estilizar(getContentPane()); // Aplica estilos estéticos globales a la ventana

        // Configuración adicional si la ventana se abrió en modo administrador (solo lectura)
        if (soloLectura) {
            setTitle("Asientos ocupados del vuelo (se actualiza solo)");
            btnConfirmar.setVisible(false); // Oculta el botón de confirmar ya que no se pueden elegir asientos
            lblSeleccionado.setText("Vista del administrador - se actualiza cada 3 segundos");
        }
    }

    // Método para construir el panel de leyenda superior que indica los colores de cada clase y estado
    private JPanel construirLeyenda() {

        JPanel pnlLeyenda = new JPanel();

        pnlLeyenda.add(chipLeyenda("Primera", colorPorClase("Primera")));
        pnlLeyenda.add(chipLeyenda("Segunda", colorPorClase("Segunda")));
        pnlLeyenda.add(chipLeyenda("Económica", colorPorClase("Economica")));
        pnlLeyenda.add(chipLeyenda("Ocupado", new Color(13, 27, 42)));
        pnlLeyenda.add(chipLeyenda("Seleccionado", new Color(27, 38, 59)));

        return pnlLeyenda;
    }

    // Método auxiliar para crear un pequeño chip visual con un cuadro de color y su respectivo texto explicativo
    private JPanel chipLeyenda(String texto, Color color) {

        JPanel chip = new JPanel();

        JLabel cuadro = new JLabel("  ");
        cuadro.setOpaque(true);
        cuadro.setBackground(color);
        cuadro.setPreferredSize(new Dimension(16, 16));
        cuadro.setBorder(BorderFactory.createLineBorder(new Color(13, 27, 42)));

        chip.add(cuadro);
        chip.add(new JLabel(texto));

        return chip;
    }

    // Método para consultar y cargar dinámicamente los asientos del vuelo desde la base de datos
    private void cargarAsientos() {

        try {

            List<AsientoVuelo> lista
                    = controlador.listarPorVuelo(idVuelo); // Obtiene la lista completa de asientos del vuelo

            pnlAsientos.removeAll(); // Limpia el panel antes de volver a pintarlo
            pnlAsientos.setLayout(new BoxLayout(pnlAsientos, BoxLayout.Y_AXIS));

            if (lista.isEmpty()) {

                JLabel lblVacio = new JLabel(
                        "Este vuelo todavía no tiene asientos generados.");
                pnlAsientos.add(lblVacio);

            } else {

                // Agrupa filas consecutivas que comparten la misma clase (igual que se generaron en CrearAvion: Primera, luego Segunda, luego Economica).
                List<List<AsientoVuelo>> bloques = new ArrayList<>();

                String claseActual = null;
                List<AsientoVuelo> bloqueActual = null;

                for (AsientoVuelo a : lista) {

                    String clase = a.getClaseAsiento() == null ? "" : a.getClaseAsiento();

                    if (!clase.equals(claseActual)) {
                        bloqueActual = new ArrayList<>();
                        bloques.add(bloqueActual);
                        claseActual = clase;
                    }

                    bloqueActual.add(a);
                }

                // Recorre cada bloque de clase para construir su respectivo panel visual
                for (List<AsientoVuelo> bloque : bloques) {

                    JPanel panelBloque = construirPanelBloque(bloque);
                    panelBloque.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

                    pnlAsientos.add(panelBloque);
                    pnlAsientos.add(Box.createVerticalStrut(15)); // Espaciador vertical entre bloques de clases
                }
            }

            pnlAsientos.revalidate(); // Refresca el diseño del contenedor
            pnlAsientos.repaint(); // Redibuja los componentes en pantalla

        } catch (SQLException e) {

            if (soloLectura) {
                System.err.println("No se pudo refrescar los asientos: " + e.getMessage());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Error cargando los asientos:\n"
                        + e.getMessage());
            }
        }
    }

    /**
     * Dibuja un bloque de cabina (una clase) tal como quedó configurado el
     * avion: una fila por cada fila real, con los asientos en su columna real y
     * huecos donde va el pasillo.
     */
    private JPanel construirPanelBloque(List<AsientoVuelo> bloque) {

        String clase = bloque.get(0).getClaseAsiento();
        String tituloClase = (clase == null || clase.isEmpty()) ? "Asientos" : clase;

        int maxColumna = 0;
        for (AsientoVuelo a : bloque) {
            maxColumna = Math.max(maxColumna, a.getColumna());
        }

        JPanel contenedor = new JPanel(new GridBagLayout());
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(65, 90, 119)),
                        tituloClase,
                        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                        javax.swing.border.TitledBorder.DEFAULT_POSITION,
                        new Font("Arial", Font.BOLD, 13)
                ),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        // Agrupa por fila real, y dentro de cada fila por columna real.
        TreeMap<Integer, TreeMap<Integer, AsientoVuelo>> porFila = new TreeMap<>();

        for (AsientoVuelo a : bloque) {
            porFila.computeIfAbsent(a.getFila(), k -> new TreeMap<>())
                    .put(a.getColumna(), a);
        }

        int filaPanel = 0;

        // Recorre cada fila del avión para posicionar los números de fila y los asientos correspondientes
        for (Map.Entry<Integer, TreeMap<Integer, AsientoVuelo>> entry : porFila.entrySet()) {

            int numeroFila = entry.getKey();
            TreeMap<Integer, AsientoVuelo> porColumna = entry.getValue();

            gbc.gridy = filaPanel++;
            gbc.gridx = 0;

            // Etiqueta que muestra el número de la fila al costado izquierdo
            JLabel numero = new JLabel(String.valueOf(numeroFila), SwingConstants.CENTER);
            numero.setPreferredSize(new Dimension(28, 40));
            numero.setFont(new Font("Arial", Font.BOLD, 12));
            contenedor.add(numero, gbc);

            for (int c = 1; c <= maxColumna; c++) {

                gbc.gridx = c;

                AsientoVuelo asientoDato = porColumna.get(c);

                if (asientoDato == null) {

                    // No hay asiento en esta columna de esta fila: se pinta un espacio vacío representando el pasillo.
                    JLabel pasillo = new JLabel("");
                    pasillo.setPreferredSize(new Dimension(22, 40));
                    contenedor.add(pasillo, gbc);
                    continue;
                }

                JLabel lblAsiento = new JLabel(
                        asientoDato.getNumeroAsiento(), SwingConstants.CENTER);

                lblAsiento.setPreferredSize(new Dimension(56, 40));
                lblAsiento.setOpaque(true);
                lblAsiento.setFont(new Font("Arial", Font.BOLD, 12));
                lblAsiento.setBorder(BorderFactory.createLineBorder(new Color(13, 27, 42)));

                boolean ocupado = "Ocupado".equalsIgnoreCase(asientoDato.getEstado());

                // Define el color de fondo según si el asiento está ocupado o pertenece a una clase específica
                Color colorBase = ocupado ? new Color(13, 27, 42) : colorPorClase(clase);
                lblAsiento.setBackground(colorBase);
                lblAsiento.putClientProperty("colorOriginal", colorBase); // Guarda el color original como propiedad del componente
                if (!ocupado) {
                    int brillo = colorBase.getRed() + colorBase.getGreen() + colorBase.getBlue();
                    lblAsiento.setForeground(brillo < 400 ? new Color(224, 225, 221) : new Color(27, 38, 59));
                }

                if (ocupado) {
                    lblAsiento.setForeground(new Color(224, 225, 221));

                    // Modo administrador: clic en un asiento ocupado muestra el pasajero que lo tiene.
                    if (soloLectura) {

                        final int idAsientoVuelo = asientoDato.getIdAsientoVuelo();
                        final String numeroAsiento = asientoDato.getNumeroAsiento();

                        lblAsiento.setCursor(java.awt.Cursor.getPredefinedCursor(
                                java.awt.Cursor.HAND_CURSOR));
                        lblAsiento.setToolTipText("Clic para ver el pasajero");

                        // Agrega evento de clic para consultar los datos del pasajero que ocupa el asiento
                        lblAsiento.addMouseListener(
                                new java.awt.event.MouseAdapter() {

                            @Override
                            public void mouseClicked(java.awt.event.MouseEvent e) {

                                mostrarPasajeroDeAsiento(idAsientoVuelo, numeroAsiento);
                            }
                        });
                    }
                } else if (!soloLectura) {

                    int idAsiento = asientoDato.getIdAsiento();

                    // Si no está ocupado y no es solo lectura, permite hacer clic para seleccionar el asiento
                    lblAsiento.addMouseListener(
                            new java.awt.event.MouseAdapter() {

                        @Override
                        public void mouseClicked(java.awt.event.MouseEvent e) {

                            seleccionarAsiento(lblAsiento, idAsiento, asientoDato);
                        }
                    });
                }

                contenedor.add(lblAsiento, gbc);
            }
        }

        return contenedor;
    }

    // Muestra el nombre del pasajero que ocupa el asiento (vista admin).
    private void mostrarPasajeroDeAsiento(int idAsientoVuelo, String numeroAsiento) {

        try {

            String[] pasajero = controlador.obtenerPasajeroDeAsiento(idAsientoVuelo);

            if (pasajero == null || pasajero[0] == null || pasajero[0].trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "El asiento " + numeroAsiento + " está ocupado, pero todavía no\n"
                        + "tiene un pasajero asociado (compra en proceso).",
                        "Asiento " + numeroAsiento,
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Documento: " + (pasajero[1] == null ? "" : pasajero[1] + " ")
                    + (pasajero[2] == null ? "" : pasajero[2]) + "\n"
                    + "Pasajero: " + pasajero[0],
                    "Asiento " + numeroAsiento,
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo consultar el pasajero:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método auxiliar que retorna un color específico según la clase del asiento
    private Color colorPorClase(String clase) {

        if (clase == null) {
            return new Color(65, 90, 119);
        }

        switch (clase) {
            case "Primera":
                return new Color(224, 225, 221);
            case "Segunda":
                return new Color(119, 141, 169);
            default:
                return new Color(65, 90, 119);
        }
    }

    // Método para gestionar la selección visual de un asiento libre por parte del pasajero
    private void seleccionarAsiento(
            JLabel asiento,
            int idAsiento,
            AsientoVuelo dato) {

        // Si ya había uno seleccionado, lo devuelve a su color original (no siempre es verde: depende de la clase del asiento).
        if (asientoSeleccionado != null) {

            Color colorOriginal
                    = (Color) asientoSeleccionado.getClientProperty("colorOriginal");

            asientoSeleccionado.setBackground(colorOriginal);
            int brillo = colorOriginal.getRed() + colorOriginal.getGreen() + colorOriginal.getBlue();
            asientoSeleccionado.setForeground(brillo < 400 ? new Color(224, 225, 221) : new Color(27, 38, 59));
            asientoSeleccionado.setBorder(BorderFactory.createLineBorder(new Color(13, 27, 42)));
        }

        asientoSeleccionado = asiento;

        idAsientoSeleccionado = idAsiento;
        datoSeleccionado = dato;

        // Cambia el aspecto visual del asiento recién seleccionado (fondo oscuro y borde resaltado)
        asiento.setBackground(new Color(27, 38, 59));
        asiento.setForeground(new Color(224, 225, 221));
        asiento.setBorder(BorderFactory.createLineBorder(new Color(119, 141, 169), 3));

        lblSeleccionado.setText(
                "Asiento seleccionado: "
                + asiento.getText());
    }

    // Método que se ejecuta al presionar el botón "CONFIRMAR ASIENTO"
    private void confirmarAsiento() {

        if (idAsientoSeleccionado == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un asiento.");

            return;
        }

        try {

            // Un pasajero solo puede ocupar un asiento por vuelo (se revisa de nuevo aqui por si compro otro tiquete con la ventana abierta).
            if (idPasajero != -1) {
                try {
                    new controlador.ReservaControlador()
                            .verificarPasajeroSinAsiento(idPasajero, idVuelo);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Ya tiene asiento en este vuelo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            boolean ocupado
                    = controlador.ocuparAsiento(
                            idVuelo,
                            idAsientoSeleccionado); // Intenta marcar el asiento como ocupado en la base de datos

            if (!ocupado) {

                JOptionPane.showMessageDialog(
                        this,
                        "Este asiento acaba de ser "
                        + "ocupado por otro pasajero.");

                cargarAsientos(); // Recarga los asientos para actualizar el estado actual de la cabina

                idAsientoSeleccionado = -1;
                asientoSeleccionado = null;
                datoSeleccionado = null;

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Asiento confirmado correctamente.");

            // Si venimos del flujo de compra del pasajero, seguimos con la selección de equipaje. Si la ventana se abrió de forma independiente (idPasajero == -1) simplemente se cierra.
            if (idPasajero != -1) {

                CompraTiquete compra = new CompraTiquete();
                compra.idVuelo = idVuelo;
                compra.idPasajero = idPasajero;
                compra.nombrePasajero = nombrePasajero;
                compra.idAsiento = idAsientoSeleccionado;
                if (datoSeleccionado != null) {
                    compra.idAsientoVuelo = datoSeleccionado.getIdAsientoVuelo();
                    compra.numeroAsiento = datoSeleccionado.getNumeroAsiento();
                    compra.claseAsiento = datoSeleccionado.getClaseAsiento();
                }

                SeleccionarEquipaje_Pasajero equipaje
                        = new SeleccionarEquipaje_Pasajero(compra);

                equipaje.setVisible(true);
                equipaje.setLocationRelativeTo(null);
            }

            dispose(); // Cierra la ventana de selección de asiento actual

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al confirmar el asiento:\n"
                    + e.getMessage());
        }
    }
}

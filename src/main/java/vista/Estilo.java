// Declaración del paquete al que pertenece esta clase dentro de la arquitectura del proyecto
package vista;

// Importación de la clase BorderLayout para organizar componentes en regiones (Norte, Sur, Este, Oeste, Centro)
import java.awt.BorderLayout;
// Importación de la clase Color para definir y utilizar colores personalizados en la interfaz gráfica
import java.awt.Color;
// Importación de la interfaz Component, clase base para todos los elementos gráficos en Swing/AWT
import java.awt.Component;
// Importación de la clase Container, contenedor base para agrupar múltiples componentes gráficos
import java.awt.Container;
// Importación de la clase Dimension para especificar el ancho y alto de los componentes
import java.awt.Dimension;
// Importación del gestor de diseño FlowLayout para organizar componentes horizontalmente en secuencia
import java.awt.FlowLayout;
// Importación de la clase Font para personalizar la familia, tamaño y estilo de las tipografías
import java.awt.Font;
// Importación de GridBagConstraints para definir la posición y restricciones dentro de un GridBagLayout
import java.awt.GridBagConstraints;
// Importación del gestor de diseño GridBagLayout para organizar componentes en una cuadrícula flexible
import java.awt.GridBagLayout;
// Importación de la clase Insets para definir los márgenes e internados (padding) alrededor de un componente
import java.awt.Insets;
// Importación de la clase Rectangle para definir áreas rectangulares mediante coordenadas y dimensiones
import java.awt.Rectangle;
// Importación de la clase adaptadora ComponentAdapter para escuchar eventos de cambio en componentes
import java.awt.event.ComponentAdapter;
// Importación de la clase ComponentEvent que contiene la información de eventos del componente (redimensionar, mover)
import java.awt.event.ComponentEvent;
// Importación de la implementación de lista dinámica ArrayList
import java.util.ArrayList;
// Importación de la clase de utilidades Collections para realizar ordenamientos e intervenciones en colecciones
import java.util.Collections;
// Importación de IdentityHashMap para almacenar pares clave-valor basándose en la identidad de referencia de objetos
import java.util.IdentityHashMap;
// Importación de la interfaz List para el manejo de colecciones de elementos ordenados
import java.util.List;
// Importación de la interfaz Map para la gestión de colecciones de tipo clave-valor
import java.util.Map;
// Importación de AbstractButton, clase base para botones, casillas de verificación y botones de radio
import javax.swing.AbstractButton;
// Importación de la fábrica de bordes BorderFactory para la creación de marcos y bordes decorativos
import javax.swing.BorderFactory;
// Importación del componente de botón de acción JButton
import javax.swing.JButton;
// Importación de JComponent, clase base de la cual heredan casi todos los componentes visuales de Swing
import javax.swing.JComponent;
// Importación del componente de etiqueta de texto/imagen JLabel
import javax.swing.JLabel;
// Importación del contenedor de paneles JPanel
import javax.swing.JPanel;
// Importación del contenedor desplazable JScrollPane
import javax.swing.JScrollPane;
// Importación del componente de tabla JTable
import javax.swing.JTable;
// Importación del campo de texto de una sola línea JTextField
import javax.swing.JTextField;
// Importación de JViewport para manejar el área visible dentro de un JScrollPane
import javax.swing.JViewport;
// Importación de la interfaz Scrollable para personalizar el comportamiento del desplazamiento
import javax.swing.Scrollable;
// Importación de la interfaz SwingConstants para alineaciones de texto y componentes
import javax.swing.SwingConstants;
// Importación del gestor UIManager para controlar el aspecto visual global (Look and Feel)
import javax.swing.UIManager;
// Importación del renderizador por defecto para las celdas de las tablas Swing
import javax.swing.table.DefaultTableCellRenderer;
// Importación de la clase que administra la cabecera visual de un JTable
import javax.swing.table.JTableHeader;

/**
 * Diseño visual de SkyTravel (solo apariencia, nada de lógica).
 *
 * Utiliza exclusivamente los colores de la paleta "Gestión de vuelos": #0D1B2A,
 * #1B263B, #415A77, #778DA9 y #E0E1DD.
 *
 * Reutiliza los MISMOS componentes de cada pantalla (campos, botones, tablas,
 * etiquetas): solo cambia su ubicación y estilo visual, por lo que la
 * funcionalidad y los eventos se mantienen intactos.
 *
 * @author Mrneg
 */
// Declaración de la clase pública y final Estilo (no puede ser heredada por otra clase)
public final class Estilo {

    // Constructor privado para evitar la instanciación directa de esta clase utilitaria
    private Estilo() {
    }

    // ---------------------------------------------------------------
    // Paleta de Colores Corporativa
    // ---------------------------------------------------------------
    // Definición de la constante estática para el tono azul muy oscuro (#0D1B2A)
    public static final Color NEGRO = new Color(13, 27, 42);     // #0D1B2A (Tono oscuro principal)
    // Definición de la constante estática para el tono azul noche (#1B263B)
    public static final Color NOCHE = new Color(27, 38, 59);     // #1B263B (Azul noche para encabezados)
    // Definición de la constante estática para el tono azul acero (#415A77)
    public static final Color ACERO = new Color(65, 90, 119);    // #415A77 (Azul acero para bordes y selección)
    // Definición de la constante estática para el tono gris azulado (#778DA9)
    public static final Color GRIS = new Color(119, 141, 169);   // #778DA9 (Gris azulado para fondos secundarios)
    // Definición de la constante estática para el tono crema claro (#E0E1DD)
    public static final Color CREMA = new Color(224, 225, 221);  // #E0E1DD (Crema claro para paneles y tarjetas)

    // Definición de la constante privada para la tipografía estándar utilizada en el sistema
    private static final String FUENTE = "Segoe UI";

    // ---------------------------------------------------------------
    // Configuración global de colores base de Nimbus
    // ---------------------------------------------------------------
    /**
     * Configura los valores por defecto del LookAndFeel Nimbus antes de
     * inicializar las ventanas.
     */
    // Método estático para aplicar la paleta al entorno gráfico Nimbus
    public static void instalar() {
        // Asigna el color CREMA a la propiedad de fondo de controles
        UIManager.put("control", CREMA);
        // Asigna el color CREMA a la propiedad de fondos informativos
        UIManager.put("info", CREMA);
        // Asigna el color NEGRO al texto global de los componentes
        UIManager.put("text", NEGRO);
        // Asigna el color ACERO a la base general de Nimbus
        UIManager.put("nimbusBase", ACERO);
        // Asigna el color GRIS a la propiedad BlueGrey de Nimbus
        UIManager.put("nimbusBlueGrey", GRIS);
        // Asigna el color CREMA al fondo claro del tema
        UIManager.put("nimbusLightBackground", CREMA);
        // Asigna el color ACERO al fondo de elementos seleccionados
        UIManager.put("nimbusSelectionBackground", ACERO);
        // Asigna el color CREMA al texto seleccionado
        UIManager.put("nimbusSelectedText", CREMA);
        // Asigna el color ACERO al marco de enfoque visual
        UIManager.put("nimbusFocus", ACERO);
        // Asigna el color GRIS al texto deshabilitado
        UIManager.put("nimbusDisabledText", GRIS);
        // Asigna el color ACERO a los componentes de información
        UIManager.put("nimbusInfoBlue", ACERO);
        // Asigna el color GRIS a los componentes de alerta
        UIManager.put("nimbusAlertYellow", GRIS);
        // Asigna el color ACERO a los elementos de color naranja predeterminados
        UIManager.put("nimbusOrange", ACERO);
        // Asigna el color ACERO a los elementos de color verde predeterminados
        UIManager.put("nimbusGreen", ACERO);
        // Asigna el color NEGRO a las alertas de error
        UIManager.put("nimbusRed", NEGRO);
    }

    // ---------------------------------------------------------------
    // Estilo de componentes individuales
    // ---------------------------------------------------------------
    /**
     * Aplica de manera recursiva el estilo de la paleta a todos los botones,
     * tablas y campos dentro de un contenedor.
     *
     * @param raiz Contenedor principal a recorrer.
     */
    // Método público para aplicar el estilo a una estructura de componentes
    public static void estilizar(Container raiz) {
        // Bucle que recorre cada componente hijo del contenedor especificado
        for (Component c : raiz.getComponents()) {
            // Verifica si el componente pertenece a la librería de selección de fecha (Toedter)
            if (c.getClass().getName().startsWith("com.toedter")) {
                // Salta el componente actual para conservar su comportamiento e interfaz propia
                continue; // Excluye los selectores de fecha externos para conservar su diseño original
            }
            // Comprueba si el componente evaluado es una instancia de JButton
            if (c instanceof JButton) {
                // Aplica el formato de botón llamando al método correspondiente
                boton((JButton) c);
                // Comprueba si el componente es una tabla Swing (JTable)
            } else if (c instanceof JTable) {
                // Aplica el diseño y estilo personalizado a la tabla
                tabla((JTable) c);
                // Comprueba si el componente es un panel desplazable (JScrollPane)
            } else if (c instanceof JScrollPane) {
                // Asigna un borde de línea de color ACERO al panel desplazable
                ((JScrollPane) c).setBorder(BorderFactory.createLineBorder(ACERO));
                // Asigna el color CREMA al fondo del puerto de vista (viewport)
                ((JScrollPane) c).getViewport().setBackground(CREMA);
                // Comprueba si el componente es un campo de texto (JTextField)
            } else if (c instanceof JTextField) {
                // Aplica el formato correspondiente al campo de texto
                campo((JTextField) c);
                // Comprueba si el componente es una lista desplegable (JComboBox)
            } else if (c instanceof javax.swing.JComboBox) {
                // Define la fuente tipográfica predeterminada para el selector desplegable
                c.setFont(new Font(FUENTE, Font.PLAIN, 14));
            }
            // Evalúa si el componente es también un contenedor de otros elementos gráficos
            if (c instanceof Container) {
                // Llama recursivamente a este método para aplicar el estilo a sus elementos internos
                estilizar((Container) c);
            }
        }
    }

    /**
     * Aplica el estilo plano a un botón: azul acero con texto crema (azul noche
     * si es acción principal).
     *
     * @param b Botón a estilizar.
     */
    // Método público estático para formatear componentes de tipo JButton
    public static void boton(JButton b) {
        // Verifica mediante una propiedad personalizada si el botón ya recibió estilo previo
        if (Boolean.TRUE.equals(b.getClientProperty("estilo.listo"))) {
            // Retorna prematuramente para no duplicar listeners ni modificaciones visuales
            return;
        }
        // Registra en las propiedades del componente que el estilo ha sido configurado
        b.putClientProperty("estilo.listo", Boolean.TRUE);

        // Obtiene el texto del botón en mayúsculas (o asigna una cadena vacía si el texto es nulo)
        String t = b.getText() == null ? "" : b.getText().toUpperCase();
        // Determina el color base del botón verificando si el texto incluye palabras clave de acciones primarias
        final Color base = (t.contains("GUARDAR") || t.contains("PAGAR") || t.contains("SIGUIENTE")
                || t.contains("INGRESAR") || t.contains("CONFIRMAR") || t.contains("SELECCIONAR"))
                ? NOCHE : ACERO;
        // Establece el color de resaltado (hover) cambiando la intensidad según el color base asignado
        final Color hover = base.equals(NOCHE) ? NEGRO : NOCHE;

        // Comprueba si la fuente actual difiere de la fuente corporativa definida
        if (!FUENTE.equals(b.getFont().getFamily())) {
            // Asigna la fuente institucional en negrita con un tamaño de 12 puntos
            b.setFont(new Font(FUENTE, Font.BOLD, 12));
        }
        // Desactiva el rellenado de área predeterminado de Swing para usar estilo personalizado
        b.setContentAreaFilled(false);
        // Permite que el color de fondo personalizado sea renderizado
        b.setOpaque(true);
        b.setFocusPainted(false);
        // Establece un borde compuesto: un marco exterior de color NOCHE y un margen interno
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NOCHE),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        // Define una expresión lambda para pintar dinámicamente el botón según sus estados
        final Runnable pintar = () -> {
            // Evalúa si el botón se encuentra en estado deshabilitado
            if (!b.isEnabled()) {
                // Asigna color de fondo GRIS cuando está inactivo
                b.setBackground(GRIS);
                // Asigna color de texto NEGRO cuando está inactivo
                b.setForeground(NEGRO);
            } else {
                // Aplica el color 'hover' si el puntero se posiciona encima o se presiona, o el color 'base' si no
                b.setBackground(b.getModel().isRollover() || b.getModel().isPressed() ? hover : base);
                // Asigna el color de texto CREMA
                b.setForeground(CREMA);
            }
        };
        // Vincula un evento de cambio en el modelo del botón para actualizar su color dinámicamente
        b.getModel().addChangeListener(e -> pintar.run());
        // Ejecuta por primera vez el pintado inicial del botón
        pintar.run();
    }

    /**
     * Configura el aspecto visual de un campo de texto con bordes en azul
     * acero.
     *
     * @param f Campo de texto a estilizar.
     */
    // Método público para aplicar el formato corporativo a componentes JTextField
    public static void campo(JTextField f) {
        // Valida si el campo de texto posee una fuente tipográfica distinta a la oficial
        if (!FUENTE.equals(f.getFont().getFamily())) {
            // Configura la fuente institucional de estilo plano y tamaño de 14 puntos
            f.setFont(new Font(FUENTE, Font.PLAIN, 14));
        }
        // Asigna el color CREMA para el fondo de edición
        f.setBackground(CREMA);
        // Configura el color NEGRO para el texto introducido
        f.setForeground(NEGRO);
        // Asigna un borde compuesto con línea exterior en color ACERO e insets internos de relleno
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACERO),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
    }

    /**
     * Renderizador de celdas para pintar las filas alternando entre crema y
     * gris azulado; la fila seleccionada se muestra en azul acero.
     */
    // Clase privada estática encargada del renderizado personalizado de celdas dentro de un JTable
    private static final class FilasAlternadas extends DefaultTableCellRenderer {

        // Variable lógica para determinar si los valores de la columna son numéricos
        private final boolean numerico;

        // Constructor que recibe un valor booleano indicando el tipo de dato numérico
        FilasAlternadas(boolean numerico) {
            this.numerico = numerico;
        }

        // Sobrescribe el método de renderizado visual de celdas de tabla en Swing
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            // Llama a la implementación base para obtener el componente por defecto
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            // Comprueba si la fila actual está seleccionada por el usuario
            if (seleccionada) {
                // Pinta la celda seleccionada con el color de fondo ACERO
                setBackground(ACERO);
                // Asigna texto en color CREMA para celdas seleccionadas
                setForeground(CREMA);
            } else {
                // Alterna colores de fondo según si la fila es par (CREMA) o impar (GRIS)
                setBackground(fila % 2 == 0 ? CREMA : GRIS);
                // Asigna texto en color NEGRO para celdas normales
                setForeground(NEGRO);
            }
            // Agrega un margen interno a las celdas
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            // Si la columna es de tipo numérico, alinea su contenido visual hacia la derecha
            if (numerico) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            }
            // Devuelve el componente renderizado
            return this;
        }
    }

    /**
     * Configura la tabla con encabezado azul noche, filas alternadas y
     * selección en azul acero.
     *
     * @param t Tabla a estilizar.
     */
    // Método público para dar formato visual completo a una tabla de datos (JTable)
    public static void tabla(JTable t) {
        // Establece el color de fondo predeterminado de la tabla
        t.setBackground(CREMA);
        // Establece el color predeterminado para el texto de la tabla
        t.setForeground(NEGRO);
        // Define el color de las líneas divisorias de la cuadrícula en GRIS
        t.setGridColor(GRIS);
        // Asigna el color de selección de fondo en azul ACERO
        t.setSelectionBackground(ACERO);
        // Asigna el color de selección de texto en CREMA
        t.setSelectionForeground(CREMA);
        // Configura la fuente estándar de la tabla
        t.setFont(new Font(FUENTE, Font.PLAIN, 13));
        // Establece una altura mínima fija para las filas de 26 píxeles
        t.setRowHeight(Math.max(t.getRowHeight(), 26));
        // Hace que la tabla llene todo el alto del contenedor desplazable
        t.setFillsViewportHeight(true);
        // Registra el renderizador dinámico para objetos genéricos
        t.setDefaultRenderer(Object.class, new FilasAlternadas(false));
        // Registra el renderizador dinámico con alineación a la derecha para números
        t.setDefaultRenderer(Number.class, new FilasAlternadas(true));

        // Obtiene el objeto de cabecera superior de la tabla
        JTableHeader h = t.getTableHeader();
        // Verifica que la cabecera exista
        if (h != null) {
            // Crea un renderizador específico para estilizar el encabezado de las columnas
            DefaultTableCellRenderer r = new DefaultTableCellRenderer();
            // Asigna el color de fondo NOCHE a las columnas del encabezado
            r.setBackground(NOCHE);
            // Asigna el color de texto CREMA al encabezado
            r.setForeground(CREMA);
            // Hace opaco el componente del encabezado para visibilidad
            r.setOpaque(true);
            // Establece la fuente del encabezado en negrita
            r.setFont(new Font(FUENTE, Font.BOLD, 13));
            // Aplica bordes laterales e inferiores al encabezado
            r.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, ACERO),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            // Aplica el renderizador personalizado a la cabecera
            h.setDefaultRenderer(r);
            // Reafirma el color de fondo de la cabecera
            h.setBackground(NOCHE);
            // Reafirma el color de texto de la cabecera
            h.setForeground(CREMA);
            // Desactiva el reordenamiento de columnas arrastrando con el ratón
            h.setReorderingAllowed(false);
        }
    }

    // ---------------------------------------------------------------
    // Pantallas de formulario: encabezado superior y tarjeta centrada
    // ---------------------------------------------------------------
    /**
     * Clase interna que representa una página desplazable que se centra
     * automáticamente y muestra barras de desplazamiento únicamente si el
     * contenido no cabe en pantalla.
     */
    // Clase estática interna que implementa Scrollable para el manejo flexible de barras de desplazamiento
    private static final class Pagina extends JPanel implements Scrollable {

        // Constructor de la clase Pagina
        Pagina() {
            // Inicializa la clase superior especificando un esquema de diseño GridBagLayout
            super(new GridBagLayout());
            // Asigna el color de fondo GRIS al panel contenedor de la página
            setBackground(GRIS);
        }

        // Retorna el tamaño preferido para el área visible desplazable
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        // Define el incremento del desplazamiento individual al usar las flechas o la rueda del ratón
        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 16;
        }

        // Define el incremento del desplazamiento al hacer clic en las áreas vacías de la barra
        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return 64;
        }

        // Determina si el ancho del viewport debe ajustarse automáticamente al ancho del contenedor
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport
                    && ((JViewport) getParent()).getWidth() > getPreferredSize().width;
        }

        // Determina si la altura del viewport debe ajustarse automáticamente al alto del contenedor
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport
                    && ((JViewport) getParent()).getHeight() > getPreferredSize().height;
        }
    }

    /**
     * Reorganiza una pantalla de formulario estándar: encabezado superior en
     * azul noche con el título centrado, y el contenido principal estructurado
     * en una tarjeta crema centrada sobre un fondo gris azulado.
     *
     * @param contenido Panel de contenido principal de la ventana
     * (contentPane).
     * @param encabezado Panel que contiene el título.
     * @param cuerpo Panel con los campos del formulario.
     */
    // Método sobrecargado público para configurar pantallas estándar de tres secciones
    public static void pantalla(Container contenido, JPanel encabezado, JPanel cuerpo) {
        // Llama a la versión principal enviando argumentos nulos para las columnas
        pantalla(contenido, encabezado, cuerpo, null, null);
    }

    /**
     * Similar a {@link #pantalla(Container, JPanel, JPanel)}, pero permite
     * organizar los campos superiores en dos columnas independientes (ej.
     * "Información del pasajero" | "Información del vuelo"). Los elementos
     * restantes se ubican debajo ocupando todo el ancho de la tarjeta.
     *
     * @param contenido Panel de contenido principal de la ventana.
     * @param encabezado Panel del título.
     * @param cuerpo Panel de origen con los componentes.
     * @param izquierda Arreglo de componentes para la columna izquierda.
     * @param derecha Arreglo de componentes para la columna derecha.
     */
    // Método principal para construir y organizar formularios avanzados en tarjeta
    public static void pantalla(Container contenido, JPanel encabezado, JPanel cuerpo,
            Component[] izquierda, Component[] derecha) {

        // ---- 1) Medición inicial de componentes sin modificar su estructura ----
        // Inicializa una lista dinámica para contener los componentes hijos de la vista
        List<Component> hijos = new ArrayList<>();
        // Asigna el contenedor de origen asignando 'cuerpo' o en su defecto 'contenido'
        Container origen = cuerpo != null ? cuerpo : contenido;
        // Mide las dimensiones relativas del contenedor de origen
        medir(origen);
        // Recorre todos los componentes presentes en el contenedor
        for (Component c : origen.getComponents()) {
            // Descarta el panel de encabezado para procesarlo por separado
            if (c != encabezado) {
                // Agrega el componente a la lista de elementos hijos a procesar
                hijos.add(c);
            }
        }

        // ---- 2) Extracción del botón "Volver" superior izquierdo para reubicarlo en el encabezado ----
        // Declara la referencia nula inicial para capturar el botón de navegación de retorno
        JButton volver = null;
        // Iteración sobre los componentes identificados en el contenedor
        for (Component c : hijos) {
            // Filtra si el componente es un JButton ubicado cerca de la esquina superior izquierda
            if (c instanceof JButton && c.getX() < 200 && c.getY() < 180
                    && "VOLVER".equalsIgnoreCase(((JButton) c).getText().trim())) {
                // Asigna el botón capturado a la variable
                volver = (JButton) c;
                // Rompe el bucle al encontrar coincidencia
                break;
            }
        }
        // Verifica si se encontró el botón volver
        if (volver != null) {
            // Remueve el botón de la lista general para reposicionarlo en el encabezado
            hijos.remove(volver);
        }

        // Crea la lista para almacenar elementos de la columna izquierda
        List<Component> izq = new ArrayList<>();
        // Crea la lista para almacenar elementos de la columna derecha
        List<Component> der = new ArrayList<>();
        // Copia los componentes restantes
        List<Component> resto = new ArrayList<>(hijos);
        // Valida que existan arreglos definidos para ambas columnas
        if (izquierda != null && derecha != null) {
            // Agrupa los componentes de la lista izquierda
            for (Component c : izquierda) {
                if (resto.remove(c)) {
                    izq.add(c);
                }
            }
            // Agrupa los componentes de la lista derecha
            for (Component c : derecha) {
                if (resto.remove(c)) {
                    der.add(c);
                }
            }
        }

        // Almacena las dimensiones originales para preservar el tamaño de campos y tablas
        Map<Component, Dimension> medidas = new IdentityHashMap<>();
        // Mapea la referencia en memoria del componente con su dimensión capturada
        for (Component c : hijos) {
            medidas.put(c, c.getSize());
        }

        // ---- 3) Construcción de la tarjeta central con diseño de dos columnas o elementos en línea ----
        // Instancia la tarjeta visual central con un esquema de diseño GridBagLayout
        JPanel tarjeta = new JPanel(new GridBagLayout());
        // Establece el color de fondo CREMA
        tarjeta.setBackground(CREMA);
        // Aplica borde compuesto exterior en azul ACERO y padding interno de 24x40
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACERO),
                BorderFactory.createEmptyBorder(24, 40, 24, 40)));

        // Objeto de restricciones para organizar los elementos dentro de la tarjeta
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.anchor = GridBagConstraints.CENTER;

        // Comprueba si alguna de las columnas contiene elementos a estructurar
        if (!izq.isEmpty() || !der.isEmpty()) {
            // Panel intermedio con dos columnas
            JPanel dos = new JPanel(new GridBagLayout());
            dos.setOpaque(false);
            GridBagConstraints d = new GridBagConstraints();
            d.gridy = 0;
            d.anchor = GridBagConstraints.NORTH;
            d.insets = new Insets(0, 28, 0, 28);
            d.gridx = 0;
            // Agrega la columna izquierda formateada
            dos.add(columna(izq, medidas), d);
            d.gridx = 1;
            // Agrega la columna derecha formateada
            dos.add(columna(der, medidas), d);
            // Incorpora el sub-panel de dos columnas dentro de la tarjeta
            tarjeta.add(dos, g);
            g.gridy++;
        }
        // Invoca el método auxiliar para agregar las filas compuestas por el resto de elementos
        agregarFilas(tarjeta, g, resto, medidas);

        // ---- 4) Configuración del encabezado superior ----
        // Reestructura el panel superior integrando el botón 'volver'
        armarEncabezado(encabezado, volver);

        // ---- 5) Integración de la página dentro de un contenedor con scroll ----
        // Instancia la página desplazable
        Pagina pagina = new Pagina();
        GridBagConstraints c0 = new GridBagConstraints();
        c0.insets = new Insets(20, 20, 20, 20);
        // Inserta la tarjeta dentro de la página
        pagina.add(tarjeta, c0);

        // Crea el panel desplazable (JScrollPane) envolviendo la página
        JScrollPane desplazable = new JScrollPane(pagina,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        // Remueve bordes del panel desplegable
        desplazable.setBorder(null);
        // Asigna el color de fondo GRIS al viewport del panel desplegable
        desplazable.getViewport().setBackground(GRIS);
        // Incrementa la velocidad de desplazamiento vertical
        desplazable.getVerticalScrollBar().setUnitIncrement(16);

        // Limpia el panel de cuerpo original si fue proporcionado
        if (cuerpo != null) {
            cuerpo.removeAll();
        }
        // Vacía el panel de contenido principal de la ventana
        contenido.removeAll();
        // Asigna el esquema BorderLayout al contenedor principal
        contenido.setLayout(new BorderLayout());
        // Agrega el encabezado estructurado en la región superior (Norte)
        contenido.add(encabezado, BorderLayout.NORTH);
        // Agrega el panel desplegable central en el área principal (Centro)
        contenido.add(desplazable, BorderLayout.CENTER);

        // Re-estiliza los componentes insertados
        estilizar(contenido);
        // Revalida la jerarquía de diseño
        contenido.revalidate();
        // Redibuja la interfaz gráfica
        contenido.repaint();
    }

    // ---------------------------------------------------------------
    // Pantallas con imagen de fondo (ej. Menú principal, Panel de Administrador)
    // ---------------------------------------------------------------
    /**
     * Convierte un panel de botones (como el menú o el panel de administrador)
     * en una tarjeta crema centrada con etiquetas alineadas y botones
     * uniformes.
     *
     * @param panel Panel contenedor de los botones y etiquetas.
     * @param anchoBoton Ancho fijo para los botones.
     * @param altoBoton Alto fijo para los botones.
     */
    // Método para estructurar paneles tipo menú de opciones centralizadas
    public static void tarjetaMenu(JPanel panel, int anchoBoton, int altoBoton) {
        // Mide las posiciones originales del panel
        medir(panel);
        List<Component> hijos = new ArrayList<>();
        // Recoge los componentes contenidos
        for (Component c : panel.getComponents()) {
            hijos.add(c);
        }
        // Ordena los componentes en filas
        List<List<Component>> filas = filas(hijos);
        int columnas = 1;
        // Determina el número máximo de columnas compuestas por botones
        for (List<Component> f : filas) {
            int b = 0;
            for (Component c : f) {
                if (c instanceof JButton) {
                    b++;
                }
            }
            columnas = Math.max(columnas, b);
        }

        // Remueve el contenido anterior del panel
        panel.removeAll();
        // Asigna el administrador de diseño GridBagLayout
        panel.setLayout(new GridBagLayout());
        panel.setOpaque(true);
        // Aplica el color CREMA como fondo del panel
        panel.setBackground(CREMA);
        // Aplica un borde visible en azul NOCHE de 2px de grosor
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NOCHE, 2),
                BorderFactory.createEmptyBorder(30, 44, 34, 44)));
        panel.setPreferredSize(null);

        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        // Procesa e inserta cada fila de botones o texto
        for (List<Component> fila : filas) {
            // Verifica si la fila tiene botones
            boolean hayBoton = tiene(fila, JButton.class);
            if (!hayBoton) {
                // Procesa filas compuestas únicamente de etiquetas descriptivas
                for (Component c : fila) {
                    if (c instanceof JLabel) {
                        JLabel l = (JLabel) c;
                        l.setHorizontalAlignment(SwingConstants.CENTER);
                        l.setPreferredSize(null);
                        l.setForeground(l.getFont().getSize() >= 20 ? NOCHE : NEGRO);
                    }
                    g.gridx = 0;
                    g.gridwidth = columnas;
                    g.fill = GridBagConstraints.NONE;
                    g.anchor = GridBagConstraints.CENTER;
                    g.insets = new Insets(4, 0, 4, 0);
                    panel.add(c, g);
                    g.gridy++;
                }
            } else {
                // Procesa filas compuestas por botones de comandos
                int col = 0;
                int n = 0;
                for (Component c : fila) {
                    if (c instanceof JButton) {
                        n++;
                    }
                }
                for (Component c : fila) {
                    if (!(c instanceof JButton)) {
                        continue;
                    }
                    // Homogeneiza las dimensiones de los botones
                    c.setPreferredSize(new Dimension(anchoBoton, altoBoton));
                    g.gridx = n == 1 && columnas > 1 ? 0 : col;
                    g.gridwidth = n == 1 && columnas > 1 ? columnas : 1;
                    g.fill = GridBagConstraints.NONE;
                    g.anchor = GridBagConstraints.CENTER;
                    g.insets = new Insets(8, 8, 8, 8);
                    panel.add(c, g);
                    col++;
                }
                g.gridy++;
            }
        }
        // Actualiza dimensiones del panel
        panel.setSize(panel.getPreferredSize());
        // Aplica estilos visuales a los componentes de menú
        estilizar(panel);
        // Revalida el panel estructurado
        panel.revalidate();
    }

    /**
     * Centra un panel dentro de una ventana de diseño libre y lo mantiene
     * centrado al redimensionarla.
     *
     * @param ventana Ventana contenedora.
     * @param panel Panel a centrar.
     * @param anchoInicial Ancho por defecto.
     * @param altoInicial Alto por defecto.
     * @param bajar Desplazamiento vertical adicional.
     */
    // Método utilitario para centrar dinámicamente un panel dentro del área de una ventana
    public static void centrar(Container ventana, Component panel, int anchoInicial, int altoInicial, int bajar) {
        // Expresión lambda para calcular y reposicionar el panel
        final Runnable ubicar = () -> {
            Dimension d = panel.getPreferredSize();
            int ancho = ventana.getWidth() > 0 ? ventana.getWidth() : anchoInicial;
            int alto = ventana.getHeight() > 0 ? ventana.getHeight() : altoInicial;
            panel.setSize(d);
            // Calcula las coordenadas X e Y centradas
            panel.setLocation(Math.max(0, (ancho - d.width) / 2), Math.max(0, (alto - d.height) / 2 + bajar));
        };
        // Posiciona el panel inicialmente
        ubicar.run();
        // Escucha el evento de redimensionamiento de la ventana para recalcular el centro
        ventana.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ubicar.run();
            }
        });
    }

    // ---------------------------------------------------------------
    // Adaptación de pantallas creadas manualmente
    // ---------------------------------------------------------------
    /**
     * Aplica estilo a un encabezado superior existente con el título centrado.
     *
     * @param encabezado Panel de encabezado.
     */
    // Método sobrecargado público para armar encabezados simples
    public static void encabezado(JPanel encabezado) {
        armarEncabezado(encabezado, null);
    }

    /**
     * Crea un contenedor con título azul noche en la parte superior y un
     * componente adicional debajo.
     *
     * @param texto Título principal.
     * @param debajo Componente a mostrar debajo del título.
     * @return JPanel estructurado.
     */
    // Método para estructurar un panel que combina un título con un componente inferior
    public static JPanel conTitulo(String texto, JComponent debajo) {
        JPanel encabezado = new JPanel(new BorderLayout());
        JLabel l = new JLabel(texto);
        encabezado.add(l, BorderLayout.CENTER);
        armarEncabezado(encabezado, null);
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(encabezado, BorderLayout.NORTH);
        arriba.add(debajo, BorderLayout.CENTER);
        return arriba;
    }

    /**
     * Estiliza una barra inferior con una línea divisoria en azul acero en la
     * parte superior.
     *
     * @param barra Panel de barra inferior.
     */
    // Método público para aplicar el formato corporativo a una barra inferior de acciones
    public static void barraInferior(JPanel barra) {
        barra.setBackground(CREMA);
        // Aplica borde superior con una línea fina de color ACERO
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ACERO),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    /**
     * Estiliza una ventana manual que ya ocupa todo el espacio (encabezado
     * arriba, cuerpo en el centro).
     *
     * @param contenido Contenedor principal de la ventana.
     */
    // Método estático para estilizar componentes de ventanas compuestas en BorderLayout
    public static void simple(Container contenido) {
        if (contenido.getLayout() instanceof BorderLayout) {
            Component norte = ((BorderLayout) contenido.getLayout()).getLayoutComponent(contenido, BorderLayout.NORTH);
            if (norte instanceof JPanel) {
                armarEncabezado((JPanel) norte, null);
            }
        }
        estilizar(contenido);
        contenido.revalidate();
    }

    /**
     * Adapta una ventana manual con encabezado (norte), botón de Volver (oeste)
     * y cuerpo central, ubicando el cuerpo dentro de una tarjeta centrada con
     * scroll.
     *
     * @param contenido Contenedor principal de la ventana.
     * @param volver Botón de retorno.
     */
    // Método público para aplicar el marco estándar corporativo con botón de retorno
    public static void marco(Container contenido, JButton volver) {
        BorderLayout bl = (BorderLayout) contenido.getLayout();
        Component norte = bl.getLayoutComponent(contenido, BorderLayout.NORTH);
        Component centro = bl.getLayoutComponent(contenido, BorderLayout.CENTER);
        if (!(norte instanceof JPanel) || centro == null) {
            return;
        }
        JPanel encabezado = (JPanel) norte;
        armarEncabezado(encabezado, volver);

        // Construcción de la tarjeta contenedor centrada
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(CREMA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACERO),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));
        tarjeta.add(centro, BorderLayout.CENTER);

        // Integración de tarjeta dentro de la página con desplazamiento
        Pagina pagina = new Pagina();
        GridBagConstraints c0 = new GridBagConstraints();
        c0.insets = new Insets(14, 14, 14, 14);
        pagina.add(tarjeta, c0);
        JScrollPane desplazable = new JScrollPane(pagina,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        desplazable.setBorder(null);
        desplazable.getViewport().setBackground(GRIS);
        desplazable.getVerticalScrollBar().setUnitIncrement(16);

        contenido.removeAll();
        contenido.setLayout(new BorderLayout());
        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(desplazable, BorderLayout.CENTER);
        estilizar(contenido);
        contenido.revalidate();
        contenido.repaint();
    }

    // ---------------------------------------------------------------
    // Métodos auxiliares internos
    // ---------------------------------------------------------------
    /**
     * Mide y calcula el diseño del contenedor y sus componentes hijos.
     *
     * @param c Contenedor a medir.
     */
    // Método privado auxiliar para forzar el cálculo de tamaños preferidos de componentes
    private static void medir(Container c) {
        c.setSize(c.getPreferredSize());
        c.doLayout();
        for (Component k : c.getComponents()) {
            if (k instanceof Container && !(k instanceof JScrollPane)) {
                ((Container) k).doLayout();
            }
        }
    }

    /**
     * Construye o reestructura el panel de encabezado superior con el título
     * centrado y el botón de retorno ubicado en el extremo izquierdo.
     *
     * @param encabezado Panel de encabezado.
     * @param volver Botón de retorno.
     */
    // Método privado para estructurar visualmente la barra de título superior
    private static void armarEncabezado(JPanel encabezado, JButton volver) {
        JLabel titulo = null;
        // Busca el componente de etiqueta correspondiente al título
        for (Component c : encabezado.getComponents()) {
            if (c instanceof JLabel) {
                titulo = (JLabel) c;
                break;
            }
        }
        // Limpia el contenido anterior del encabezado
        encabezado.removeAll();
        encabezado.setLayout(new BorderLayout());
        // Asigna el color de fondo NOCHE
        encabezado.setBackground(NOCHE);
        encabezado.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        // Define la altura fija del encabezado en 84 píxeles
        encabezado.setPreferredSize(new Dimension(10, 84));
        encabezado.setMinimumSize(new Dimension(10, 84));

        // Paneles laterales transparentes para balancear el título centrado
        JPanel oeste = new JPanel(new GridBagLayout());
        oeste.setOpaque(false);
        JPanel este = new JPanel();
        este.setOpaque(false);
        // Si existe un botón volver, lo ubica a la izquierda (Oeste)
        if (volver != null) {
            volver.setPreferredSize(new Dimension(96, 34));
            oeste.add(volver, new GridBagConstraints());
        }
        Dimension lado = new Dimension(120, 10);
        oeste.setPreferredSize(lado);
        este.setPreferredSize(lado);

        // Estiliza y ubica la etiqueta de título en el área Central
        if (titulo != null) {
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            titulo.setForeground(CREMA);
            titulo.setFont(new Font(FUENTE, Font.BOLD, 24));
            titulo.setPreferredSize(null);
            encabezado.add(titulo, BorderLayout.CENTER);
        }
        encabezado.add(oeste, BorderLayout.WEST);
        encabezado.add(este, BorderLayout.EAST);
    }

    /**
     * Agrupa y ordena los componentes en filas según su posición original (de
     * arriba hacia abajo).
     *
     * @param comps Lista de componentes a ordenar.
     * @return Lista de filas conformadas por listas de componentes.
     */
    // Método privado auxiliar para categorizar componentes según sus coordenadas Y e X
    private static List<List<Component>> filas(List<Component> comps) {
        List<Component> orden = new ArrayList<>(comps);
        // Ordena los componentes por posición vertical (Y) y horizontal (X)
        Collections.sort(orden, (a, b) -> {
            int ca = a.getY() + a.getHeight() / 2;
            int cb = b.getY() + b.getHeight() / 2;
            return ca != cb ? Integer.compare(ca, cb) : Integer.compare(a.getX(), b.getX());
        });
        List<List<Component>> filas = new ArrayList<>();
        List<Component> actual = null;
        double centro = 0;
        // Agrupa componentes que se encuentran alineados horizontalmente en el mismo rango
        for (Component c : orden) {
            double cy = c.getY() + c.getHeight() / 2.0;
            if (actual == null || Math.abs(cy - centro) > 11) {
                actual = new ArrayList<>();
                filas.add(actual);
                actual.add(c);
                centro = cy;
            } else {
                centro = (centro * actual.size() + cy) / (actual.size() + 1);
                actual.add(c);
            }
        }
        // Ordena cada fila individualmente de izquierda a derecha según el eje X
        for (List<Component> f : filas) {
            Collections.sort(f, (a, b) -> Integer.compare(a.getX(), b.getX()));
        }
        return filas;
    }

    /**
     * Verifica si una fila de componentes corresponde a un título principal.
     *
     * @param fila Fila de componentes a evaluar.
     * @return true si es título, false en caso contrario.
     */
    // Evalúa si un componente JLabel único en la fila actúa como un encabezado de sección
    private static boolean esTitulo(List<Component> fila) {
        if (fila.size() != 1 || !(fila.get(0) instanceof JLabel)) {
            return false;
        }
        JLabel l = (JLabel) fila.get(0);
        String t = l.getText() == null ? "" : l.getText().trim();
        return !t.isEmpty() && (l.getFont().isBold() || (t.equals(t.toUpperCase()) && t.matches(".*[A-Z].*")));
    }

    /**
     * Identifica si una etiqueta contiene únicamente guiones o caracteres
     * separadores (ej. "---------").
     *
     * @param fila Fila de componentes a evaluar.
     * @return true si funciona como separador visual, false en caso contrario.
     */
    // Método privado para identificar etiquetas decorativas usadas como separadores
    private static boolean esSeparador(List<Component> fila) {
        if (fila.size() != 1 || !(fila.get(0) instanceof JLabel)) {
            return false;
        }
        String t = ((JLabel) fila.get(0)).getText();
        return t != null && t.trim().length() > 3 && t.trim().matches("[-_=]+");
    }

    /**
     * Comprueba si una fila contiene al menos un componente de un tipo
     * específico.
     *
     * @param fila Fila de componentes.
     * @param tipo Clase del componente a buscar.
     * @return true si lo contiene, false de lo contrario.
     */
    // Busca si existe alguna instancia de la clase requerida en el arreglo
    private static boolean tiene(List<Component> fila, Class<?> tipo) {
        for (Component c : fila) {
            if (tipo.isInstance(c)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Establece las dimensiones preferidas de un componente según su contexto
     * (formulario u otro panel).
     *
     * @param c Componente a modificar.
     * @param medidas Mapa de medidas originales.
     * @param enFormulario Indica si pertenece a la sección de formulario.
     */
    // Aplica las restricciones de ancho y alto estándar a campos y controles
    private static void fijarTamano(Component c, Map<Component, Dimension> medidas, boolean enFormulario) {
        Dimension d = medidas.get(c);
        if (d != null && d.width > 0 && d.height > 0
                && !(c instanceof JLabel) && !(c instanceof AbstractButton)) {
            int ancho = d.width;
            int alto = d.height;
            if (c instanceof JScrollPane) {
                ancho = Math.max(ancho, 680);
                alto = Math.max(alto, 190);
            } else if (enFormulario) {
                ancho = 240;
                alto = 32;
            } else {
                ancho = Math.max(ancho, 200);
                alto = Math.max(alto, 32);
            }
            ((JComponent) c).setPreferredSize(new Dimension(ancho, alto));
        }
    }

    /**
     * Crea un sub-panel para una columna de campos con sus respectivas
     * etiquetas (utilizado en el modo de dos columnas).
     *
     * @param comps Lista de componentes de la columna.
     * @param medidas Mapa de dimensiones originales.
     * @return Panel de columna estructurado.
     */
    // Genera un panel con GridBagLayout para alojar campos verticales
    private static JPanel columna(List<Component> comps, Map<Component, Dimension> medidas) {
        JPanel col = new JPanel(new GridBagLayout());
        col.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.anchor = GridBagConstraints.CENTER;
        agregarFilas(col, g, comps, medidas);
        return col;
    }

    /**
     * Agrega las filas de componentes procesados dentro del contenedor de
     * destino utilizando GridBagConstraints.
     *
     * @param destino Panel de destino.
     * @param g Restricciones de diseño GridBagConstraints.
     * @param comps Lista de componentes a agregar.
     * @param medidas Mapa de dimensiones originales.
     */
    // Procesa las agrupaciones e inserta las filas ordenadas dentro del formulario
    private static void agregarFilas(JPanel destino, GridBagConstraints g, List<Component> comps,
            Map<Component, Dimension> medidas) {

        List<List<Component>> filas = filas(comps);

        // Agrupa automáticamente una etiqueta sola seguida de un campo solo en la misma fila de la cuadrícula
        for (int i = 0; i + 1 < filas.size(); i++) {
            List<Component> a = filas.get(i);
            List<Component> b = filas.get(i + 1);
            if (a.size() == 1 && b.size() == 1 && a.get(0) instanceof JLabel && !esTitulo(a)
                    && !(b.get(0) instanceof JLabel) && !(b.get(0) instanceof JButton)
                    && !(b.get(0) instanceof JScrollPane)) {
                a.add(b.get(0));
                filas.remove(i + 1);
            }
        }

        JPanel formulario = null;
        GridBagConstraints gf = new GridBagConstraints();
        int filaForm = 0;
        boolean primera = true;

        for (List<Component> fila : filas) {
            boolean titulo = esTitulo(fila);
            boolean tabla = tiene(fila, JScrollPane.class);
            boolean acciones = tiene(fila, JButton.class);
            int arriba = primera ? 0 : 12;

            if (!titulo && !tabla && !acciones) {
                // Fila de campos -> genera una cuadrícula alineada
                if (formulario == null) {
                    formulario = new JPanel(new GridBagLayout());
                    formulario.setOpaque(false);
                    filaForm = 0;
                    GridBagConstraints gg = (GridBagConstraints) g.clone();
                    gg.fill = GridBagConstraints.NONE;
                    gg.insets = new Insets(arriba, 0, 0, 0);
                    destino.add(formulario, gg);
                    g.gridy++;
                }
                // Si la etiqueta actúa como línea divisoria, inserta un JSeparator en la interfaz
                if (esSeparador(fila)) {
                    GridBagConstraints gs = new GridBagConstraints();
                    gs.gridx = 0;
                    gs.gridy = filaForm;
                    gs.gridwidth = 2;
                    gs.fill = GridBagConstraints.HORIZONTAL;
                    gs.insets = new Insets(8, 8, 8, 8);
                    javax.swing.JSeparator linea = new javax.swing.JSeparator();
                    linea.setForeground(ACERO);
                    formulario.add(linea, gs);
                    filaForm++;
                    primera = false;
                    continue;
                }
                int col = fila.get(0) instanceof JLabel ? 0 : 1;
                // Inserta los componentes en las celdas correspondientes de la cuadrícula
                for (Component c : fila) {
                    fijarTamano(c, medidas, true);
                    if (c instanceof JLabel) {
                        c.setFont(new Font(FUENTE, Font.PLAIN, 14));
                        c.setForeground(NEGRO);
                        ((JLabel) c).setPreferredSize(null);
                    }
                    gf.gridx = col;
                    gf.gridy = filaForm;
                    gf.insets = new Insets(5, 8, 5, 8);
                    gf.anchor = c instanceof JLabel ? GridBagConstraints.EAST : GridBagConstraints.WEST;
                    formulario.add(c, gf);
                    col++;
                }
                filaForm++;
                primera = false;
                continue;
            }

            formulario = null;
            GridBagConstraints gg = (GridBagConstraints) g.clone();

            // Formatea e inserta filas especiales de títulos de sección
            if (titulo) {
                JLabel l = (JLabel) fila.get(0);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setFont(new Font(FUENTE, Font.BOLD, 15));
                l.setForeground(NOCHE);
                l.setPreferredSize(null);
                gg.insets = new Insets(primera ? 0 : 16, 0, 4, 0);
                destino.add(l, gg);
                // Formatea e inserta filas especiales que contienen tablas de datos
            } else if (tabla) {
                JPanel p = new JPanel(new BorderLayout(10, 0));
                p.setOpaque(false);
                for (Component c : fila) {
                    if (c instanceof JScrollPane) {
                        fijarTamano(c, medidas, false);
                        p.add(c, BorderLayout.CENTER);
                    } else {
                        p.add(c, BorderLayout.EAST);
                    }
                }
                gg.fill = GridBagConstraints.HORIZONTAL;
                gg.weightx = 1;
                gg.insets = new Insets(primera ? 0 : 16, 0, 0, 0);
                destino.add(p, gg);
                // Formatea e inserta filas compuestas por botones de comandos
            } else {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
                p.setOpaque(false);
                for (Component c : fila) {
                    p.add(c);
                }
                gg.insets = new Insets(primera ? 0 : 16, 0, 0, 0);
                destino.add(p, gg);
            }
            g.gridy++;
            primera = false;
        }
    }
}

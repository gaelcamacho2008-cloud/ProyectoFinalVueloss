package vista; // Define el paquete al que pertenece esta clase (capa de vista/interfaz gráfica)

import java.awt.BasicStroke; // Importa clase para definir el grosor, estilo de trazo y esquinas de líneas
import java.awt.BorderLayout; // Importa gestor de diseño BorderLayout para organizar componentes por regiones
import java.awt.Color; // Importa la clase Color para gestionar y asignar colores RGB
import java.awt.Font; // Importa la clase Font para definir tipos, estilos y tamaños de fuentes tipográficas
import java.awt.FontMetrics; // Importa FontMetrics para calcular las dimensiones y ancho de los textos
import java.awt.Graphics2D; // Importa Graphics2D para realizar dibujos avanzados en 2D sobre imágenes
import java.awt.Image; // Importa la clase Image para el manejo de recursos visuales
import java.awt.RenderingHints; // Importa RenderingHints para aplicar suavizado (antialiasing) al renderizar gráficos y textos
import java.awt.geom.RoundRectangle2D; // Importa clase para crear rectángulos con esquinas redondeadas
import java.awt.image.BufferedImage; // Importa BufferedImage para manipular imágenes en memoria RAM
import java.io.File; // Importa la clase File para la gestión de archivos y carpetas del sistema
import java.text.DecimalFormat; // Importa DecimalFormat para dar formato personalizado a números y monedas
import java.text.DecimalFormatSymbols; // Importa símbolos de formato decimal adaptados a configuraciones regionales
import java.text.SimpleDateFormat; // Importa clase para formatear fechas en formato de cadena de texto
import java.util.Locale; // Importa la clase Locale para definir configuraciones regionales (ej. español de Colombia)
import javax.imageio.ImageIO; // Importa ImageIO para leer y escribir archivos de imagen (como PNG)
import javax.swing.ImageIcon; // Importa ImageIcon para encapsular imágenes y mostrarlas en componentes Swing
import javax.swing.JButton; // Importa la clase JButton para botones interactivos
import javax.swing.JFileChooser; // Importa el cuadro de diálogo para seleccionar rutas de archivos al guardar
import javax.swing.JFrame; // Importa JFrame para crear ventanas principales en Swing
import javax.swing.JLabel; // Importa JLabel para mostrar etiquetas de texto o iconos
import javax.swing.JOptionPane; // Importa JOptionPane para mostrar mensajes emergentes de alerta o confirmación
import javax.swing.JPanel; // Importa JPanel para agrupar componentes en la interfaz
import javax.swing.SwingConstants; // Importa constantes de alineación de texto
import modelo.Vuelo; // Importa la clase modelo Vuelo que contiene los datos del vuelo

/**
 * Genera la IMAGEN del tiquete (tarjeta de embarque) despues de pagar, la
 * muestra en pantalla, la guarda como PNG y permite guardarla donde se quiera.
 */
public class TiqueteImagen extends JFrame { // Declara la clase principal que hereda de JFrame

    private static final int W = 900; // Ancho constante de la imagen del tiquete en píxeles
    private static final int H = 380; // Alto constante de la imagen del tiquete en píxeles

    private final BufferedImage imagen; // Objeto de imagen en memoria que almacena el diseño renderizado del tiquete
    private final String numeroTiquete; // Número identificador único del tiquete
    private File archivoAuto; // Referencia al archivo guardado de manera automática en el equipo

    // Constructor de la ventana del TiqueteImagen: recibe todos los datos de la compra, vuelo, precios y reserva
    public TiqueteImagen(CompraTiquete c, Vuelo v, String numeroTiquete, String metodo,
            double precio, double equipaje, double total, int idReserva) {

        this.numeroTiquete = numeroTiquete;
        // Genera y dibuja la imagen completa del tiquete llamando al método estático 'crear'
        this.imagen = crear(c, v, numeroTiquete, metodo, precio, equipaje, total, idReserva);

        setTitle("Tu tiquete - " + numeroTiquete); // Define el título de la ventana con el número de tiquete
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Define que al cerrar la ventana solo se destruye esta instancia
        setLayout(new BorderLayout()); // Establece BorderLayout como diseño principal de la ventana
        getContentPane().setBackground(new Color(224, 225, 221)); // Establece el color de fondo general de la ventana

        // Crea una etiqueta visual que contiene la imagen renderizada del tiquete
        JLabel lblImagen = new JLabel(new ImageIcon(imagen));
        lblImagen.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 5, 15)); // Agrega un margen alrededor de la imagen
        add(lblImagen, BorderLayout.CENTER); // Coloca la imagen centrada en la ventana

        // Bloque para guardar automáticamente una copia del tiquete en formato PNG en una carpeta del usuario
        String info;
        try {
            // Define la ruta en el directorio del usuario (home) dentro de la carpeta "SkyTravel_Tiquetes"
            File carpeta = new File(System.getProperty("user.home"), "SkyTravel_Tiquetes");
            carpeta.mkdirs(); // Crea la carpeta si no existe previamente
            archivoAuto = new File(carpeta, "tiquete_" + numeroTiquete + ".png"); // Define el archivo PNG
            ImageIO.write(imagen, "png", archivoAuto); // Escribe y guarda la imagen en el disco duro
            info = "Imagen guardada en: " + archivoAuto.getAbsolutePath(); // Mensaje de éxito con la ruta absoluta
        } catch (Exception ex) {
            info = "No se pudo guardar automáticamente. Usa GUARDAR IMAGEN."; // Mensaje de respaldo en caso de fallo
        }

        // Panel inferior para organizar el texto informativo y los botones de acción
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.setOpaque(false); // Hace el panel transparente
        JLabel lblInfo = new JLabel(info, SwingConstants.CENTER); // Crea etiqueta centrada con la información de guardado
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 12)); // Configura la fuente del texto informativo
        abajo.add(lblInfo, BorderLayout.NORTH); // Coloca la etiqueta informativa en la parte superior del panel inferior

        JPanel botones = new JPanel(); // Panel secundario para contener los botones
        botones.setOpaque(false);
        JButton btnGuardar = new JButton("GUARDAR IMAGEN COMO..."); // Botón para elegir dónde guardar manualmente
        JButton btnMenu = new JButton("VOLVER AL MENÚ"); // Botón para regresar al menú principal
        botones.add(btnGuardar);
        botones.add(btnMenu);
        abajo.add(botones, BorderLayout.CENTER); // Añade los botones al centro del panel inferior
        add(abajo, BorderLayout.SOUTH); // Añade el panel inferior completo en la región SOUTH de la ventana

        // Configura los eventos (listeners) de los botones
        btnGuardar.addActionListener(e -> guardarComo()); // Llama al selector de archivos al hacer clic en guardar
        btnMenu.addActionListener(e -> dispose()); // Cierra la ventana actual al hacer clic en volver al menú

        // Evento de escucha para cuando se cierra la ventana (ya sea por el botón o la 'X')
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                MenuPrincipal menu = new MenuPrincipal(); // Instancia el menú principal
                menu.setVisible(true); // Muestra el menú principal
                menu.setLocationRelativeTo(null); // Centra el menú en pantalla
            }
        });

        Estilo.estilizar(getContentPane()); // Aplica estilos visuales personalizados mediante clase externa
        pack(); // Ajusta el tamaño de la ventana automáticamente según sus componentes
        setResizable(false); // Impide que el usuario redimensione la ventana
        setLocationRelativeTo(null); // Centra la ventana en la pantalla
    }

    // Método para permitir al usuario guardar la imagen del tiquete en una ruta personalizada mediante JFileChooser
    private void guardarComo() {
        JFileChooser fc = new JFileChooser(); // Instancia el selector de archivos
        fc.setSelectedFile(new File("tiquete_" + numeroTiquete + ".png")); // Sugiere un nombre por defecto para el archivo
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) { // Si el usuario confirma la acción de guardar...
            File f = fc.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith(".png")) {
                f = new File(f.getParentFile(), f.getName() + ".png"); // Asegura que el archivo termine con la extensión .png
            }
            try {
                ImageIO.write(imagen, "png", f); // Escribe la imagen en la ruta seleccionada por el usuario
                JOptionPane.showMessageDialog(this, "Imagen guardada en:\n" + f.getAbsolutePath()); // Mensaje de éxito
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage()); // Mensaje de error si falla
            }
        }
    }

    // ============================ DIBUJO ============================
    // Método auxiliar para dar formato de moneda colombiana a los valores numéricos (ej. 150,000)
    private static String moneda(double v) {
        return new DecimalFormat("#,##0",
                DecimalFormatSymbols.getInstance(new Locale("es", "CO"))).format(v);
    }

    // Método estático encargado de renderizar y dibujar detalladamente la tarjeta de embarque en un objeto BufferedImage
    public static BufferedImage crear(CompraTiquete c, Vuelo v, String numeroTiquete, String metodo,
            double precio, double equipaje, double total, int idReserva) {

        // Crea una imagen en memoria con soporte de transparencia (ARGB) usando las constantes de ancho y alto
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics(); // Obtiene el contexto gráfico 2D para dibujar sobre la imagen
        // Activa el suavizado de líneas y textos para mejorar la calidad visual (antialiasing)
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Definición de la paleta de colores corporativa
        Color morado = new Color(27, 38, 59);
        Color suave = new Color(119, 141, 169);
        Color gris = new Color(27, 38, 59);
        Color oscuro = new Color(13, 27, 42);

        int stubX = 690; // Coordenada X donde comienza la sección derecha (stub o talón) del tiquete

        // Dibuja el fondo general de la tarjeta con esquinas redondeadas
        g.setColor(new Color(224, 225, 221));
        g.fill(new RoundRectangle2D.Float(0, 0, W, H, 30, 30));
        g.setClip(new RoundRectangle2D.Float(0, 0, W, H, 30, 30)); // Limita el área de dibujo al rectángulo redondeado

        // Dibuja la cabecera superior del tiquete
        g.setColor(morado);
        g.fillRect(0, 0, W, 80); // Rectángulo de fondo para la cabecera
        Image logo = RecursosImagen.cargar("Logomarca.jpeg"); // Carga el logotipo de la aerolínea
        if (logo != null) {
            g.drawImage(logo, 15, 10, 60, 60, null); // Dibuja el logo en la cabecera si existe
        }
        g.setColor(new Color(224, 225, 221));
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        g.drawString("SKYTRAVEL", 90, 40); // Nombre de la aerolínea
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.drawString("TARJETA DE EMBARQUE / TIQUETE ELECTRÓNICO", 90, 62); // Subtítulo de la cabecera

        // Dibuja el talón o stub (sección derecha del tiquete de embarque)
        g.setColor(suave);
        g.fillRect(stubX, 80, W - stubX, H - 80);
        g.setColor(morado);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("RESERVA #" + idReserva, stubX + 25, 48); // Muestra el ID de la reserva en el talón superior

        // Extrae los datos de la ruta (origen y destino) del vuelo
        String origen = v != null && v.getOrigenRuta() != null ? v.getOrigenRuta() : "-";
        String destino = v != null && v.getDestinoRuta() != null ? v.getDestinoRuta() : "-";

        // Dibuja la ciudad de origen
        g.setColor(oscuro);
        g.setFont(new Font("SansSerif", Font.BOLD, 34));
        g.drawString(origen, 30, 140);

        // Dibuja una flecha gráfica interactiva que conecta el origen con el destino
        FontMetrics fm = g.getFontMetrics();
        int xFlecha = 30 + fm.stringWidth(origen) + 20;
        g.setColor(morado);
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(xFlecha, 128, xFlecha + 45, 128); // Línea horizontal de la flecha
        g.drawLine(xFlecha + 35, 118, xFlecha + 45, 128); // Punta superior de la flecha
        g.drawLine(xFlecha + 35, 138, xFlecha + 45, 128); // Punta inferior de la flecha

        // Dibuja la ciudad de destino después de la flecha
        g.setColor(oscuro);
        g.drawString(destino, xFlecha + 65, 140);

        // Extrae la fecha, hora y número de vuelo
        String fecha = v != null && v.getFechaSalida() != null
                ? new SimpleDateFormat("dd/MM/yyyy").format(v.getFechaSalida()) : "-";
        String hora = v != null && v.getHoraSalida() != null ? v.getHoraSalida() : "-";
        String numVuelo = v != null ? v.getNumeroVuelo() : "-";

        // Dibuja los diferentes campos informativos utilizando el método auxiliar 'campo'
        campo(g, "PASAJERO", c.nombrePasajero.toUpperCase(), 30, 185, gris, oscuro, 26);
        campo(g, "VUELO", numVuelo, 30, 245, gris, oscuro, 22);
        campo(g, "FECHA", fecha, 190, 245, gris, oscuro, 22);
        campo(g, "HORA", hora, 360, 245, gris, oscuro, 22);
        campo(g, "ASIENTO", c.numeroAsiento, 500, 245, gris, morado, 30);
        campo(g, "CLASE", c.claseAsiento, 30, 315, gris, oscuro, 20);
        campo(g, "TIQUETE Nº", numeroTiquete, 190, 315, gris, oscuro, 20);
        campo(g, "PAGO", metodo, 455, 315, gris, oscuro, 20);

        // Dibuja una línea punteada vertical separadora entre el cuerpo principal del tiquete y el talón (stub)
        g.setColor(new Color(65, 90, 119));
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10,
                new float[]{8, 8}, 0)); // Define un patrón punteado de guiones (8 píxeles de línea, 8 de espacio)
        g.drawLine(stubX, 85, stubX, H - 5);

        // Dibuja la información detallada dentro del talón (stub) derecho
        g.setStroke(new BasicStroke(1));
        campo(g, "VUELO", numVuelo, stubX + 25, 115, gris, oscuro, 18);
        campo(g, "ASIENTO", c.numeroAsiento, stubX + 125, 115, gris, morado, 18);
        campo(g, "TOTAL PAGADO", "$ " + moneda(total), stubX + 25, 160, gris, oscuro, 22);

        // Muestra el desglose de precios (tiquete + equipaje) en el talón
        g.setColor(gris);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString("Tiquete: $ " + moneda(precio), stubX + 25, 208);
        g.drawString("Equipaje: $ " + moneda(equipaje), stubX + 25, 223);

        // Dibuja el código de barras decorativo generado a partir del número de tiquete
        barras(g, numeroTiquete, stubX + 25, 238, W - stubX - 50, 75);
        g.setColor(oscuro);
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.drawString(numeroTiquete, stubX + 40, 335); // Dibuja el texto del número de tiquete debajo del código de barras

        // Dibuja el borde exterior decorativo alrededor de todo el tiquete
        g.setClip(null);
        g.setColor(morado);
        g.setStroke(new BasicStroke(3));
        g.draw(new RoundRectangle2D.Float(1, 1, W - 3, H - 3, 30, 30));

        g.dispose(); // Libera los recursos del contexto gráfico
        return img; // Retorna la imagen completa generada
    }

    // Método auxiliar privado para dibujar etiquetas de campos con título pequeño y valor destacado
    private static void campo(Graphics2D g, String titulo, String valor, int x, int y,
            Color ct, Color cv, int tam) {
        g.setColor(ct); // Color del título de la etiqueta
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString(titulo, x, y); // Dibuja el título superior pequeño
        g.setColor(cv); // Color del valor principal
        g.setFont(new Font("SansSerif", Font.BOLD, tam));
        g.drawString(valor == null ? "-" : valor, x, y + tam + 2); // Dibuja el valor con el tamaño de fuente indicado
    }

    /**
     * Codigo de barras decorativo, siempre igual para el mismo numero de
     * tiquete.
     */
    private static void barras(Graphics2D g, String texto, int x, int y, int ancho, int alto) {
        java.util.Random rnd = new java.util.Random(texto.hashCode()); // Generador de números aleatorios basado en el hash del texto para mantener consistencia
        g.setColor(new Color(13, 27, 42)); // Color oscuro para las barras
        int cx = x;
        while (cx < x + ancho) {
            int grosor = 1 + rnd.nextInt(4); // Define un grosor aleatorio para cada barra vertical
            if (cx + grosor > x + ancho) {
                break;
            }
            g.fillRect(cx, y, grosor, alto); // Dibuja la barra vertical individual
            cx += grosor + 1 + rnd.nextInt(3); // Avanza la coordenada X dejando un espacio aleatorio para la siguiente barra
        }
    }
}

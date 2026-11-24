package vista; // Define el paquete al que pertenece esta clase (capa de vista/utilidades gráficas)

import java.awt.Image; // Importa la clase Image para el manejo de gráficos e imágenes en Java AWT
import java.awt.LayoutManager; // Importa la interfaz LayoutManager para definir la distribución de componentes
import java.io.IOException; // Importa excepción para manejar errores de entrada/salida (IO)
import java.io.InputStream; // Importa InputStream para leer datos de archivos o recursos de forma binaria
import javax.imageio.ImageIO; // Importa ImageIO para leer y decodificar imágenes de diversos formatos
import javax.swing.ImageIcon; // Importa ImageIcon para encapsular imágenes y mostrarlas en componentes Swing
import javax.swing.JFrame; // Importa JFrame para manipular ventanas principales de Swing
import javax.swing.JLabel; // Importa JLabel para mostrar texto e iconos en la interfaz
import javax.swing.SwingConstants; // Importa constantes de alineación y posicionamiento

public class RecursosImagen { // Declara la clase utilitaria encargada de cargar y procesar imágenes y logos

    /**
     * Carga una imagen desde src/main/resources/images (funciona en NetBeans y desde el JAR).
     */
    public static Image cargar(String nombreArchivo) {
        // Intenta obtener el archivo como un recurso interno dentro del classpath (ideal para archivos empaquetados en el JAR)
        InputStream is = RecursosImagen.class.getResourceAsStream("/images/" + nombreArchivo);

        // Si el recurso no se encuentra en el classpath (ej. ejecutando directamente desde el código fuente sin empaquetar)...
        if (is == null) {
            try {
                // Intenta buscar el archivo directamente en la ruta del sistema de archivos local
                is = new java.io.FileInputStream("src/main/resources/images/" + nombreArchivo);
            } catch (java.io.FileNotFoundException e) {
                return null; // Si el archivo tampoco existe de forma local, retorna null
            }
        }

        try {
            // Lee y decodifica el flujo de datos entrante para convertirlo en un objeto Image utilizable
            return ImageIO.read(is);
        } catch (IOException e) {
            return null; // Si ocurre un error de lectura, retorna null
        }
    }

    /**
     * Reemplaza el content pane del frame por un panel con la imagen de fondo.
     */
    public static FondoPanel ponerFondo(JFrame frame, String nombreArchivo, LayoutManager layout) {
        Image imagen = cargar(nombreArchivo); // Carga la imagen utilizando el método anterior
        FondoPanel fondo = new FondoPanel(imagen); // Crea un panel personalizado de tipo FondoPanel pasándole la imagen
        fondo.setLayout(layout); // Asigna el administrador de diseño (layout) recibido por parámetro
        frame.setContentPane(fondo); // Reemplaza el panel principal de la ventana (ContentPane) por el panel de fondo
        return fondo; // Retorna la instancia del panel de fondo creado
    }

    /**
     * Pone la imagen al lado (izquierda) del texto de un JLabel título.
     */
    public static ImageIcon logoEnTitulo(JLabel titulo, String nombreArchivo, int ancho, int alto) {
        // Carga la imagen, la recorta en formato circular y le aplica las dimensiones deseadas
        ImageIcon icono = circular(cargar(nombreArchivo), ancho, alto);
        titulo.setIcon(icono); // Establece el icono circular en la etiqueta de título
        titulo.setHorizontalTextPosition(SwingConstants.RIGHT); // Coloca el texto de la etiqueta a la derecha de la imagen
        titulo.setVerticalTextPosition(SwingConstants.CENTER); // Centra verticalmente el texto respecto a la imagen
        return icono; // Retorna el icono generado
    }

    /**
     * Reserva el mismo espacio que ocuparía el logo (sin mostrarlo), para que
     * el título y los demás componentes no se muevan al quitar la imagen.
     */
    public static void reservarEspacioTitulo(JLabel titulo, int ancho, int alto) {
        // Crea una imagen transparente (BufferedImage con canal alfa ARGB) con las dimensiones especificadas
        java.awt.image.BufferedImage vacia = new java.awt.image.BufferedImage(
                ancho, alto, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        titulo.setIcon(new ImageIcon(vacia)); // Asigna la imagen transparente como icono para reservar el espacio visual
        titulo.setHorizontalTextPosition(SwingConstants.RIGHT); // Posiciona el texto a la derecha del espacio reservado
        titulo.setVerticalTextPosition(SwingConstants.CENTER); // Centra verticalmente el texto
    }

    /**
     * Devuelve el logo correspondiente a una aerolínea según su nombre.
     */
    public static ImageIcon imagenAerolinea(String nombreAerolinea, int ancho, int alto) {
        String archivo = "Logomarca.jpeg"; // Establece por defecto la marca general de la aerolínea

        if (nombreAerolinea != null) {
            String n = nombreAerolinea.toLowerCase(); // Convierte el nombre de la aerolínea a minúsculas para facilitar la comparación

            // Verifica si el texto contiene nombres específicos para retornar su logotipo correspondiente
            if (n.contains("avianca")) {
                archivo = "Logoavianca.jpeg";
            } else if (n.contains("latam")) {
                archivo = "Logolatam.jpeg";
            } else if (n.contains("satena")) {
                archivo = "LogoSatena.jpeg";
            }
        }

        return redimensionar(cargar(archivo), ancho, alto); // Carga y redimensiona el logo seleccionado antes de retornarlo
    }

    /**
     * Recorta la imagen en un circulo (bordes suaves) del tamaño pedido.
     */
    private static ImageIcon circular(Image imagen, int ancho, int alto) {
        if (imagen == null) {
            return null; // Si la imagen es nula, no realiza ninguna acción y retorna null
        }

        int d = Math.min(ancho, alto); // Toma la menor dimensión para asegurar que el recorte sea un cuadrado perfecto

        // Crea una imagen en memoria con soporte de transparencia (ARGB)
        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(
                d, d, java.awt.image.BufferedImage.TYPE_INT_ARGB);

        java.awt.Graphics2D g = out.createGraphics(); // Obtiene el contexto gráfico 2D para dibujar sobre la imagen

        // Configura propiedades gráficas para suavizar bordes (antialiasing) y mejorar la interpolación al escalar
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        g.fill(new java.awt.geom.Ellipse2D.Float(0, 0, d, d)); // Dibuja una elipse (círculo) llena que servirá como máscara de recorte
        g.setComposite(java.awt.AlphaComposite.SrcIn); // Aplica una regla de composición para que solo se dibuje la imagen dentro del círculo

        int zoom = Math.round(d * 1.08f);   // Aplica un ligero zoom (108%) para recortar posibles bordes blancos del archivo original
        int off = (d - zoom) / 2; // Calcula el desplazamiento (offset) para centrar la imagen ampliada
        g.drawImage(imagen, off, off, zoom, zoom, null); // Dibuja la imagen escalada y centrada dentro de la máscara circular

        g.dispose(); // Libera los recursos del contexto gráfico

        return new ImageIcon(out); // Retorna la imagen resultante convertida en ImageIcon
    }

    /**
     * Redimensiona una imagen a un ancho y alto específicos utilizando un
     * algoritmo suave.
     */
    private static ImageIcon redimensionar(Image imagen, int ancho, int alto) {
        if (imagen == null) {
            return null; // Si la imagen es nula, retorna null
        }

        // Escala la imagen a las dimensiones solicitadas priorizando la calidad visual (Image.SCALE_SMOOTH)
        Image escalada = imagen.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(escalada); // Retorna la imagen redimensionada encapsulada en un ImageIcon
    }
}

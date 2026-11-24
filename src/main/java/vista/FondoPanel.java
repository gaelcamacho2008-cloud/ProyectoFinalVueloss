// Declaración del paquete al que pertenece esta clase dentro de la arquitectura del proyecto
package vista;

// Importación de la clase Graphics para realizar operaciones de dibujo y renderizado gráfico en AWT/Swing
import java.awt.Graphics;
// Importación de la clase Image para el manejo y representación de recursos gráficos (imágenes)
import java.awt.Image;
// Importación del contenedor JPanel para la creación de paneles personalizados
import javax.swing.JPanel;

/**
 * Panel que dibuja una imagen como fondo, escalándola al tamaño del panel.
 *
 * @author Mrneg
 */
// Declaración de la clase pública FondoPanel que extiende de JPanel
public class FondoPanel extends JPanel {

    // Variable final para almacenar la referencia de la imagen que servirá como fondo del panel
    private final Image imagen;

    /**
     * Constructor de la clase {@code FondoPanel}. Recibe la imagen a renderizar
     * y asegura que el panel sea opaco.
     *
     * @param imagen Objeto Image que se dibujará como fondo.
     */
    public FondoPanel(Image imagen) {
        // Asigna la imagen recibida por parámetro al atributo de la clase
        this.imagen = imagen;
        // Establece el panel como opaco para asegurar que pinte correctamente su contenido
        setOpaque(true);
    }

    /**
     * Método sobrescrito para controlar el pintado de los componentes gráficos
     * del panel. Dibuja y escala la imagen de fondo cubriendo exactamente las
     * dimensiones actuales del panel.
     *
     * @param g Objeto Graphics utilizado para dibujar las figuras e imágenes en
     * pantalla.
     */
    @Override
    protected void paintComponent(Graphics g) {
        // Llama al método de la superclase para mantener el comportamiento estándar de renderizado del panel
        super.paintComponent(g);
        // Verifica que la referencia de la imagen no sea nula antes de intentar dibujarla
        if (imagen != null) {
            // Dibuja la imagen escalándola desde las coordenadas (0,0) hasta el ancho (getWidth()) y alto (getHeight()) actuales del panel
            g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
        }
    }
}

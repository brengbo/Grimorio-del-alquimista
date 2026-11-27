package juego.interfaz;

import contratos.Dibujable;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import ui.Texto;

/**
 * Registro de mensajes que se muestra desde el final hacia arriba, con renglones ajustados
 * al ancho y desplazamiento. Guarda como máximo MAXIMO_MENSAJES mensajes.
 */
public class PanelTexto implements Dibujable {

    // Constantes
    private static final int MAXIMO_MENSAJES = 120;

    // Atributos
    private final Rectangle area;
    private final int tamanio;
    private final int interlineado;
    private final Color color;
    private final Lista<String> mensajes = new ListaEnlazada<>();
    private final Lista<String> renglones = new ListaEnlazada<>();
    private boolean sucio = true;
    private int desplazamiento;

    // Constructor
    public PanelTexto(Rectangle area, int tamanio, int interlineado, Color color) {
        if (area == null || color == null) {
            throw new IllegalArgumentException("el área y el color son obligatorios");
        }
        if (tamanio <= 0 || interlineado <= 0) {
            throw new IllegalArgumentException("tamaño o interlineado inválido");
        }
        this.area = new Rectangle(area);
        this.tamanio = tamanio;
        this.interlineado = interlineado;
        this.color = color;
    }

    // Altas: un mensaje puede traer varios renglones separados por salto de línea
    public void agregar(String texto) {
        int posicion = 0;
        while (posicion <= texto.length()) {
            int corte = texto.indexOf('\n', posicion);
            String parte = corte < 0 ? texto.substring(posicion) : texto.substring(posicion, corte);
            mensajes.agregar(parte);
            if (corte < 0) {
                break;
            }
            posicion = corte + 1;
        }
        while (mensajes.tamanio() > MAXIMO_MENSAJES) {
            mensajes.eliminar(0);
        }
        sucio = true;
        desplazamiento = 0;
    }

    public void vaciar() {
        mensajes.vaciar();
        renglones.vaciar();
        sucio = true;
        desplazamiento = 0;
    }

    // Desplazamiento: positivo sube hacia mensajes anteriores
    public void desplazar(int cantidad) {
        desplazamiento = Math.max(0, desplazamiento + cantidad);
    }

    // Dibujo
    @Override
    public void dibujar(Graphics2D g) {
        if (sucio) {
            FontMetrics medidas = TextoAjustado.medidas(g, tamanio);
            renglones.vaciar();
            for (String mensaje : mensajes) {
                TextoAjustado.ajustar(medidas, mensaje, area.width - 20, renglones);
            }
            sucio = false;
        }
        int visibles = Math.max(1, (area.height - 8) / interlineado);
        int total = renglones.tamanio();
        desplazamiento = Math.min(desplazamiento, Math.max(0, total - visibles));
        int inicio = Math.max(0, total - visibles - desplazamiento);
        for (int i = 0; i < visibles && inicio + i < total; i++) {
            Texto.izquierda(g, renglones.obtener(inicio + i), area.x + 10,
                    area.y + 4 + (i + 1) * interlineado - 4, tamanio, color);
        }
    }
}

package juego.interfaz;

import contratos.Dibujable;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import motor.Entrada;
import ui.Texto;

/**
 * Lista vertical de opciones de texto con una fila seleccionada (click o flechas).
 */
public class ListaOpciones implements Dibujable {

    // Atributos
    private final Rectangle area;
    private final int altoFila;
    private final Lista<String> opciones = new ListaEnlazada<>();
    private int seleccionada = -1;
    private int primera;

    // Constructor
    public ListaOpciones(int x, int y, int ancho, int alto, int altoFila) {
        if (ancho <= 0 || alto <= 0 || altoFila <= 0) {
            throw new IllegalArgumentException("dimensiones inválidas");
        }
        this.area = new Rectangle(x, y, ancho, alto);
        this.altoFila = altoFila;
    }

    // Contenido
    public void setOpciones(Lista<String> nuevas) {
        opciones.vaciar();
        for (String opcion : nuevas) {
            opciones.agregar(opcion);
        }
        seleccionada = opciones.estaVacia() ? -1 : 0;
        primera = 0;
    }

    public int getSeleccionada() {
        return seleccionada;
    }

    // Selección con el mouse
    public void procesar(Entrada entrada) {
        if (entrada.huboClick() && area.contains(entrada.getMouseX(), entrada.getMouseY())) {
            int fila = primera + (entrada.getMouseY() - area.y) / altoFila;
            if (fila >= 0 && fila < opciones.tamanio()) {
                seleccionada = fila;
            }
        }
    }

    // Selección con el teclado
    public void mover(int delta) {
        if (opciones.estaVacia()) {
            return;
        }
        seleccionada = Math.max(0, Math.min(opciones.tamanio() - 1, seleccionada + delta));
        int visibles = Math.max(1, area.height / altoFila);
        if (seleccionada < primera) {
            primera = seleccionada;
        } else if (seleccionada >= primera + visibles) {
            primera = seleccionada - visibles + 1;
        }
    }

    // Dibujo: lista hundida; la fila elegida lleva un cursor y fondo dorado
    @Override
    public void dibujar(Graphics2D g) {
        Estilo.bisel(g, area.x, area.y, area.width, area.height, Estilo.CAMPO, true);

        if (opciones.estaVacia()) {
            Texto.izquierda(g, "(sin destinos salientes)", area.x + 14, area.y + altoFila / 2.0 + 5, 14,
                    Estilo.TEXTO_SUAVE);
            return;
        }
        int visibles = Math.max(1, area.height / altoFila);
        for (int i = 0; i < visibles && primera + i < opciones.tamanio(); i++) {
            int indice = primera + i;
            int y = area.y + i * altoFila;
            boolean elegida = indice == seleccionada;
            if (elegida) {
                g.setColor(new Color(248, 200, 72, 60));
                g.fillRect(area.x + 3, y + 3, area.width - 6, altoFila - 4);
                Estilo.cursor(g, area.x + 8, y + altoFila / 2 - 6, Estilo.DORADO);
            }
            Texto.izquierda(g, opciones.obtener(indice), area.x + 26, y + altoFila / 2.0 + 5, 14,
                    elegida ? Estilo.DORADO : Estilo.TEXTO);
        }
    }
}

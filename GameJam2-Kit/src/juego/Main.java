package juego;

import juego.pantallas.EscenaMenu;
import juego.reglas.Sesion;
import motor.Ventana;

public class Main {

    // Constantes
    public static final int ANCHO = 1120;
    public static final int ALTO = 740;
    public static final String CARPETA_DATOS = "datos";

    // Punto de entrada
    public static void main(String[] args) {
        Sesion sesion = new Sesion(CARPETA_DATOS);
        Ventana.abrir("Grimorio del Alquimista - Game Jam Java", ANCHO, ALTO, new EscenaMenu(sesion));
    }
}

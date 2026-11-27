# Kit de la Game Jam Java

Kit base para la competencia de videojuegos. Requiere un JDK 11 o superior.

El kit resuelve solo lo que no es materia del curso: la ventana, el bucle de juego, el teclado, el mouse, el reloj y el dibujo de texto.
**Todo lo demás lo programan ustedes:** entidades, mundo, colisiones, física, reglas, pantallas y las tres estructuras de datos.

## Compilar y ejecutar

| Sistema | Compilar | Ejecutar la demo | Ejecutar otra clase |
| --- | --- | --- | --- |
| Linux / macOS | `./compilar.sh` | `./ejecutar.sh` | `./ejecutar.sh paquete.Clase` |
| Windows | `compilar.bat` | `ejecutar.bat` | `ejecutar.bat paquete.Clase` |

En un IDE (IntelliJ, Eclipse, NetBeans): abran la carpeta `src` como carpeta de fuentes y configuren la codificación en **UTF-8**.
Si ven caracteres raros en pantalla o en la consola, es la codificación.

## Primeros 10 minutos

1. Compilen y ejecuten la demo: `demo.Main`. Flechas mueven el cuadrado, click cambia el color, ENTER cambia de escena.
2. Lean `demo/EscenaDemo.java` y `demo/EscenaDemoDos.java`: muestran cómo se usan escenas, teclado, mouse, reloj y texto.
3. Ejecuten `verificador.PruebaMisEstructuras`. Todavía no verifica nada: la completa el equipo de Estructuras con sus clases.

## Paquetes

| Paquete | Contenido | ¿Se modifica? |
| --- | --- | --- |
| `motor` | Ventana, bucle de juego, escenas, entrada y temporizador | No |
| `contratos` | Interfaces `Actualizable` y `Dibujable` | No |
| `estructuras` | Interfaces `Lista<T>`, `Pila<T>` y `Cola<T>` | Las interfaces no. Aquí van sus implementaciones |
| `ui` | `Texto`: dibuja texto alineado | Se puede extender con clases propias |
| `verificador` | Pruebas automáticas de sus estructuras | Solo `PruebaMisEstructuras` |
| `demo` | Ejemplo del motor, sin lógica de juego | Referencia |

Sus clases van en paquetes propios dentro de `src`, por ejemplo `juego.entidades`, `juego.reglas` y `juego.pantallas`.

---

# Grimorio del Alquimista (GameJam2 adaptado al kit)

El juego de `GameJam2` (laberinto alquímico por turnos) corre ahora sobre el motor de este kit.

## Ejecutar

| Sistema | Compilar | Jugar | Pruebas |
| --- | --- | --- | --- |
| Linux / macOS | `./compilar.sh` | `./ejecutar.sh juego.Main` | `./ejecutar.sh verificador.PruebaMisEstructuras` y `./ejecutar.sh pruebas.PruebaEstructuras` |
| Windows | `compilar.bat` | `ejecutar.bat juego.Main` | `ejecutar.bat verificador.PruebaMisEstructuras` y `ejecutar.bat pruebas.PruebaEstructuras` |

Ejecutar siempre desde la carpeta raíz: el juego lee `datos/` (mapa, árbol del altar, corpus de Markov y ranking inicial).

## Controles

- **Menú:** escribir el nombre, `←/→` o click para elegir k de Markov, `ENTER` inicia, `ESC` sale.
- **Partida:** click en los botones; `↑/↓` elige destino; `ENTER` lanza el conjuro escrito (runas); `RePág/AvPág` desplaza la bitácora; `F5` guarda árbol y mapa.
- **Fin:** `ENTER` juega de nuevo, `ESC` vuelve al menú.

## Paquetes propios

| Paquete | Contenido |
| --- | --- |
| `estructuras` | `ListaEnlazada`, `PilaEnlazada` y `ColaEnlazada`, que implementan las interfaces del kit |
| `arboles`, `grafos`, `tokens`, `markov` | Árbol binario y ABB, grafo dirigido (BFS, DFS, Dijkstra, ciclos), Trie y modelo de Markov |
| `persistencia` | Lectura de `datos/` en UTF-8 y guardado de árbol y mapa con copia `.bak` |
| `juego.reglas` | `Entidad` (abstracta) con `Jugador` y `Criatura`, `EfectoSala` con trampa y curación, `EstadoPartida`, `Sesion` |
| `juego.interfaz` | Botón, campo de texto, lista de opciones y panel de texto dibujados con `ui.Texto` |
| `juego.pantallas` | `EscenaMenu`, `EscenaPartida` y `EscenaFin` (extienden `motor.Escena`) |
| `pruebas` | Pruebas propias de árboles, grafos, Markov, Trie y persistencia |

## Qué cambió respecto de GameJam2

- Las pantallas Swing (`JPanel`, `CardLayout`, `JButton`...) pasaron a escenas del motor: navegan con `Contexto.irA`, leen `Entrada` y dibujan con `Graphics2D` y `Texto`. El HUD superior usa `HudBasico` a través de `EstadisticasPartida`.
- `Lista`, `Pila` y `Cola` dejaron de ser clases: son implementaciones de las interfaces del kit. Renombres de métodos: `eliminar(T)` a `quitar(T)`, `limpiar()` a `vaciar()`, `agregarAlInicio(x)` a `insertar(0, x)`, `verTope()` a `tope()`, `verFrente()` a `frente()`.
- Se eliminó `split` (devuelve un arreglo) de la lectura de archivos: ahora se parsea con `indexOf`/`substring`.
- El puntaje no se escribe en ningún archivo, como pide el enunciado: `datos/ranking.txt` es solo la semilla y las partidas nuevas se suman al ranking en memoria durante la sesión.

## Cambio mínimo en el kit

`estructuras/Lista.java` ahora extiende `Iterable<T>` y declara `contiene` y `quitar`. Sin eso el kit no compilaba: `ListaBase` ya anotaba esos métodos con `@Override` y `Mundo` recorría la lista con `for-each`. Conviene avisarle al docente.


## Corrección del texto de Markov

- `ModeloMarkov` ahora trabaja por **palabras** (el estado son las k palabras anteriores), no por letras: el lore usa solo palabras reales del corpus y termina en una oración completa.
- Los nombres de criaturas salen de una tabla de letras aparte (orden 2), así suenan a nombre fantástico pronunciable.
- `datos/corpus_lore.txt` se amplió a 23 frases en español con tildes (UTF-8). Con k=3 (valor por defecto) el texto es el más coherente; k=1 es el más caótico.

## Estilo gráfico: fantasía medieval en pixel art de 8 bits

- **Sin suavizado:** cada escena llama a `Estilo.modoPixel(g)` al dibujar, así todo se ve en píxeles nítidos (el motor no se modificó).
- **`juego.interfaz.Estilo`:** paleta de mazmorra nocturna, marcos de piedra con remaches, botones con bisel, barras de HP y mana por segmentos, fondo de cielo con estrellas, luna y castillo, muro de ladrillos, antorchas animadas y líneas de barrido suaves.
- **`juego.interfaz.Sprites`:** sprites de 16x16 definidos como texto y reflejados (mago, slime, calavera, murciélago, fantasma, lugares del mapa, trofeo, corazón, cristal y estrella). Cada criatura usa un sprite según su nombre.
- **`juego.interfaz.FuentePixel`:** fuente de 5x7 píxeles para los títulos. El resto del texto usa `ui.Texto` (monoespaciada, con sombra de un píxel).
- **Mapa:** tablero con pasto, pinos y piedras; cada sala tiene su icono, los caminos son puntos con flecha y el camino de Dijkstra se anima en dorado. El mago marca la sala actual y la criatura aparece a su lado.
- **Efectos:** destello rojo al perder vida y verde al recuperarla, confeti en la victoria.

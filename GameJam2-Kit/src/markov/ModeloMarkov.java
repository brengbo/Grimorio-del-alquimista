package markov;

import arboles.ABB;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.util.Random;

/**
 * Modelo de Markov a nivel de PALABRAS.
 *
 * El estado son las k palabras anteriores y el sucesor es la palabra siguiente.
 * Así el texto generado siempre usa palabras reales del corpus (antes se trabajaba
 * letra por letra y salían sílabas mezcladas sin sentido).
 *
 * Los nombres de criaturas usan una tabla aparte, de letras (orden 2), para que
 * suenen a nombre inventado pero pronunciable.
 */
public class ModeloMarkov {
    private static final char INICIO_NOMBRE = '^';
    private static final char FIN_NOMBRE = '$';
    private static final int ORDEN_NOMBRES = 2;
    private static final int LARGO_MIN_NOMBRE = 5;
    private static final int LARGO_MAX_NOMBRE = 9;

    private int ordenK;
    private ABB<EntradaMarkov> tabla;
    private ABB<EntradaMarkov> tablaNombres;
    private Lista<String> inicios; // estados que comienzan una oración
    private final Random random;
    private int contadorRespaldos;
    private String ultimoEventoCalidad;

    public ModeloMarkov(int ordenK) {
        if (ordenK < 1) {
            throw new IllegalArgumentException("El orden k debe ser al menos 1.");
        }
        this.ordenK = ordenK;
        this.tabla = new ABB<>();
        this.tablaNombres = new ABB<>();
        this.inicios = new ListaEnlazada<>();
        this.random = new Random();
        this.contadorRespaldos = 0;
        this.ultimoEventoCalidad = "Sin incidencias.";
    }

    public int getOrdenK() {
        return ordenK;
    }

    public void setOrdenK(int nuevoK) {
        if (nuevoK < 1) {
            throw new IllegalArgumentException("El orden k debe ser al menos 1.");
        }
        this.ordenK = nuevoK;
    }

    public int getCantidadEstados() {
        return tabla.cantidadNodos();
    }

    public int getContadorRespaldos() {
        return contadorRespaldos;
    }

    public String getUltimoEventoCalidad() {
        return ultimoEventoCalidad;
    }

    public void entrenar(String corpus) {
        if (corpus == null || corpus.trim().isEmpty()) {
            throw new IllegalArgumentException("El corpus de entrenamiento no puede estar vacio.");
        }
        this.tabla = new ABB<>();
        this.tablaNombres = new ABB<>();
        this.inicios = new ListaEnlazada<>();
        this.contadorRespaldos = 0;
        this.ultimoEventoCalidad = "Modelo entrenado con orden k=" + ordenK + ".";

        Lista<String> palabras = tokenizar(corpus);
        entrenarNombres(palabras);

        if (palabras.tamanio() <= ordenK) {
            this.ultimoEventoCalidad = "Corpus demasiado corto para k=" + ordenK + ".";
            return;
        }

        for (int i = 0; i + ordenK < palabras.tamanio(); i++) {
            String estado = unir(palabras, i, ordenK);
            String siguiente = palabras.obtener(i + ordenK);

            EntradaMarkov clave = new EntradaMarkov(estado);
            EntradaMarkov existente = tabla.buscarElemento(clave);
            if (existente == null) {
                clave.agregarSucesor(siguiente);
                tabla.insertar(clave);
            } else {
                existente.agregarSucesor(siguiente);
            }

            boolean comienzaOracion = (i == 0) || terminaOracion(palabras.obtener(i - 1));
            if (comienzaOracion && !inicios.contiene(estado)) {
                inicios.agregar(estado);
            }
        }
    }

    public String generar(int longitud) {
        return generarDesde(null, longitud);
    }

    /**
     * Genera texto de aproximadamente "longitud" caracteres. Termina siempre en una
     * palabra completa y, si se puede, al final de una oración.
     * Si el contexto no tiene sucesores, retrocede o reinicia (control de calidad).
     */
    public String generarDesde(String semillaInicial, int longitud) {
        if (longitud < 1) {
            throw new IllegalArgumentException("La longitud debe ser mayor a 0.");
        }

        Lista<EntradaMarkov> todas = tabla.inOrdenIterativo();
        if (todas.estaVacia()) {
            contadorRespaldos++;
            ultimoEventoCalidad = "Tabla vacia: se devolvio texto de respaldo.";
            return "Ecos del Grimorio";
        }

        Lista<String> palabrasSemilla = semillaInicial == null ? new ListaEnlazada<>() : tokenizar(semillaInicial);
        StringBuilder salida = new StringBuilder();
        Lista<String> contexto = new ListaEnlazada<>();

        if (palabrasSemilla.tamanio() >= ordenK) {
            salida.append(semillaInicial.trim());
            for (int i = palabrasSemilla.tamanio() - ordenK; i < palabrasSemilla.tamanio(); i++) {
                contexto.agregar(palabrasSemilla.obtener(i));
            }
        } else {
            agregarEstado(elegirInicio(todas), salida, contexto);
        }

        int minimo = Math.min(45, longitud / 2);
        int tope = longitud + 70; // se prefiere terminar la oración antes que cortarla
        String ultima = contexto.obtener(contexto.tamanio() - 1);

        while (true) {
            if (terminaOracion(ultima) && salida.length() >= minimo) {
                break;
            }
            if (salida.length() >= tope && !terminaOracion(ultima)) {
                // Se pasó demasiado del largo pedido: se cierra en la última palabra completa
                cerrarOracion(salida);
                break;
            }

            EntradaMarkov entrada = tabla.buscarElemento(new EntradaMarkov(unir(contexto, 0, contexto.tamanio())));
            String elegido;
            if (entrada != null && !entrada.getSucesores().estaVacia()) {
                Lista<String> sucesores = entrada.getSucesores();
                elegido = sucesores.obtener(random.nextInt(sucesores.tamanio()));
            } else if (terminaOracion(ultima)) {
                // Fin natural del corpus: se abre otra oración
                Lista<String> nuevo = new ListaEnlazada<>();
                String inicio = elegirInicio(todas);
                salida.append(' ');
                agregarEstado(inicio, salida, nuevo);
                contexto = nuevo;
                ultima = contexto.obtener(contexto.tamanio() - 1);
                continue;
            } else {
                // Control de calidad: retroceso de contexto o reinicio
                contadorRespaldos++;
                String clave = unir(contexto, 0, contexto.tamanio());
                EntradaMarkov respaldo = buscarPorRetroceso(contexto, todas);
                if (respaldo != null) {
                    ultimoEventoCalidad = "Sin sucesores para '" + clave + "': retroceso de contexto a '" + respaldo.getEstado() + "'.";
                } else {
                    respaldo = todas.obtener(random.nextInt(todas.tamanio()));
                    ultimoEventoCalidad = "Sin sucesores para '" + clave + "': reinicio en '" + respaldo.getEstado() + "'.";
                }
                Lista<String> suc = respaldo.getSucesores();
                elegido = suc.obtener(random.nextInt(suc.tamanio()));
            }

            if (salida.length() > 0) {
                salida.append(' ');
            }
            salida.append(elegido);
            contexto.quitar(contexto.obtener(0));
            contexto.agregar(elegido);
            ultima = elegido;
        }

        String resultado = salida.toString().trim();
        return resultado.isEmpty() ? "Sombra Arcana" : resultado;
    }

    /** Nombre de criatura pronunciable, generado letra por letra a partir de las palabras del corpus. */
    public String generarNombreCriatura() {
        if (!tablaNombres.estaVacio()) {
            for (int intento = 0; intento < 25; intento++) {
                String nombre = armarNombre();
                if (nombre.length() >= LARGO_MIN_NOMBRE) {
                    return Character.toUpperCase(nombre.charAt(0)) + nombre.substring(1);
                }
            }
        }
        return "Umbrax";
    }

    private String armarNombre() {
        StringBuilder nombre = new StringBuilder();
        String contexto = "" + INICIO_NOMBRE + INICIO_NOMBRE;
        while (nombre.length() < LARGO_MAX_NOMBRE) {
            EntradaMarkov entrada = tablaNombres.buscarElemento(new EntradaMarkov(contexto));
            if (entrada == null || entrada.getSucesores().estaVacia()) {
                break;
            }
            Lista<String> suc = entrada.getSucesores();
            String letra = suc.obtener(random.nextInt(suc.tamanio()));
            if (letra.charAt(0) == FIN_NOMBRE) {
                break;
            }
            nombre.append(letra);
            contexto = contexto.substring(1) + letra;
        }
        return nombre.toString();
    }

    // Tabla de letras (orden 2) con las palabras del corpus, para los nombres
    private void entrenarNombres(Lista<String> palabras) {
        for (int p = 0; p < palabras.tamanio(); p++) {
            String limpia = soloLetras(palabras.obtener(p)).toLowerCase();
            if (limpia.length() < 4) {
                continue;
            }
            String marcada = "" + INICIO_NOMBRE + INICIO_NOMBRE + limpia + FIN_NOMBRE;
            for (int i = 0; i + ORDEN_NOMBRES < marcada.length(); i++) {
                EntradaMarkov clave = new EntradaMarkov(marcada.substring(i, i + ORDEN_NOMBRES));
                String siguiente = marcada.substring(i + ORDEN_NOMBRES, i + ORDEN_NOMBRES + 1);
                EntradaMarkov existente = tablaNombres.buscarElemento(clave);
                if (existente == null) {
                    clave.agregarSucesor(siguiente);
                    tablaNombres.insertar(clave);
                } else {
                    existente.agregarSucesor(siguiente);
                }
            }
        }
    }

    private static String soloLetras(String texto) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isLetter(texto.charAt(i))) {
                sb.append(texto.charAt(i));
            }
        }
        return sb.toString();
    }

    // Separa por espacios sin usar split
    private static Lista<String> tokenizar(String texto) {
        Lista<String> palabras = new ListaEnlazada<>();
        StringBuilder actual = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (Character.isWhitespace(c)) {
                if (actual.length() > 0) {
                    palabras.agregar(actual.toString());
                    actual = new StringBuilder();
                }
            } else {
                actual.append(c);
            }
        }
        if (actual.length() > 0) {
            palabras.agregar(actual.toString());
        }
        return palabras;
    }

    private static String unir(Lista<String> palabras, int desde, int cantidad) {
        StringBuilder sb = new StringBuilder();
        for (int i = desde; i < desde + cantidad; i++) {
            if (i > desde) {
                sb.append(' ');
            }
            sb.append(palabras.obtener(i));
        }
        return sb.toString();
    }

    private static boolean terminaOracion(String palabra) {
        char c = palabra.charAt(palabra.length() - 1);
        return c == '.' || c == '!' || c == '?';
    }

    // Quita coma/punto y coma finales y cierra con punto
    private static void cerrarOracion(StringBuilder salida) {
        while (salida.length() > 0) {
            char c = salida.charAt(salida.length() - 1);
            if (c == ',' || c == ';' || c == ':') {
                salida.setLength(salida.length() - 1);
            } else {
                break;
            }
        }
        if (salida.length() > 0 && !terminaOracion(salida.substring(salida.length() - 1))) {
            salida.append('.');
        }
    }

    private String elegirInicio(Lista<EntradaMarkov> todas) {
        if (!inicios.estaVacia()) {
            return inicios.obtener(random.nextInt(inicios.tamanio()));
        }
        return todas.obtener(random.nextInt(todas.tamanio())).getEstado();
    }

    // Agrega las palabras de un estado a la salida y al contexto
    private void agregarEstado(String estado, StringBuilder salida, Lista<String> contexto) {
        Lista<String> palabras = tokenizar(estado);
        for (int i = 0; i < palabras.tamanio(); i++) {
            if (salida.length() > 0 && !(i == 0 && salida.charAt(salida.length() - 1) == ' ')) {
                salida.append(' ');
            }
            salida.append(palabras.obtener(i));
            contexto.agregar(palabras.obtener(i));
        }
    }

    // Busca un estado que termine con las últimas palabras del contexto
    private EntradaMarkov buscarPorRetroceso(Lista<String> contexto, Lista<EntradaMarkov> todas) {
        for (int recorte = 1; recorte < contexto.tamanio(); recorte++) {
            String sufijo = unir(contexto, recorte, contexto.tamanio() - recorte);
            for (int i = 0; i < todas.tamanio(); i++) {
                EntradaMarkov candidata = todas.obtener(i);
                String estado = candidata.getEstado();
                boolean coincide = estado.equals(sufijo) || estado.endsWith(" " + sufijo);
                if (coincide && !candidata.getSucesores().estaVacia()) {
                    return candidata;
                }
            }
        }
        return null;
    }
}

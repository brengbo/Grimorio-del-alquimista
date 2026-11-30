# Devolución — Game Jam Java II

Programación II · Tecnicatura Universitaria en Programación · UTN FRRe

## Equipo Galletita (Grimorio del alquimista)

- **Integrantes:** Mielich, Teo; Sosa, Elias; Rivas, Gaston; Garcia, Brenda; Jhonson, Aaron; Svoboda, Sofia
- **Compila:** Sí, de cero con javac
- **Requisitos de aprobación (sección 4):** cumplidos en el código
- **Nota sin defensa:** 0,66 (escala 0 a 1) · 61 de 92 puntos

_La nota final se completa con la defensa oral individual (8 puntos). Revisión hecha sobre el código del repositorio, compilado de cero con javac._

## Calificación por criterio

| Criterio | Puntaje | Escala 0–1 | Comentario |
|---|:-:|:-:|---|
| Árboles | 13 / 15 | 0,87 | ArbolBinario y ABB con eliminación, recorridos y árbol de decisión reconstruido desde archivo. |
| Grafos | 11 / 12 | 0,92 | BFS, DFS, camino mínimo y detección de ciclos en el mapa. |
| Markov y tokens | 12 / 13 | 0,92 | Modelo de orden k con retroceso, reinicio y token de fin; Trie con tokenización por coincidencia más larga. |
| Persistencia | 11 / 12 | 0,92 | Cuatro archivos con try-with-resources y respaldo. |
| POO y diseño | 8 / 10 | 0,80 | Buen diseño general; el uso de HashMap rompe la restricción de la sección 5. |
| Lista, Pila y Cola | 5 / 5 | 1,00 | Lista, Pila y Cola con función real. |
| Juego | 7 / 8 | 0,88 | Juego completo y con identidad visual. |
| Informe y pruebas | 4 / 7 | 0,57 | No hay informe técnico: la presentación del 30/11 muestra la arquitectura y código, pero casi no tiene Big-O ni formatos de archivo. La batería de pruebas es corta. |
| Descuentos | -10 | -0,10 | Uso de java.util.HashMap/Map en juego/interfaz/Sprites.java y FuentePixel.java (colección prohibida). |
| **Subtotal sin defensa** | **61 / 92** | **0,66** | Suma de los ocho criterios menos los descuentos. |
| Defensa oral individual | __ / 8 | | A completar en la defensa. |

## Lo que está bien

- Estructuras completas e integradas en el juego.
- Buen control de calidad del modelo de Markov.

## Lo que hay que mejorar

- Entregar el informe técnico: formatos de archivo, Big-O de cada estructura, comparación de Markov y decisiones de diseño.
- Reemplazar HashMap/Map por una estructura propia (por ejemplo, el ABB con clave).
- Ampliar PruebaEstructuras hasta cubrir los casos pedidos (árbol vacío, grafo sin aristas, etc.).

## Preguntas posibles en la defensa

- ¿Por qué usaron HashMap en la interfaz y con qué estructura propia lo reemplazarían?
- ¿Cuál es el Big-O de buscar en su ABB y de tokenizar con el Trie?
- Cada integrante: expliquen una clase de un módulo que no hayan programado.

---

Prof. Ing. Juan Manuel Goya

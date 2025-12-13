# Sudoku JavaFX – Especificación y Diseño

## 1️⃣  ANÁLISIS DEL PROYECTO

### 1.1.  Objetivo

Crear una aplicación **desktop** en **Java + JavaFX** que permita al usuario jugar al Sudoku con las siguientes características especiales:

| Nº | Funcionalidad solicitada |
|---|---------------------------|
| 1 | Cargar/crear un tablero con los valores **fijos** (las pistas del puzzle). |
| 2 | Permitir al usuario introducir **números** en cualquier celda vacía. |
| 3 | Cada número introducido puede ser **fijo** (el usuario decide “bloquearlo”) o **provisional**. |
| 4 | Cada jugada queda **enumerada** (1, 2, 3 …) y se guarda en un **listado de movimientos**. |
| 5 | En la propia celda se muestra **el número y el número de jugada** (ej. “5 (12)”). |
| 6 | El color de la celda indica si el número es **fijo** (ej. azul) o **provisional** (ej. naranja). |
| 7 | Al colocar un número provisional se dibuja una **cruz** (fila + columna) resaltada. |
| 8 | Si esa jugada **elimina** la única posibilidad de ese mismo dígito en otro sub‑cuadro (3×3), ese dígito se muestra **tenue** en la celda correspondiente durante unos segundos. |
| 9 | Se pueden **deshacer** movimientos y volver a rehacerlos. |
|10| (Opcional) Guardar/cargar el estado del juego. |

### 1.2.  Requisitos no funcionales

| Tipo | Detalle |
|------|---------|
| **Rendimiento** | UI instantánea; los cálculos de eliminación de candidatos deben ejecutarse en < 50 ms (tablero 9×9). |
| **Portabilidad** | Java 11+ (o la versión que use tu JDK) + JavaFX 17 (o superior). |
| **Usabilidad** | Interfaz clara, colores accesibles, atajos de teclado (p.e. `Ctrl+Z` → undo). |
| **Mantenibilidad** | Arquitectura **MVC/MVP** separando lógica del juego (modelo) de la UI (vista/controlador). |
| **Testabilidad** | Lógica del tablero y del gestor de movimientos debe ser testeable con JUnit. |
| **Escalabilidad** | El motor de reglas (validación, candidatos) está desacoplado para poder añadir variantes (Sudoku X, Killer, etc.). |

### 1.3.  Casos de uso (UML *Use‑Case*)

```
[Jugador] --> (Crear / cargar tablero)
[Jugador] --> (Colocar número)
[Jugador] --> (Marcar número como fijo)
[Jugador] --> (Deshacer movimiento)
[Jugador] --> (Rehacer movimiento)
[Jugador] --> (Ver listado de movimientos)
[Motor Sudoku] --> (Validar jugada)
[Motor Sudoku] --> (Calcular candidatos)
[Motor Sudoku] --> (Detectar eliminación de único candidato)
```

### 1.4.  Modelo de dominio

| Clase | Responsabilidad |
|-------|-----------------|
| **Cell** | Posición (row, col), valor actual, tipo (`EMPTY`, `FIXED`, `PROVISIONAL`), número de jugada que lo introdujo, lista de candidatos (Set<Integer>). |
| **Board** | Matriz 9×9 de `Cell`. Métodos: `placeNumber(row,col,value,Mode)`, `removeNumber(row,col)`, `isValid(row,col,value)`, `calculateCandidates()`. |
| **Move** | Id (secuencial), `row`, `col`, `value`, `Mode` (`FIXED`/`PROVISIONAL`), timestamp. |
| **MoveManager** | Pilas `undoStack` y `redoStack`. Operaciones: `doMove(Move)`, `undo()`, `redo()`. |
| **SudokuSolver (optional)** | Algoritmo de back‑tracking para validar que el puzzle tiene solución única (puede usarse al cargar). |
| **HighlightService** | Gestiona los efectos temporales (cruz, candidato tenue) usando `PauseTransition`. |
| **BoardView** (JavaFX) | `GridPane` con 81 `CellPane` (un `StackPane` por celda). |
| **CellPane** | UI de una celda: `Label` para número + jugada, `Rectangle`/`Border` para color, `Line` para cruz, etc. |
| **MoveListView** | `ListView<Move>` que muestra el historial. |
| **MainController** | Conecta `Board`, `MoveManager` y la UI (FXML). Maneja eventos de teclado y mouse. |

### 1.5.  Algoritmos clave

1. **Validar jugada**

   ```java
   boolean isValid(int r, int c, int v) {
       // fila
       for (int j=0;j<9;j++) if (board[r][j].value == v) return false;
       // columna
       for (int i=0;i<9;i++) if (board[i][c].value == v) return false;
       // sub‑cuadro 3x3
       int boxRow = (r/3)*3, boxCol = (c/3)*3;
       for (int i=boxRow;i<boxRow+3;i++)
           for (int j=boxCol;j<boxCol+3;j++)
               if (board[i][j].value == v) return false;
       return true;
   }
   ```

2. **Calcular candidatos** (para cada celda vacía)

    - Iniciar con `{1..9}`.
    - Eliminar valores presentes en fila, columna y sub‑cuadro.

3. **Detección de “único candidato”** (para el requisito 8)

    - Después de colocar una provisional, recalcular candidatos.
    - Para cada sub‑cuadro, para cada dígito `d`, contar cuántas celdas lo tienen como candidato.
    - Si el recuento es **1** y esa celda todavía está vacía → marcarla como **candidato tenue** (`d` en gris).

4. **Highlight de cruz**

    - Cuando se coloca una provisional, crear dos `Line` (horizontal + vertical) que atraviesen toda la fila/columna.
    - Añadir a la capa de la celda (`CellPane`) con estilo `-fx-stroke: orange; -fx-opacity: 0.3;`.
    - Usar `PauseTransition` de 2 s para removerlas automáticamente.

5. **Enumeración de jugadas**

    - `MoveManager` lleva un contador `nextId`. Cada `Move` recibe ese id y se incrementa.

6. **Deshacer / rehacer**

    - `undo()` saca el último `Move` de `undoStack`, llama a `board.removeNumber(row,col)`, lo pone en `redoStack`.
    - `redo()` hace lo inverso.

---

## 2️⃣  DISEÑO DE LA SOLUCIÓN

### 2.1.  Arquitectura (MVC)

```
+-------------------+          +-------------------+          +-------------------+
|   Modelo (Board,  |  <---->  |   Controlador     |  <----> |   Vista (FXML +   |
|   Cell, Move, …)  |          |   MainController  |          |   JavaFX Nodes)   |
+-------------------+          +-------------------+          +-------------------+
```

- **Modelo**: clases puras de Java (sin dependencia de JavaFX).
- **Controlador**: lógica de negocio, gestión de eventos, actualización del modelo y de la vista.
- **Vista**: FXML + CSS, contiene solo referencias a nodos (GridPane, ListView, etc.).

### 2.2.  Diagrama de clases (simplificado)

```
┌─────────────────────┐
│       Board         │
│---------------------│
│ - cells: Cell[9][9] │
│ - size = 9          │
│---------------------│
│ + placeNumber(...)  │
│ + removeNumber(...) │
│ + isValid(...)      │
│ + calculateCand...  │
└─────────▲───────────┘
          │
          │ 1
          │
┌─────────┴───────────┐
│        Cell         │
│---------------------│
│ - row, col : int    │
│ - value : int (0)   │
│ - type : CellType   │
│ - moveId : int      │
│ - candidates : Set  │
│---------------------│
│ + setValue(...)     │
│ + clear()           │
└─────────────────────┘

┌─────────────────────┐
│       Move          │
│---------------------│
│ - id : int          │
│ - row, col : int    │
│ - value : int       │
│ - mode : MoveMode   │
│ - timestamp : long  │
└─────────────────────┘

┌─────────────────────┐
│   MoveManager       │
│---------------------│
│ - undoStack : Stack │
│ - redoStack : Stack │
│ - nextId : int      │
│---------------------│
│ + doMove(Move)      │
│ + undo()            │
│ + redo()            │
└─────────────────────┘

┌─────────────────────┐
│ HighlightService    │
│---------------------│
│ + showCross(row,col)│
│ + showFaintCandidate│
│   (row,col,value)   │
└─────────────────────┘

┌─────────────────────┐
│   MainController    │
│---------------------│
│ - board : Board     │
│ - moveMgr : MoveMgr │
│ - highlightSrv : HS │
│ - grid : GridPane   │
│ - listView : ListV  │
│---------------------│
│ + initialize()      │
│ + onCellClicked(...)│
│ + onKeyPressed(...) │
│ + undoAction()      │
│ + redoAction()      │
└─────────────────────┘
```

### 2.3.  Diagrama de secuencia – “Colocar número provisional”

```
Jugador → MainController : click cell (r,c)
MainController → Board : isValid(r,c,value)?
Board → Board : calculateCandidates()
Board → MoveManager : doMove(new Move(..., PROVISIONAL))
MoveManager → Board : placeNumber(r,c,value,PROVISIONAL)
Board → Cell : setValue(value, PROVISIONAL, moveId)
MainController → HighlightService : showCross(r,c)
HighlightService → UI (CellPane) : dibuja líneas
HighlightService → UI (CellPane) : schedule removal (PauseTransition)
MainController → HighlightService : checkUniqueCandidate(value)
HighlightService → Board : getCandidates()
HighlightService → UI : showFaintCandidate(row2,col2,value) (temporal)
MainController → ListView : add Move to list
```

### 2.4.  Diagrama de secuencia – “Deshacer”

```
Jugador → MainController : Ctrl+Z (undo)
MainController → MoveManager : undo()
MoveManager → Board : removeNumber(row,col)
Board → Cell : clear()
MainController → HighlightService : clearAllHighlights()
MainController → ListView : remove last entry
```

### 2.5.  UI (FXML) – Esqueleto

```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.control.*?>
<?import javafx.geometry.*?>

<BorderPane fx:id="root" xmlns:fx="http://javafx.com/fxml"
            fx:controller="sudoku.controller.MainController">

    <!-- PANEL CENTRAL: TABLERO -->
    <center>
        <GridPane fx:id="grid"
                  gridLinesVisible="true"
                  style="-fx-background-color: #fafafa;"
                  prefWidth="540" prefHeight="540">
            <!-- 81 CellPane se crean dinámicamente en el controller -->
        </GridPane>
    </center>

    <!-- PANEL LATERAL IZQUIERDO: LISTADO DE MOVIMIENTOS -->
    <left>
        <VBox spacing="10" padding="10">
            <Label text="Listado de Movimientos" style="-fx-font-size: 16px; -fx-font-weight: bold;"/>
            <ListView fx:id="moveListView" prefWidth="200"/>
        </VBox>
    </left>
</BorderPane>
```

### 2.6.  Estilos CSS (estilo básico)

```css
/* Fondo general */
.root {
    -fx-font-family: 'Segoe UI', sans-serif;
    -fx-background-color: #f4f4f4;
}

/* El GridPane del tablero */
.sudoku-grid {
    -fx-background-color: black;
    -fx-padding: 2;
    -fx-hgap: 1;
    -fx-vgap: 1;
}

/* Cada celda individual */
.cell-pane {
    -fx-background-color: white;
    -fx-cursor: hand;
}

.cell-pane:hover {
    -fx-background-color: #e8f0fe;
}

.cell-selected {
    -fx-background-color: #bbdefb !important; /* Azul muy claro */
}

/* Texto del número principal */
.cell-value {
    -fx-font-size: 24px;
    -fx-font-weight: bold;
}
```

### 3️⃣  PLAN DE IMPLEMENTACIÓN
1. **Configurar proyecto**: Crear proyecto JavaFX con Maven/Gradle, añadir dependencias.
2. **Modelo**: Implementar clases `Cell`, `Board`, `Move`, `MoveManager`.
3. **Controlador**: Implementar `MainController` con lógica básica (colocar números, deshacer/rehacer).
4. **Vista**: Crear FXML y CSS, inicializar `GridPane` con `CellPane`.
5. **Funcionalidades avanzadas**: Implementar resaltado de cruz, detección de candidato tenue.
6. **Pruebas unitarias**: Escribir tests JUnit para `Board` y `MoveManager`.
7. **Refinamientos UI/UX**: Mejorar estilos, añadir atajos de teclado.
8. **Documentación**: Completar README, comentarios en código.
9. **Revisión y pruebas finales**: Testear la aplicación completa, corregir errores.
10. **Entrega**: Empaquetar y subir el proyecto a repositorio (GitHub, etc.).
11. **(Opcional) Guardar/cargar estado del juego**: Implementar serialización del `Board` y `MoveManager`.
12. **(Opcional) Implementar SudokuSolver**: Añadir funcionalidad para validar puzzles al cargar.
13. **(Opcional) Añadir variantes de Sudoku**: Extender el motor para soportar reglas adicionales.
14. **(Opcional) Mejorar UI**: Añadir animaciones, sonidos, temas de color.
15. **(Opcional) Internacionalización**: Soportar múltiples idiomas en la UI
16. **(Opcional) Publicar la aplicación**: Crear instaladores para diferentes plataformas (Windows, macOS, Linux).
17. **(Opcional) Recopilar feedback de usuarios**: Realizar pruebas con usuarios reales y ajustar la aplicación según sus comentarios.
18. **(Opcional) Actualizaciones y mantenimiento**: Planificar futuras mejoras y correcciones de bugs basadas en el uso real de la aplicación.

---

### 4️⃣  EJECUTAR LA APLICACIÓN

Para ejecutar la aplicación, asegúrate de tener instalado Java 11+ y JavaFX 17+. Luego, sigue estos pasos:

1. Clona el repositorio:

```bash
  git clone
```

2. Navega al directorio del proyecto

```bash
  cd nombre-del-proyecto
```

3. Ejecuta la aplicación con Maven:

```bash
  mvn clean javafx:run
```

### 5️⃣  CONCLUSIÓN

- Ejemplo completo de una aplicación de Sudoku en JavaFX con funcionalidades avanzadas y una arquitectura bien definida. Este diseño modular facilita la extensión futura y el mantenimiento del código.
- Imagen de ejemplo de la aplicación en funcionamiento:
![Sudoku JavaFX](sudoku-completado-01.png)


### 6️⃣  Carga de ficheros de tableros

- Los tableros de Sudoku pueden cargarse desde ficheros de texto con el siguiente formato con estensión `.sudo`:
```
- - 5 | - - - | 3 6 -
- 9 - | - - 4 | - - -
8 - - | - - - | - - -
------+-------+------
1 - 6 | 3 - - | - 8 4
- - - | - 5 1 | - 2 7
- - - | - - - | - - -
------+-------+------
9 - 2 | - 1 5 | 7 - -
3 - 8 | - - - | 2 - -
- - - | - - - | - - -
``` 

Cada línea representa una fila del tablero, los números representan las pistas fijas y los guiones (`-`) representan celdas vacías. Las líneas con `------+-------+------` son opcionales y solo sirven para mejorar la legibilidad.

- [Sudoku](https://www.sudokuwiki.org/Sudoku.htm) pagina donde te ayuda a resolver Sudokus.
- Utiliza esta herramienta para comprobar la validez de los tableros que crees o cargues en la aplicación.
-  Con la utilidad de la clase `SudoConverter.java` tranforma tableros de formato `.sudo` a valores en una sola linea y viceversa.
  - `005000360090004000800000000106300084000051027000000000902015700300000200000000000`
- Más información revisar el tests de la clase `SudoConverterTest.java`
---
¡Disfruta jugando al Sudoku! 🧩🎉

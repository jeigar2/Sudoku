package es.comepiedras.retosprogramacion.sudoku;

import es.comepiedras.retosprogramacion.sudoku.model.SudokuModel;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

// Controlador principal
public class SudokuController {

    @FXML
    private GridPane sudokuGrid;
    @FXML
    private ListView<String> moveListView;
    @FXML
    private CheckBox chkFixed;
    @FXML
    private Pane effectsLayer;

    private SudokuModel model;
    private ObservableList<String> movesHistory;

    // Matriz de referencias a los Panes de la UI para actualizar rápido
    private StackPane[][] cellPanes = new StackPane[9][9];
    private int selectedRow = -1;
    private int selectedCol = -1;

    @FXML
    public void initialize() {
        model = new SudokuModel();
        //model.loadDummyBoard(); // Carga datos de prueba
        movesHistory = FXCollections.observableArrayList();
        moveListView.setItems(movesHistory);

        buildGrid();
        refreshBoard();
    }

    public void requestFocus() {
        sudokuGrid.requestFocus();
    }

    // Construcción dinámica de la UI del tablero
    private void buildGrid() {
        sudokuGrid.getChildren().clear();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                StackPane cell = createCellPane(r, c);
                cellPanes[r][c] = cell;
                sudokuGrid.add(cell, c, r);
            }
        }
    }

    private StackPane createCellPane(int r, int c) {
        StackPane pane = new StackPane();
        pane.setPrefSize(50, 50);
        pane.getStyleClass().add("cell-pane");

        // Bordes gruesos para separar cuadrantes 3x3
        if (c == 2 || c == 5) pane.getStyleClass().add("thick-border-right");
        if (r == 2 || r == 5) pane.getStyleClass().add("thick-border-bottom");
        if ((c == 2 || c == 5) && (r == 2 || r == 5)) pane.getStyleClass().add("thick-border-both");

        // Evento de Click
        pane.setOnMouseClicked(e -> selectCell(r, c));

        // Etiquetas internas (Valor y # Jugada)
        Label valueLabel = new Label();
        valueLabel.getStyleClass().add("cell-value");

        Label moveIdLabel = new Label();
        moveIdLabel.getStyleClass().add("cell-move-id");
        StackPane.setAlignment(moveIdLabel, Pos.TOP_RIGHT);

        pane.getChildren().addAll(valueLabel, moveIdLabel);
        return pane;
    }

    private void selectCell(int r, int c) {
        // Limpiar selección anterior
        if (selectedRow != -1 && selectedCol != -1) {
            cellPanes[selectedRow][selectedCol].getStyleClass().remove("cell-selected");
        }

        selectedRow = r;
        selectedCol = c;
        cellPanes[r][c].getStyleClass().add("cell-selected");

        // Poner foco en el grid para capturar teclado
        sudokuGrid.requestFocus();
    }

    // Manejo global de teclas (Puesto en el grid o root en el FXML)
    // Nota: Necesitamos vincular esto en el initialize o FXML
    @FXML
    public void onKeyPressed(KeyEvent event) {
        if (selectedRow == -1) return;

        // Verificar si la celda está bloqueada
        if (model.getCell(selectedRow, selectedCol).isLocked()) {
            flashError(selectedRow, selectedCol);
            // mostrar mensaje de error opcional

            return;
        }

        KeyCode code = event.getCode();
        // Números 1-9
        if (code.isDigitKey()) {
            int val = Integer.parseInt(event.getText());
            if (val >= 1 && val <= 9) {
                attemptMove(val);
            }
        }
        // Borrar
        else if (code == KeyCode.BACK_SPACE || code == KeyCode.DELETE) {
            attemptMove(0);
        }
        // Movimiento con flechas (Opcional, simple implementación)
        else if (code == KeyCode.UP && selectedRow > 0) selectCell(selectedRow - 1, selectedCol);
        else if (code == KeyCode.DOWN && selectedRow < 8) selectCell(selectedRow + 1, selectedCol);
        else if (code == KeyCode.LEFT && selectedCol > 0) selectCell(selectedRow, selectedCol - 1);
        else if (code == KeyCode.RIGHT && selectedCol < 8) selectCell(selectedRow, selectedCol + 1);
    }

    private void attemptMove(int value) {
        boolean isFixed = chkFixed.isSelected();

        // Si no es borrado, validar
        if (value != 0) {
            if (!model.isValidMove(selectedRow, selectedCol, value)) {
                flashError(selectedRow, selectedCol);
                return;
            }
        }

        // Realizar movimiento
        var move = model.placeNumber(selectedRow, selectedCol, value, isFixed);
        if (move != null) {
            refreshCell(selectedRow, selectedCol);

            // Registrar siempre el movimiento (incluye borrados)
            movesHistory.add(move.toString());

            // Requisito 7: Cruz visual si es provisional
            if (!isFixed && value != 0) {
                showCrossHighlight(selectedRow, selectedCol);
                // Requisito 8: Candidato tenue (Simulación visual)
                checkAndShowFaintCandidate(selectedRow, selectedCol, value);
            }
        }
    }

    // Requisito 7: Cruz Resaltada (Fila + Columna)
    private void showCrossHighlight(int r, int c) {
        double w = cellPanes[0][0].getWidth();
        double h = cellPanes[0][0].getHeight();

        // Coordenadas relativas al grid
        double startX = sudokuGrid.getLayoutX();
        double startY = sudokuGrid.getLayoutY();

        // Linea horizontal
        Line hLine = new Line(0, (r * h) + (h / 2), 9 * w, (r * h) + (h / 2));
        hLine.setStroke(Color.ORANGE);
        hLine.setStrokeWidth(3);
        hLine.setOpacity(0.5);

        // Linea vertical
        Line vLine = new Line((c * w) + (w / 2), 0, (c * w) + (w / 2), 9 * h);
        vLine.setStroke(Color.ORANGE);
        vLine.setStrokeWidth(3);
        vLine.setOpacity(0.5);

        effectsLayer.getChildren().addAll(hLine, vLine);

        // Desaparecer en 2 segundos
        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(e -> effectsLayer.getChildren().removeAll(hLine, vLine));
        pause.play();
    }

    // Requisito 8: Simulación de "Candidato eliminado tenue"
    private void checkAndShowFaintCandidate(int r, int c, int val) {
        // Lógica simplificada: Buscamos una celda vacía en el MISMO bloque 3x3
        // que pudiera haber tenido este valor como candidato.
        int startR = (r / 3) * 3;
        int startC = (c / 3) * 3;

        for (int i = startR; i < startR + 3; i++) {
            for (int j = startC; j < startC + 3; j++) {
                if (i == r && j == c) continue;

                // Si la celda está vacía, mostramos el número "fantasma" que ya no puede ir ahí
                if (model.getCell(i, j).getValue() == 0) {
                    showFaintNumber(i, j, val);
                    // Solo mostramos uno para no saturar la UI en este ejemplo
                    return;
                }
            }
        }
    }

    private void showFaintNumber(int r, int c, int val) {
        StackPane targetPane = cellPanes[r][c];
        Label ghost = new Label(String.valueOf(val));
        ghost.setStyle("-fx-text-fill: gray; -fx-font-size: 20; -fx-opacity: 0.5;");
        targetPane.getChildren().add(ghost);

        FadeTransition ft = new FadeTransition(Duration.seconds(1.5), ghost);
        ft.setFromValue(0.5);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> targetPane.getChildren().remove(ghost));
        ft.play();
    }

    private void flashError(int r, int c) {
        StackPane pane = cellPanes[r][c];
        pane.setStyle("-fx-background-color: #ffcdd2;"); // Rojo claro
        PauseTransition pt = new PauseTransition(Duration.millis(300));
        pt.setOnFinished(e -> {
            pane.setStyle("");
            pane.getStyleClass().add("cell-pane");
            if (r == selectedRow && c == selectedCol) pane.getStyleClass().add("cell-selected");
        });
        pt.play();
    }

    // Actualiza UI desde el modelo
    private void refreshBoard() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                refreshCell(r, c);
            }
        }
    }

    private void refreshCell(int r, int c) {
        var cellData = model.getCell(r, c);
        StackPane pane = cellPanes[r][c];

        Label valLbl = (Label) pane.getChildren().get(0);
        Label movLbl = (Label) pane.getChildren().get(1);

        if (cellData.getValue() == 0) {
            valLbl.setText("");
            movLbl.setText("");
        } else {
            valLbl.setText(String.valueOf(cellData.getValue()));
            // Requisito 6: Estilos de color
            valLbl.getStyleClass().removeAll("value-fixed", "value-provisional");
            valLbl.getStyleClass().add(cellData.isFixed() ? "value-fixed" : cellData.isLocked() ? "value-given" : "value-provisional");

            // Requisito 5: Mostrar número de jugada
            movLbl.setText(cellData.getMoveId() > 0 ? "(" + cellData.getMoveId() + ")" : "");
        }
    }

    @FXML
    public void handleUndo() {
        var move = model.undo();
        if (move != null) {
            refreshCell(move.row, move.col);
            if (!movesHistory.isEmpty()) movesHistory.remove(movesHistory.size() - 1);
        }
    }

    @FXML
    public void handleRedo() {
        var move = model.redo();
        if (move != null) {
            refreshCell(move.row, move.col);
            movesHistory.add(move.toString());
        }
    }

    // Nuevo: abrir diálogo para cargar fichero .sudo y aplicar al modelo
    @FXML
    public void handleOpenSudoFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Abrir fichero .sudo");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku files", "*.sudo"));
        File file = chooser.showOpenDialog(sudokuGrid.getScene() != null ? sudokuGrid.getScene().getWindow() : null);
        if (file == null) return;

        try {
            boolean ok = model.loadFromSudoFile(file.toPath());
            if (ok) {
                movesHistory.clear();
                refreshBoard();
            } else {
                showTransientMessage("Fichero .sudo con formato inválido", 2);
            }
        } catch (IOException e) {
            showTransientMessage("Error leyendo fichero: " + e.getMessage(), 2);
        }
    }

    // Nuevo: guardar historial a fichero de texto
    @FXML
    public void handleSaveHistory() {
        if (movesHistory == null || movesHistory.isEmpty()) {
            showTransientMessage("Historial vacío, nada que guardar", 1.5);
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar historial");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
        File file = chooser.showSaveDialog(sudokuGrid.getScene() != null ? sudokuGrid.getScene().getWindow() : null);
        if (file == null) return;

        try {
            Files.write(file.toPath(), movesHistory);
            showTransientMessage("Historial guardado: " + file.getName(), 2);
        } catch (IOException e) {
            showTransientMessage("Error guardando historial: " + e.getMessage(), 2);
        }
    }

    // Mensaje temporal simple en la capa de efectos
    private void showTransientMessage(String text, double seconds) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-background-color: #ffcdd2; -fx-padding: 6; -fx-border-radius:4; -fx-background-radius:4;");
        lbl.setLayoutX(10);
        lbl.setLayoutY(10);
        effectsLayer.getChildren().add(lbl);
        PauseTransition pt = new PauseTransition(Duration.seconds(seconds));
        pt.setOnFinished(e -> effectsLayer.getChildren().remove(lbl));
        pt.play();
    }
}

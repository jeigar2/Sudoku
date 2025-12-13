package es.comepiedras.retosprogramacion.sudoku.model;

import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

// --- CLASE BOARD (MODELO PRINCIPAL) ---
public class SudokuModel {
    private Cell[][] grid;
    private Stack<Move> undoStack;
    private Stack<Move> redoStack;
    private int moveCounter;

    public SudokuModel() {
        grid = new Cell[9][9];
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }
        undoStack = new Stack<>();
        redoStack = new Stack<>();
        moveCounter = 1;
    }

    public Cell getCell(int r, int c) {
        return grid[r][c];
    }

    // Valida reglas básicas de Sudoku
    public boolean isValidMove(int r, int c, int val) {
        if (val == 0) return true;
        // Fila y Columna
        for (int i = 0; i < 9; i++) {
            if (i != c && grid[r][i].getValue() == val) return false;
            if (i != r && grid[i][c].getValue() == val) return false;
        }
        // Subcuadro 3x3
        int startR = (r / 3) * 3;
        int startC = (c / 3) * 3;
        for (int i = startR; i < startR + 3; i++) {
            for (int j = startC; j < startC + 3; j++) {
                if ((i != r || j != c) && grid[i][j].getValue() == val) return false;
            }
        }
        return true;
    }

    // Ejecuta un movimiento y lo guarda en el historial
    public Move placeNumber(int r, int c, int val, boolean fixed) {
        Cell cell = grid[r][c];
        int oldVal = cell.getValue();

        // Si el valor es el mismo, no hacemos nada
        if (oldVal == val) return null;

        // Limpiar redo stack al hacer nuevo movimiento
        redoStack.clear();

        int currentId = moveCounter++;
        Move move = new Move(currentId, r, c, oldVal, val, fixed);

        // Aplicar cambio
        cell.setValue(val);
        cell.setFixed(fixed);
        cell.setMoveId(val == 0 ? 0 : currentId);

        undoStack.push(move);
        return move;
    }

    // Retorna la celda que se modificó para actualizar la vista
    public Move undo() {
        if (undoStack.isEmpty()) return null;
        Move move = undoStack.pop();

        Cell cell = grid[move.row][move.col];
        cell.setValue(move.oldValue);
        // Restauramos el moveId anterior (lógica simplificada: si vuelve a 0, moveId 0)
        cell.setMoveId((move.oldValue == 0) ? 0 : move.id - 1);

        redoStack.push(move);
        moveCounter--;
        return move;
    }

    public Move redo() {
        if (redoStack.isEmpty()) return null;
        Move move = redoStack.pop();

        Cell cell = grid[move.row][move.col];
        cell.setValue(move.newValue);
        cell.setFixed(move.isFixed);
        cell.setMoveId(move.id);

        undoStack.push(move);
        moveCounter++;
        return move;
    }

    // Método auxiliar para inicializar un tablero de prueba
    public void loadDummyBoard() {
        // Unos pocos valores fijos
        grid[0][0].setValue(5); grid[0][0].setFixed(true);
        grid[1][1].setValue(3); grid[1][1].setFixed(true);
        grid[4][4].setValue(7); grid[4][4].setFixed(true);
        grid[8][8].setValue(9); grid[8][8].setFixed(true);
    }

    // Nuevo: carga un fichero con formato .sudo y coloca los valores en el grid.
    // Formato esperado: 9 líneas con 9 tokens cada una; '-' representa celda vacía.
    // Separadores como '|' y espacios son ignorados.
    public boolean loadFromSudoFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        List<String> tokens = new ArrayList<>();

        for (String line : lines) {
            if (line == null) continue;
            String t = line.trim();
            if (t.isEmpty()) continue;
            // eliminar barras separadoras y comas, tabulaciones
            t = t.replace("|", " ").replaceAll("[,]", " ");
            String[] parts = t.split("\\s+");
            for (String p : parts) {
                if (p.isEmpty()) continue;
                if (p.equals("-") || p.equals("0")) tokens.add("0");
                else if (p.matches("[1-9]")) tokens.add(p);
                // ignorar cualquier otro caracter
            }
        }

        if (tokens.size() < 81) {
            // no hay suficientes valores
            return false;
        }

        // Reiniciar estado
        undoStack.clear();
        redoStack.clear();
        moveCounter = 1;

        // Rellenar grid con los primeros 81 tokens
        int idx = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int val = Integer.parseInt(tokens.get(idx++));
                Cell cell = grid[r][c];
                cell.setValue(val);
                // Asumimos que los números del fichero son pistas/fijas
                cell.setLocked(val != 0);
                cell.setGiven(val != 0);
                cell.setMoveId(0);
            }
        }

        return true;
    }

    // Nuevo: reset del tablero al estado vacío (limpia valores y estado)
    public void resetBoard() {
        // Limpiar todas las celdas
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Cell cell = grid[r][c];
                cell.setValue(0);
                cell.setFixed(false);
                // limpiar flags
                cell.setGiven(false);
                cell.setLocked(false);
                cell.setMoveId(0);
            }
        }
        // Reiniciar historial
        undoStack.clear();
        redoStack.clear();
        moveCounter = 1;
    }
}

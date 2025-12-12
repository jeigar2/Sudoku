package es.comepiedras.retosprogramacion.sudoku.model;

// --- CLASE MOVE ---
public class Move {
    public int id;
    public int row, col;
    public int oldValue, newValue;
    public boolean isFixed; // Si es true, es una pista inicial o bloqueada

    public Move(int id, int row, int col, int oldValue, int newValue, boolean isFixed) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.isFixed = isFixed;
    }

    @Override
    public String toString() {
        // Mostrar claramente cuando un movimiento es un borrado (newValue == 0)
        if (this.newValue == 0) {
            return String.format("#%d: [%d,%d] %d -> (borrado) (%s)",
                    id, row + 1, col + 1, oldValue, isFixed ? "Fijo" : "Prov.");
        }

        return String.format("#%d: [%d,%d] %d -> %d (%s)",
                id, row + 1, col + 1, oldValue, newValue, isFixed ? "Fijo" : "Prov.");
    }
}

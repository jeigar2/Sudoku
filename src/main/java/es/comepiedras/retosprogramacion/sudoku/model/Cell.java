package es.comepiedras.retosprogramacion.sudoku.model;

// --- CLASE CELL ---
public class Cell {
    private int row;
    private int col;
    private int value;
    private boolean isFixed;
    private boolean isLocked;
    private boolean isGiven; // marcada como pista al cargar .sudo
    private int moveId; // El número de jugada que puso este valor

    public Cell(int row, int col) {
        this.setRow(row);
        this.setCol(col);
        this.setValue(0);
        this.setFixed(false);
        this.setMoveId(0);
        this.setLocked(false);
        this.setGiven(false);
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isFixed() {
        return isFixed;
    }

    public void setFixed(boolean fixed) {
        isFixed = fixed;
    }

    public int getMoveId() {
        return moveId;
    }

    public void setMoveId(int moveId) {
        this.moveId = moveId;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public void setGiven(boolean given) {
        isGiven = given;
    }

    public boolean isGiven() {
        return isGiven;
    }
}

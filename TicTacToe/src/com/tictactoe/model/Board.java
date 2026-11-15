package com.tictactoe.model;

/**
 * n×n Symbol grid. Mutable for place; copy() supports future AI search.
 */
public class Board {
    private final int size;
    private final Symbol[][] grid;

    public Board(int size) {
        if (size < 1) {
            throw new IllegalArgumentException("size must be >= 1");
        }
        this.size = size;
        this.grid = new Symbol[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                grid[r][c] = Symbol.EMPTY;
            }
        }
    }

    private Board(int size, Symbol[][] grid) {
        this.size = size;
        this.grid = grid;
    }

    public int size() {
        return size;
    }

    public Symbol get(Cell cell) {
        return grid[cell.getRow()][cell.getCol()];
    }

    public boolean isInBounds(Cell cell) {
        return cell.getRow() >= 0
                && cell.getCol() >= 0
                && cell.getRow() < size
                && cell.getCol() < size;
    }

    public boolean isCellEmpty(Cell cell) {
        return isInBounds(cell) && get(cell) == Symbol.EMPTY;
    }

    public void place(Symbol symbol, Cell cell) {
        if (symbol == null || symbol == Symbol.EMPTY) {
            throw new IllegalArgumentException("symbol must be X or O");
        }
        if (!isInBounds(cell)) {
            throw new IllegalArgumentException("cell out of bounds: " + cell);
        }
        if (!isCellEmpty(cell)) {
            throw new IllegalStateException("cell already occupied: " + cell);
        }
        grid[cell.getRow()][cell.getCol()] = symbol;
    }

    public boolean isFull() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c] == Symbol.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    public void clear() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                grid[r][c] = Symbol.EMPTY;
            }
        }
    }

    public Board copy() {
        Symbol[][] copy = new Symbol[size][size];
        for (int r = 0; r < size; r++) {
            System.arraycopy(grid[r], 0, copy[r], 0, size);
        }
        return new Board(size, copy);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Symbol s = grid[r][c];
                sb.append(s == Symbol.EMPTY ? "." : s.name());
                if (c < size - 1) {
                    sb.append(' ');
                }
            }
            if (r < size - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }
}

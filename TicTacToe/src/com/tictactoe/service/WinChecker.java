package com.tictactoe.service;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Symbol;

import java.util.Optional;

/**
 * Scans for a contiguous winLength of the same non-EMPTY symbol
 * on rows, columns, and both diagonal directions.
 */
public class WinChecker {

    public Optional<Symbol> findWinner(Board board, int winLength) {
        int n = board.size();
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                Symbol start = board.get(new Cell(r, c));
                if (start == Symbol.EMPTY) {
                    continue;
                }
                if (hasLine(board, r, c, 0, 1, winLength, start)
                        || hasLine(board, r, c, 1, 0, winLength, start)
                        || hasLine(board, r, c, 1, 1, winLength, start)
                        || hasLine(board, r, c, 1, -1, winLength, start)) {
                    return Optional.of(start);
                }
            }
        }
        return Optional.empty();
    }

    private boolean hasLine(Board board, int row, int col, int dRow, int dCol,
                            int winLength, Symbol symbol) {
        int n = board.size();
        for (int i = 0; i < winLength; i++) {
            int r = row + i * dRow;
            int c = col + i * dCol;
            if (r < 0 || c < 0 || r >= n || c >= n) {
                return false;
            }
            if (board.get(new Cell(r, c)) != symbol) {
                return false;
            }
        }
        return true;
    }
}

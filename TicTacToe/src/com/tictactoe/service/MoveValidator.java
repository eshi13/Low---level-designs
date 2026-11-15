package com.tictactoe.service;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.GameStatus;

public class MoveValidator {

    public boolean isValid(Board board, Cell cell, GameStatus status) {
        return reasonIfInvalid(board, cell, status) == null;
    }

    /**
     * @return null if valid; otherwise a human-readable rejection reason
     */
    public String reasonIfInvalid(Board board, Cell cell, GameStatus status) {
        if (status != GameStatus.IN_PROGRESS) {
            return "Game is over (" + status + ")";
        }
        if (cell == null) {
            return "Cell is required";
        }
        if (!board.isInBounds(cell)) {
            return "Cell out of bounds: " + cell;
        }
        if (!board.isCellEmpty(cell)) {
            return "Cell already occupied: " + cell;
        }
        return null;
    }
}

package com.tictactoe.strategy;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Symbol;

/**
 * Stub for future AI opponent (extension 1B).
 * Wire a Player with this strategy and call Game.playTurn() when it is AI's turn.
 */
public class AiPlayerStrategy implements PlayerStrategy {
    @Override
    public Cell chooseMove(Board board, Symbol symbol) {
        // TODO(1B): implement random / minimax AI
        throw new UnsupportedOperationException("AiPlayerStrategy not implemented yet (extension 1B).");
    }
}

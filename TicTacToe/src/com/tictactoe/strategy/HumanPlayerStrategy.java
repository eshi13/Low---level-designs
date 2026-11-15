package com.tictactoe.strategy;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Symbol;

/**
 * Placeholder strategy slot for human players.
 * V1 humans supply moves via Game.playMove(Cell); chooseMove is not used for input.
 */
public class HumanPlayerStrategy implements PlayerStrategy {
    @Override
    public Cell chooseMove(Board board, Symbol symbol) {
        throw new UnsupportedOperationException(
                "Human moves are supplied via Game.playMove(Cell); chooseMove is for AI/playTurn.");
    }
}

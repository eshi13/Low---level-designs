package com.tictactoe.strategy;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Symbol;

/**
 * Strategy for choosing the next move. Humans typically use Game.playMove;
 * AI implements chooseMove for Game.playTurn.
 */
public interface PlayerStrategy {
    Cell chooseMove(Board board, Symbol symbol);
}

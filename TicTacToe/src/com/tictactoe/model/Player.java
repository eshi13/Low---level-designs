package com.tictactoe.model;

import com.tictactoe.strategy.PlayerStrategy;

public class Player {
    private final String name;
    private final Symbol symbol;
    private final PlayerStrategy strategy;

    public Player(String name, Symbol symbol, PlayerStrategy strategy) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name required");
        }
        if (symbol != Symbol.X && symbol != Symbol.O) {
            throw new IllegalArgumentException("symbol must be X or O");
        }
        if (strategy == null) {
            throw new IllegalArgumentException("strategy required");
        }
        this.name = name;
        this.symbol = symbol;
        this.strategy = strategy;
    }

    public String getName() {
        return name;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public PlayerStrategy getStrategy() {
        return strategy;
    }

    public Cell nextMove(Board board) {
        return strategy.chooseMove(board, symbol);
    }

    @Override
    public String toString() {
        return name + "(" + symbol + ")";
    }
}

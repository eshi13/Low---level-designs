package com.tictactoe.model;

/**
 * Immutable record of a player's attempted or applied move.
 */
public final class Move {
    private final Player player;
    private final Cell cell;

    public Move(Player player, Cell cell) {
        this.player = player;
        this.cell = cell;
    }

    public Player getPlayer() {
        return player;
    }

    public Cell getCell() {
        return cell;
    }
}

package com.tictactoe.model;

/**
 * Game knobs. V1 uses boardSize=3, winLength=3; kept configurable for extension.
 */
public final class GameConfig {
    private final int boardSize;
    private final int winLength;

    public GameConfig(int boardSize, int winLength) {
        if (boardSize < 1) {
            throw new IllegalArgumentException("boardSize must be >= 1");
        }
        if (winLength < 1 || winLength > boardSize) {
            throw new IllegalArgumentException("winLength must be in [1, boardSize]");
        }
        this.boardSize = boardSize;
        this.winLength = winLength;
    }

    public static GameConfig classic() {
        return new GameConfig(3, 3);
    }

    public int getBoardSize() {
        return boardSize;
    }

    public int getWinLength() {
        return winLength;
    }
}

package com.tictactoe.model;

/**
 * Outcome of playMove / playTurn for callers (future UI or Main).
 */
public final class MoveResult {
    private final boolean accepted;
    private final GameStatus status;
    private final String message;

    private MoveResult(boolean accepted, GameStatus status, String message) {
        this.accepted = accepted;
        this.status = status;
        this.message = message;
    }

    public static MoveResult accepted(GameStatus status, String message) {
        return new MoveResult(true, status, message);
    }

    public static MoveResult rejected(GameStatus status, String message) {
        return new MoveResult(false, status, message);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public GameStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "MoveResult{accepted=" + accepted + ", status=" + status + ", message='" + message + "'}";
    }
}

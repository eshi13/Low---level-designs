package com.tictactoe.service;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.GameConfig;
import com.tictactoe.model.GameStatus;
import com.tictactoe.model.MoveResult;
import com.tictactoe.model.Player;
import com.tictactoe.model.Symbol;

import java.util.Optional;

/**
 * Orchestrator / lightweight state machine for a single match.
 */
public class Game {
    private final MoveValidator moveValidator = new MoveValidator();
    private final WinChecker winChecker = new WinChecker();

    private GameConfig config;
    private Board board;
    private Player playerX;
    private Player playerO;
    private Player current;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private boolean started;

    public void start(Player p1, Player p2, GameConfig config) {
        if (p1 == null || p2 == null || config == null) {
            throw new IllegalArgumentException("players and config are required");
        }
        if (p1.getSymbol() == p2.getSymbol()) {
            throw new IllegalArgumentException("players must have different symbols");
        }
        this.config = config;
        this.playerX = p1.getSymbol() == Symbol.X ? p1 : p2;
        this.playerO = p1.getSymbol() == Symbol.O ? p1 : p2;
        if (playerX.getSymbol() != Symbol.X || playerO.getSymbol() != Symbol.O) {
            throw new IllegalArgumentException("need one X and one O player");
        }
        this.board = new Board(config.getBoardSize());
        this.current = playerX;
        this.status = GameStatus.IN_PROGRESS;
        this.started = true;
    }

    /**
     * Primary V1 API: caller supplies the cell for the current (typically human) player.
     */
    public MoveResult playMove(Cell cell) {
        ensureStarted();
        String reason = moveValidator.reasonIfInvalid(board, cell, status);
        if (reason != null) {
            return MoveResult.rejected(status, reason);
        }

        board.place(current.getSymbol(), cell);
        return finishAfterPlacement(current.getName() + " played " + cell);
    }

    /**
     * Uses current player's strategy to choose a cell (AI path / playTurn).
     */
    public MoveResult playTurn() {
        ensureStarted();
        if (status != GameStatus.IN_PROGRESS) {
            return MoveResult.rejected(status, "Game is over (" + status + ")");
        }
        Cell cell = current.nextMove(board);
        return playMove(cell);
    }

    public void reset() {
        ensureStarted();
        board.clear();
        current = playerX;
        status = GameStatus.IN_PROGRESS;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return current;
    }

    public GameConfig getConfig() {
        return config;
    }

    private MoveResult finishAfterPlacement(String acceptedMessage) {
        Optional<Symbol> winner = winChecker.findWinner(board, config.getWinLength());
        if (winner.isPresent()) {
            status = winner.get() == Symbol.X ? GameStatus.X_WON : GameStatus.O_WON;
            Player winnerPlayer = winner.get() == Symbol.X ? playerX : playerO;
            return MoveResult.accepted(status, acceptedMessage + "; " + winnerPlayer.getName() + " wins");
        }
        if (board.isFull()) {
            status = GameStatus.DRAW;
            return MoveResult.accepted(status, acceptedMessage + "; draw");
        }
        current = (current == playerX) ? playerO : playerX;
        return MoveResult.accepted(status, acceptedMessage + "; next: " + current.getName());
    }

    private void ensureStarted() {
        if (!started) {
            throw new IllegalStateException("Call start(...) before playing");
        }
    }
}

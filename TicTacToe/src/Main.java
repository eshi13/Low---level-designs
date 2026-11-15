import com.tictactoe.model.Cell;
import com.tictactoe.model.GameConfig;
import com.tictactoe.model.MoveResult;
import com.tictactoe.model.Player;
import com.tictactoe.model.Symbol;
import com.tictactoe.service.Game;
import com.tictactoe.strategy.HumanPlayerStrategy;

/**
 * Thin smoke wiring — no ConsoleGameView.
 * Scripted human-vs-human game via Game.playMove.
 */
public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        Player alice = new Player("Alice", Symbol.X, new HumanPlayerStrategy());
        Player bob = new Player("Bob", Symbol.O, new HumanPlayerStrategy());
        game.start(alice, bob, GameConfig.classic());

        System.out.println("Started: " + alice + " vs " + bob);
        play(game, 0, 0);
        play(game, 1, 1);
        play(game, 0, 1);
        play(game, 2, 2);
        play(game, 0, 2); // Alice completes top row → X wins

        System.out.println("Final status: " + game.getStatus());
        System.out.println("Board:\n" + game.getBoard());

        game.reset();
        System.out.println("After reset: " + game.getStatus() + ", current=" + game.getCurrentPlayer());
    }

    private static void play(Game game, int row, int col) {
        MoveResult result = game.playMove(new Cell(row, col));
        System.out.println(result);
        System.out.println(game.getBoard());
        System.out.println("---");
    }
}

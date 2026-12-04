import software.ulpgc.chess.backend.infrastructure.adapters.engine.StockfishEngine;
import software.ulpgc.chess.core.domain.Game;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Move;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class StockfishCheck {

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Indica la ruta de Stockfish y, opcionalmente, Easy, Medium o Hard");
        }
        StockfishEngine engine = new StockfishEngine(Path.of(args[0]));
        BotDifficulty difficulty = args.length == 2 ? BotDifficulty.valueOf(args[1]) : BotDifficulty.Medium;
        Game game = new Game();
        for (int i = 0; i < 2; i++) {
            Move move = engine.chooseMove(game.moves(), difficulty).get(15, TimeUnit.SECONDS);
            game.move(move);
            System.out.println(difficulty + ": " + move);
        }
    }
}
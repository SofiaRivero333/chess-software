import software.ulpgc.chess.backend.infrastructure.adapters.engine.StockfishEngine;
import software.ulpgc.chess.core.domain.Game;
import software.ulpgc.chess.core.model.Move;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class StockfishCheck {
    static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Indica la ruta del ejecutable en los argumentos");
        }
        StockfishEngine engine = new StockfishEngine(Path.of(args[0]), 5);
        Game game = new Game();
        for (int i = 0; i < 2; i++) {
            Move move = engine.chooseMove(game.moves()).get(15, TimeUnit.SECONDS);
            game.move(move);
            System.out.println(move);
        }
    }
}
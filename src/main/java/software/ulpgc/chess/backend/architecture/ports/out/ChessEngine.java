package software.ulpgc.chess.backend.architecture.ports.out;

import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.BotDifficulty;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface ChessEngine {

    CompletableFuture<Move> chooseMove(List<Move> moves, BotDifficulty difficulty);
}